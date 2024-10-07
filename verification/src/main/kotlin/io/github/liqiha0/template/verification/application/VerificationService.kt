package io.github.liqiha0.template.verification.application

import io.github.liqiha0.template.verification.domain.model.otp.OneTimePasswordRepository
import io.github.liqiha0.template.verification.domain.model.otp.VerificationChannel
import io.github.liqiha0.template.verification.domain.model.otp.VerificationCodeSender
import io.github.liqiha0.template.verification.domain.service.VerificationManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class VerificationService(
    private val verificationManager: VerificationManager,
    private val oneTimePasswordRepository: OneTimePasswordRepository,
    private val senders: List<VerificationCodeSender>
) {

    @Transactional
    fun send(scene: String, channel: VerificationChannel, recipient: String) {
        val sender = senders.find { it.supports(channel) }
            ?: throw IllegalStateException("No sender found for channel: $channel")

        val otp = verificationManager.createOtp(channel, scene, recipient)
        oneTimePasswordRepository.save(otp)
        sender.send(recipient, otp.code)
    }

    @Transactional
    fun verify(scene: String, channel: VerificationChannel, recipient: String, code: String): Boolean {
        val otp = oneTimePasswordRepository.findFirstByRecipientAndSceneAndChannelOrderByCreatedDateDesc(
            recipient,
            scene,
            channel
        ) ?: return false

        if (!otp.isValid() || otp.code != code) return false

        return oneTimePasswordRepository.consumeIfValid(otp.id, code) == 1
    }
}
