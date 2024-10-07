package io.github.liqiha0.template.verification.domain.model.otp

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface OneTimePasswordRepository : JpaRepository<OneTimePassword, UUID> {
    fun findFirstByRecipientAndSceneAndChannelOrderByCreatedDateDesc(
        recipient: String,
        scene: String,
        channel: VerificationChannel,
    ): OneTimePassword?

    @Modifying
    @Query(
        """
        delete from OneTimePassword otp
        where otp.id = :id and otp.code = :code and otp.expiredAt > current_timestamp
        """
    )
    fun consumeIfValid(
        @Param("id") id: UUID,
        @Param("code") code: String,
    ): Int
}
