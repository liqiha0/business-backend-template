package io.github.liqiha0.template.verification.integration

import io.github.liqiha0.template.verification.ConsoleVerificationCodeSenderAutoConfiguration
import io.github.liqiha0.template.verification.VerificationAutoConfiguration
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.context.annotation.ImportCandidates

class VerificationAutoConfigurationIntegrationTest {
    @Test
    fun `应通过 imports 注册模块自动配置`() {
        val candidates = ImportCandidates.load(AutoConfiguration::class.java, javaClass.classLoader)

        assertThat(candidates).contains(
            VerificationAutoConfiguration::class.qualifiedName,
            ConsoleVerificationCodeSenderAutoConfiguration::class.qualifiedName,
        )
    }
}
