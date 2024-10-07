package io.github.liqiha0.template.verification.unit

import io.github.liqiha0.template.verification.domain.model.otp.OneTimePassword
import io.github.liqiha0.template.verification.domain.model.otp.VerificationChannel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.test.util.ReflectionTestUtils
import java.time.ZonedDateTime

class OneTimePasswordTest {
    @Test
    fun `到期时验证码立即失效`() {
        val expiredAt = ZonedDateTime.parse("2026-07-26T12:00:00+08:00")
        val otp = otp(expiredAt)

        assertThat(otp.isValid(expiredAt.minusNanos(1))).isTrue()
        assertThat(otp.isValid(expiredAt)).isFalse()
    }

    @Test
    fun `创建满一分钟时允许重发`() {
        val createdAt = ZonedDateTime.parse("2026-07-26T12:00:00+08:00")
        val otp = otp(createdAt.plusMinutes(5))
        ReflectionTestUtils.setField(otp, "createdDate", createdAt)

        assertThat(otp.isAllowedToResend(createdAt.plusMinutes(1).minusNanos(1))).isFalse()
        assertThat(otp.isAllowedToResend(createdAt.plusMinutes(1))).isTrue()
    }

    private fun otp(expiredAt: ZonedDateTime) = OneTimePassword(
        channel = VerificationChannel.EMAIL,
        scene = "login",
        recipient = "user@example.com",
        code = "123456",
        expiredAt = expiredAt,
    )
}
