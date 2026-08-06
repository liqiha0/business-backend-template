package io.github.liqiha0.template.core.support

import io.github.liqiha0.template.testing.support.PostgresTestContainerConfiguration
import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.TestPropertySource
import org.springframework.transaction.annotation.Transactional

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@SpringBootTest(classes = [CoreIntegrationTestApplication::class])
@Import(PostgresTestContainerConfiguration::class)
@TestPropertySource(
    properties = [
        "spring.flyway.baseline-on-migrate=true",
        "spring.flyway.baseline-version=0",
        "spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl",
        "spring.jpa.properties.hibernate.type.json_format_mapper=jackson3",
    ]
)
@Transactional
annotation class CoreRepositoryIntegrationTest

@SpringBootConfiguration
@EnableAutoConfiguration
class CoreIntegrationTestApplication
