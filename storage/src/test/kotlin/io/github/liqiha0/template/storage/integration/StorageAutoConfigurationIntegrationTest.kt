package io.github.liqiha0.template.storage.integration

import io.github.liqiha0.template.storage.StorageAutoConfiguration
import io.github.liqiha0.template.storage.domain.service.ObjectStorage
import io.github.liqiha0.template.storage.domain.service.ObjectUrlService
import io.github.liqiha0.template.storage.domain.service.StorageRouteResolver
import io.github.liqiha0.template.storage.domain.service.StorageService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.context.annotation.ImportCandidates
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

class StorageAutoConfigurationIntegrationTest {
    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(StorageAutoConfiguration::class.java))

    @Test
    fun `应通过 imports 注册自动配置`() {
        val candidates = ImportCandidates.load(AutoConfiguration::class.java, javaClass.classLoader)

        assertThat(candidates).contains(StorageAutoConfiguration::class.qualifiedName)
    }

    @Test
    fun `缺少 S3 配置时应用仍可启动`() {
        contextRunner.run { context ->
            assertThat(context).hasNotFailed()
            assertThat(context).doesNotHaveBean(StorageService::class.java)
        }
    }

    @Test
    fun `消费者提供存储扩展 Bean 时默认实现应退让`() {
        contextRunner
            .withUserConfiguration(CustomStorageConfiguration::class.java)
            .withPropertyValues(
                "storage.s3.region=us-east-1",
                "storage.s3.endpoint=http://localhost",
            )
            .run { context ->
                assertThat(context).hasSingleBean(StorageRouteResolver::class.java)
                assertThat(context).hasSingleBean(ObjectStorage::class.java)
                assertThat(context).hasSingleBean(ObjectUrlService::class.java)
                assertThat(context).hasSingleBean(StorageService::class.java)
            }
    }

    @Configuration(proxyBeanMethods = false)
    class CustomStorageConfiguration {
        @Bean
        fun customStorageRouteResolver(): StorageRouteResolver = mock(StorageRouteResolver::class.java)

        @Bean
        fun customObjectStorage(): ObjectStorage = mock(ObjectStorage::class.java)

        @Bean
        fun customObjectUrlService(): ObjectUrlService = mock(ObjectUrlService::class.java)

        @Bean
        fun customStorageService(): StorageService = mock(StorageService::class.java)
    }
}
