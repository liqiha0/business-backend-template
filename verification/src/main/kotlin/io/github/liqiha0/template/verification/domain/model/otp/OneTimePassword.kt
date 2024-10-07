package io.github.liqiha0.template.verification.domain.model.otp

import io.github.liqiha0.template.core.domain.shared.AuditableAggregateRoot
import jakarta.persistence.*
import java.time.ZonedDateTime
import java.util.*

@Entity
class OneTimePassword(
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val channel: VerificationChannel,

    @Column(nullable = false)
    val scene: String,

    @Column(nullable = false)
    val recipient: String,

    @Column(nullable = false)
    val code: String,

    @Column(nullable = false)
    val expiredAt: ZonedDateTime = ZonedDateTime.now().plusMinutes(5),
) : AuditableAggregateRoot<OneTimePassword>() {

    @Id
    @Column(nullable = false)
    val id: UUID = UUID.randomUUID()

    fun isValid(at: ZonedDateTime = ZonedDateTime.now()): Boolean {
        return at.isBefore(expiredAt)
    }

    fun isAllowedToResend(at: ZonedDateTime = ZonedDateTime.now()): Boolean {
        return !at.isBefore(this.createdDate.plusMinutes(1))
    }
}
