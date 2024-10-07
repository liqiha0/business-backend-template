package io.github.liqiha0.template.verification.domain.model.otp

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "验证渠道")
enum class VerificationChannel {
    @Schema(description = "短信")
    SMS,

    @Schema(description = "邮件")
    EMAIL
}