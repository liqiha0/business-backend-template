package io.github.liqiha0.template.vben5.integration

import io.github.liqiha0.template.vben5.autoconfigure.Vben5AdapterAutoConfiguration
import io.github.liqiha0.template.vben5.interfaces.response.Vben5ResponseWrapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.context.annotation.ImportCandidates
import org.springframework.boot.test.context.runner.ApplicationContextRunner

class Vben5AdapterAutoConfigurationIntegrationTest {
    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(Vben5AdapterAutoConfiguration::class.java))

    @Test
    fun `应通过 imports 注册自动配置`() {
        val candidates = ImportCandidates.load(AutoConfiguration::class.java, javaClass.classLoader)

        assertThat(candidates).contains(Vben5AdapterAutoConfiguration::class.qualifiedName)
    }

    @Test
    fun `应只装配响应包装器`() {
        contextRunner.run { context ->
            assertThat(context).hasSingleBean(Vben5ResponseWrapper::class.java)
        }
    }
}
