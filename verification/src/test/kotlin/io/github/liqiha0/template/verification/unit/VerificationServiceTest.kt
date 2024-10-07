package io.github.liqiha0.template.verification.unit

import io.github.liqiha0.template.verification.application.VerificationService
import io.github.liqiha0.template.verification.domain.model.otp.OneTimePassword
import io.github.liqiha0.template.verification.domain.model.otp.OneTimePasswordRepository
import io.github.liqiha0.template.verification.domain.model.otp.VerificationChannel
import io.github.liqiha0.template.verification.domain.service.VerificationManager
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.time.ZonedDateTime

class VerificationServiceTest {
    private val repository = Mockito.mock(OneTimePasswordRepository::class.java)
    private val service = VerificationService(VerificationManager(repository), repository, emptyList())

    @Test
    fun `正确且未过期的验证码验证成功并被消费`() {
        val otp = otp(code = "123456", expiredAt = ZonedDateTime.now().plusMinutes(1))
        Mockito.`when`(repository.findFirstByRecipientAndSceneAndChannelOrderByCreatedDateDesc(RECIPIENT, SCENE, CHANNEL))
            .thenReturn(otp)

        Mockito.`when`(repository.consumeIfValid(otp.id, "123456")).thenReturn(1)

        assertThat(service.verify(SCENE, CHANNEL, RECIPIENT, "123456")).isTrue()
        Mockito.verify(repository).consumeIfValid(otp.id, "123456")
    }

    @Test
    fun `错误验证码验证失败且不被消费`() {
        val otp = otp(code = "123456", expiredAt = ZonedDateTime.now().plusMinutes(1))
        Mockito.`when`(repository.findFirstByRecipientAndSceneAndChannelOrderByCreatedDateDesc(RECIPIENT, SCENE, CHANNEL))
            .thenReturn(otp)

        assertThat(service.verify(SCENE, CHANNEL, RECIPIENT, "654321")).isFalse()
        Mockito.verify(repository, Mockito.never()).consumeIfValid(otp.id, "654321")
    }

    @Test
    fun `过期验证码验证失败且不被消费`() {
        val otp = otp(code = "123456", expiredAt = ZonedDateTime.now().minusMinutes(1))
        Mockito.`when`(repository.findFirstByRecipientAndSceneAndChannelOrderByCreatedDateDesc(RECIPIENT, SCENE, CHANNEL))
            .thenReturn(otp)

        assertThat(service.verify(SCENE, CHANNEL, RECIPIENT, "123456")).isFalse()
        Mockito.verify(repository, Mockito.never()).consumeIfValid(otp.id, "123456")
    }

    @Test
    fun `创建验证码时生成六位数字`() {
        val otp = VerificationManager(repository).createOtp(CHANNEL, SCENE, RECIPIENT)

        assertThat(otp.code).matches("[1-9]\\d{5}")
    }

    private fun otp(code: String, expiredAt: ZonedDateTime) = OneTimePassword(
        channel = CHANNEL,
        scene = SCENE,
        recipient = RECIPIENT,
        code = code,
        expiredAt = expiredAt,
    )

    private companion object {
        val CHANNEL = VerificationChannel.EMAIL
        const val SCENE = "login"
        const val RECIPIENT = "user@example.com"
    }
}
