package io.github.liqiha0.template.verification.domain.model.otp

interface VerificationCodeSender {
    fun send(recipient: String, code: String)
    fun supports(channel: VerificationChannel): Boolean
}

