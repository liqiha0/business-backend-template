package io.github.liqiha0.template.order.integration

import io.github.liqiha0.template.core.CoreModuleFlywayDescriptor
import io.github.liqiha0.template.core.DependencyBasedFlywayMigrationStrategy
import io.github.liqiha0.template.order.OrderModuleFlywayDescriptor
import org.assertj.core.api.Assertions.assertThat
import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import javax.sql.DataSource

class OrderMigrationIntegrationTest {
    @Test
    fun `真实 PostgreSQL 从空库迁移并保持幂等`() {
        PostgreSQLContainer(DockerImageName.parse("postgres:18.1")).use { postgres ->
            postgres.start()
            val dataSource = DriverManagerDataSource(postgres.jdbcUrl, postgres.username, postgres.password)
            val jdbc = JdbcTemplate(dataSource)

            migrate(dataSource)

            assertThat(typeExists(jdbc, "non_blank_text")).isTrue()
            assertThat(tableExists(jdbc, "order")).isTrue()
            assertThat(orderColumns(jdbc)).contains("principal_id", "amount", "payment_status", "payment_channel")
            val coreHistoryCount = successfulHistoryCount(jdbc, "flyway_schema_history_core")
            val orderHistoryCount = successfulHistoryCount(jdbc, "flyway_schema_history_order")
            assertThat(coreHistoryCount).isPositive()
            assertThat(orderHistoryCount).isPositive()

            migrate(dataSource)

            assertThat(successfulHistoryCount(jdbc, "flyway_schema_history_core")).isEqualTo(coreHistoryCount)
            assertThat(successfulHistoryCount(jdbc, "flyway_schema_history_order")).isEqualTo(orderHistoryCount)
        }
    }

    private fun migrate(dataSource: DataSource) {
        DependencyBasedFlywayMigrationStrategy(
            dataSource,
            listOf(OrderModuleFlywayDescriptor(), CoreModuleFlywayDescriptor()),
        ).migrate(
            Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration_order_test_empty")
                .failOnMissingLocations(false)
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load(),
        )
    }

    private fun typeExists(jdbc: JdbcTemplate, type: String): Boolean =
        jdbc.queryForObject("select exists(select 1 from pg_type where typname = ?)", Boolean::class.java, type) == true

    private fun tableExists(jdbc: JdbcTemplate, table: String): Boolean =
        jdbc.queryForObject("select to_regclass(?) is not null", Boolean::class.java, "public.\"$table\"") == true

    private fun orderColumns(jdbc: JdbcTemplate): List<String> =
        jdbc.queryForList(
            "select column_name from information_schema.columns where table_schema = 'public' and table_name = 'order'",
            String::class.java,
        ).filterNotNull()

    private fun successfulHistoryCount(jdbc: JdbcTemplate, table: String): Int =
        jdbc.queryForObject("select count(*) from $table where success", Int::class.java)!!
}