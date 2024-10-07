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
    ]
)
@Transactional
annotation class CoreRepositoryIntegrationTest

@SpringBootConfiguration
@EnableAutoConfiguration
class CoreIntegrationTestApplication
