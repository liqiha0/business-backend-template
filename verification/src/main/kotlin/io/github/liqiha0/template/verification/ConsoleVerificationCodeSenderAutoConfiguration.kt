package io.github.liqiha0.template.verification

import io.github.liqiha0.template.verification.domain.model.otp.VerificationCodeSender
import io.github.liqiha0.template.verification.infrastructure.config.ConsoleVerificationCodeSender
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

@AutoConfiguration
class ConsoleVerificationCodeSenderAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(VerificationCodeSender::class)
    fun consoleVerificationCodeSender(): ConsoleVerificationCodeSender = ConsoleVerificationCodeSender()
}
