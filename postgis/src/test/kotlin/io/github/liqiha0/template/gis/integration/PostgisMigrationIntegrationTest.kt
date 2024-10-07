package io.github.liqiha0.template.gis.integration

import io.github.liqiha0.template.gis.GisModuleFlywayDescriptor
import org.assertj.core.api.Assertions.assertThat
import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

@Testcontainers
class PostgisMigrationIntegrationTest {
    @Test
    fun `真实 PostGIS 执行模块迁移后安装 extension`() {
        val descriptor = GisModuleFlywayDescriptor()
        val dataSource = DriverManagerDataSource(postgis.jdbcUrl, postgis.username, postgis.password)
        JdbcTemplate(dataSource).execute("drop extension postgis cascade")

        Flyway.configure()
            .dataSource(dataSource)
            .locations(descriptor.location)
            .table("flyway_schema_history_${descriptor.historyTableSuffix}")
            .load()
            .migrate()

        val version = JdbcTemplate(dataSource).queryForObject(
            "select extversion from pg_extension where extname = 'postgis'",
            String::class.java,
        )
        assertThat(version).isNotBlank()
    }

    companion object {
        @Container
        @JvmField
        val postgis = PostgreSQLContainer(
            DockerImageName.parse("postgis/postgis:17-3.5")
                .asCompatibleSubstituteFor("postgres")
        )
    }
}
