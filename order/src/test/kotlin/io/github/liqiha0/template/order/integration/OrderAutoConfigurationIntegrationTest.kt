package io.github.liqiha0.template.order.integration

import io.github.liqiha0.template.order.OrderAutoConfiguration
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.context.annotation.ImportCandidates

class OrderAutoConfigurationIntegrationTest {
    @Test
    fun `应通过 imports 注册自动配置`() {
        val candidates = ImportCandidates.load(AutoConfiguration::class.java, javaClass.classLoader)

        assertThat(candidates).contains(OrderAutoConfiguration::class.qualifiedName)
    }
}
