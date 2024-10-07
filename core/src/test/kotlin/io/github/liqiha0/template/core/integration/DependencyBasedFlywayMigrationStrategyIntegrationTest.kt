package io.github.liqiha0.template.core.integration

import io.github.liqiha0.template.core.CoreModuleFlywayDescriptor
import io.github.liqiha0.template.core.DependencyBasedFlywayMigrationStrategy
import io.github.liqiha0.template.core.ModuleFlywayDescriptor
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.catchThrowable
import org.flywaydb.core.Flyway
import org.flywaydb.core.api.FlywayException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import javax.sql.DataSource
import kotlin.reflect.KClass

@Testcontainers
class DependencyBasedFlywayMigrationStrategyIntegrationTest {
    private lateinit var dataSource: DataSource
    private lateinit var jdbc: JdbcTemplate

    @BeforeEach
    fun resetSchema() {
        dataSource = DriverManagerDataSource(postgres.jdbcUrl, postgres.username, postgres.password)
        jdbc = JdbcTemplate(dataSource)
        jdbc.execute("drop schema public cascade")
        jdbc.execute("create schema public")
    }

    @Test
    fun `全新空 schema 按依赖完成模块迁移`() {
        migrateModules()

        assertThat(tableExists("principal")).isTrue()
        assertThat(tableExists("test_app_marker")).isTrue()
        assertThat(tableExists("flyway_schema_history")).isTrue()
        assertThat(historyCount("flyway_schema_history_core")).isPositive()
        assertThat(historyCount("flyway_schema_history_test_app")).isPositive()
    }

    @Test
    fun `schema 非空且模块 history table 不存在时 baseline 0 后继续迁移`() {
        jdbc.execute("create table preexisting_marker (id integer primary key)")

        migrateModules()

        assertThat(tableExists("test_app_marker")).isTrue()
        assertThat(baselineCount("flyway_schema_history_core")).isEqualTo(1)
        assertThat(baselineCount("flyway_schema_history_test_app")).isEqualTo(1)
        assertThat(baselineCount("flyway_schema_history")).isEqualTo(1)
    }

    @Test
    fun `已有 history table 时再次执行保持幂等`() {
        migrateModules()
        val coreHistoryCount = historyCount("flyway_schema_history_core")
        val appHistoryCount = historyCount("flyway_schema_history_test_app")
        val mainHistoryCount = historyCount("flyway_schema_history")

        migrateModules()

        assertThat(historyCount("flyway_schema_history_core")).isEqualTo(coreHistoryCount)
        assertThat(historyCount("flyway_schema_history_test_app")).isEqualTo(appHistoryCount)
        assertThat(historyCount("flyway_schema_history")).isEqualTo(mainHistoryCount)
        assertThat(jdbc.queryForObject("select count(*) from test_app_marker", Int::class.java)).isZero()
    }

    @Test
    fun `模块迁移失败时保留 descriptor 类名和 cause`() {
        val strategy = DependencyBasedFlywayMigrationStrategy(dataSource, listOf(FailingDescriptor()))

        val failure = catchThrowable { strategy.migrate(mainFlyway()) }

        assertThat(failure)
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining(FailingDescriptor::class.simpleName)
        assertThat(failure.cause).isInstanceOf(FlywayException::class.java)
    }

    private fun migrateModules() {
        DependencyBasedFlywayMigrationStrategy(
            dataSource,
            listOf(TestAppDescriptor(), CoreModuleFlywayDescriptor()),
        ).migrate(mainFlyway())
    }

    private fun mainFlyway(): Flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration_test_empty")
            .baselineOnMigrate(true)
            .baselineVersion("0")
            .load()

    private fun tableExists(table: String): Boolean =
        jdbc.queryForObject("select to_regclass('public.$table') is not null", Boolean::class.java) == true

    private fun historyCount(table: String): Int =
        jdbc.queryForObject("select count(*) from $table", Int::class.java)!!

    private fun baselineCount(table: String): Int =
        jdbc.queryForObject("select count(*) from $table where type = 'BASELINE' and version = '0'", Int::class.java)!!

    private class TestAppDescriptor : ModuleFlywayDescriptor {
        override val location = "db/migration_test_app"
        override val historyTableSuffix = "test_app"
        override val dependencies: Set<KClass<out ModuleFlywayDescriptor>> = setOf(CoreModuleFlywayDescriptor::class)
    }

    private class FailingDescriptor : ModuleFlywayDescriptor {
        override val location = "db/migration_test_failure"
        override val historyTableSuffix = "failure"
    }

    companion object {
        @Container
        @JvmField
        val postgres = PostgreSQLContainer(DockerImageName.parse("postgres:18.1"))
    }
}
