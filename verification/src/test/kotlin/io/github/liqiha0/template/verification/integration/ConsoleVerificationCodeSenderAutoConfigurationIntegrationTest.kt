package io.github.liqiha0.template.verification.integration

import io.github.liqiha0.template.verification.ConsoleVerificationCodeSenderAutoConfiguration
import io.github.liqiha0.template.verification.domain.model.otp.VerificationChannel
import io.github.liqiha0.template.verification.domain.model.otp.VerificationCodeSender
import io.github.liqiha0.template.verification.infrastructure.config.ConsoleVerificationCodeSender
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

class ConsoleVerificationCodeSenderAutoConfigurationIntegrationTest {

    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(ConsoleVerificationCodeSenderAutoConfiguration::class.java))

    @Test
    fun `缺少发送方时应注册 Console fallback`() {
        contextRunner.run { context ->
            assertThat(context).hasSingleBean(VerificationCodeSender::class.java)
            assertThat(context).hasSingleBean(ConsoleVerificationCodeSender::class.java)
        }
    }

    @Test
    fun `存在自定义发送方时 Console fallback 应退让`() {
        contextRunner
            .withUserConfiguration(CustomSenderConfiguration::class.java)
            .run { context ->
                assertThat(context).hasSingleBean(VerificationCodeSender::class.java)
                assertThat(context).doesNotHaveBean(ConsoleVerificationCodeSender::class.java)
                assertThat(context.getBean(VerificationCodeSender::class.java))
                    .isInstanceOf(CustomVerificationCodeSender::class.java)
            }
    }

    @Configuration(proxyBeanMethods = false)
    class CustomSenderConfiguration {
        @Bean
        fun customVerificationCodeSender(): VerificationCodeSender = CustomVerificationCodeSender()
    }

    class CustomVerificationCodeSender : VerificationCodeSender {
        override fun send(recipient: String, code: String) = Unit
        override fun supports(channel: VerificationChannel): Boolean = channel == VerificationChannel.SMS
    }
}
