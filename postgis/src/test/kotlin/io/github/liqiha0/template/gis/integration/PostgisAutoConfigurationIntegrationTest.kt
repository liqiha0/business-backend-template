package io.github.liqiha0.template.gis.integration

import io.github.liqiha0.template.gis.GisModuleFlywayDescriptor
import io.github.liqiha0.template.gis.infrastructure.config.GisSpringDocConfig
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.PrecisionModel
import org.n52.jackson.datatype.jts.JtsModule
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.context.annotation.ImportCandidates
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

class PostgisAutoConfigurationIntegrationTest {
    @Test
    fun `应通过 imports 发现 Postgis 自动配置`() {
        val candidates = ImportCandidates.load(AutoConfiguration::class.java, javaClass.classLoader)

        assertThat(candidates).contains(AUTO_CONFIGURATION)
    }

    @Test
    fun `默认装配 GIS descriptor JtsModule 和 SpringDoc 配置`() {
        contextRunner().run { context ->
            assertThat(context).hasNotFailed()
            assertThat(context).hasSingleBean(GisModuleFlywayDescriptor::class.java)
            assertThat(context).hasSingleBean(JtsModule::class.java)
            assertThat(context).hasSingleBean(GisSpringDocConfig::class.java)
        }
    }

    @Test
    fun `消费者提供 JtsModule 和 descriptor 时默认 Bean 退让`() {
        contextRunner()
            .withUserConfiguration(ConsumerConfiguration::class.java)
            .run { context ->
                assertThat(context).hasNotFailed()
                assertThat(context).hasSingleBean(JtsModule::class.java)
                assertThat(context).hasSingleBean(GisModuleFlywayDescriptor::class.java)
                assertThat(context.getBean(JtsModule::class.java))
                    .isSameAs(context.getBean("consumerJtsModule"))
                assertThat(context.getBean(GisModuleFlywayDescriptor::class.java))
                    .isSameAs(context.getBean("consumerDescriptor"))
            }
    }

    private fun contextRunner(): ApplicationContextRunner {
        val configuration = Class.forName(AUTO_CONFIGURATION)
        return ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(configuration))
    }

    @Configuration(proxyBeanMethods = false)
    class ConsumerConfiguration {
        @Bean
        fun consumerJtsModule(): JtsModule =
            JtsModule(GeometryFactory(PrecisionModel(), 3857))

        @Bean
        fun consumerDescriptor(): GisModuleFlywayDescriptor = GisModuleFlywayDescriptor()
    }

    companion object {
        private const val AUTO_CONFIGURATION =
            "io.github.liqiha0.template.gis.autoconfigure.PostgisAutoConfiguration"
    }
}
