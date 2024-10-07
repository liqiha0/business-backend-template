package io.github.liqiha0.template.verification.domain.service

import io.github.liqiha0.template.core.domain.shared.BusinessException
import io.github.liqiha0.template.verification.domain.model.otp.OneTimePassword
import io.github.liqiha0.template.verification.domain.model.otp.OneTimePasswordRepository
import io.github.liqiha0.template.verification.domain.model.otp.VerificationChannel
import org.springframework.stereotype.Service
import java.security.SecureRandom

@Service
class VerificationManager(
    private val oneTimePasswordRepository: OneTimePasswordRepository
) {
    private val secureRandom = SecureRandom()

    fun createOtp(channel: VerificationChannel, scene: String, recipient: String): OneTimePassword {
        val latestOtp = oneTimePasswordRepository.findFirstByRecipientAndSceneAndChannelOrderByCreatedDateDesc(
            recipient,
            scene,
            channel
        )

        if (latestOtp != null && !latestOtp.isAllowedToResend()) {
            throw BusinessException("操作过于频繁，请稍后再试")
        }

        val code = generateCode()
        return OneTimePassword(
            channel = channel,
            scene = scene,
            recipient = recipient,
            code = code
        )
    }

    private fun generateCode(): String = (secureRandom.nextInt(900000) + 100000).toString()
}
