package io.github.liqiha0.template.verification.infrastructure.config

import io.github.liqiha0.template.verification.domain.model.otp.VerificationChannel
import io.github.liqiha0.template.verification.domain.model.otp.VerificationCodeSender
import org.slf4j.LoggerFactory

class ConsoleVerificationCodeSender : VerificationCodeSender {

    private val log = LoggerFactory.getLogger(javaClass)
    override fun send(recipient: String, code: String) {
        log.info("发送验证码: recipient={}, code={}", recipient, code)
    }

    override fun supports(channel: VerificationChannel): Boolean = true
}
