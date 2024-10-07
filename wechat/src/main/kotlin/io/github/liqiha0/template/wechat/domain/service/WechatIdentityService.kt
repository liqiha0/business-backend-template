package io.github.liqiha0.template.wechat.domain.service

import io.github.liqiha0.template.core.domain.model.iam.*
import io.github.liqiha0.template.wechat.domain.model.WechatAuthInfo
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.shared.toNonBlankString
import io.github.liqiha0.template.core.domain.specification.PrincipalSpecification
import org.springframework.stereotype.Service
import kotlin.jvm.optionals.getOrNull

@Service
class WechatIdentityService(
    private val principalRepository: PrincipalRepository
) {
    fun reconcile(info: WechatAuthInfo, realm: String? = null): Principal {
        val account = findAccount(info, realm) ?: register(info, realm)
        ensureIdentities(account, info, realm)
        return account
    }

    private fun findAccount(info: WechatAuthInfo, realm: String?): Principal? {
        if (info.unionId != null) {
            val account = principalRepository.findOne(
                PrincipalSpecification.hasIdentity(WechatIdentity::class, "unionId", info.unionId, realm)
            ).getOrNull()
            if (account != null) return account
        }

        val accountByOpenId = principalRepository.findOne(
            PrincipalSpecification.hasWechatIdentity(info.appId, info.openId, realm)
        ).getOrNull()
        if (accountByOpenId != null) return accountByOpenId

        if (info.phone != null) {
            val accountByPhone = principalRepository.findOne(
                PrincipalSpecification.hasIdentity(PhoneIdentity::class, "phone", info.phone, realm)
            ).getOrNull()
            if (accountByPhone != null) return accountByPhone
        }

        return null
    }

    private fun register(info: WechatAuthInfo, realm: String?): Principal {
        val identities = mutableSetOf<Identity>()
        val realmValue = realm?.toNonBlankString()
        identities.add(
            WechatIdentity(
                info.appId.toNonBlankString(), info.openId.toNonBlankString(),
                info.unionId?.toNonBlankString(), realmValue
            )
        )
        if (info.phone != null) {
            identities.add(PhoneIdentity(info.phone.toNonBlankString(), realmValue))
        }
        return Principal(realm = realm, identities = identities)
    }

    private fun ensureIdentities(account: Principal, info: WechatAuthInfo, realm: String?) {

        val wechatIdentity = account.identities.filterIsInstance<WechatIdentity>()
            .firstOrNull { it.appId.value == info.appId && it.openId.value == info.openId }

        if (wechatIdentity == null) {
            account.addIdentity(
                WechatIdentity(
                    info.appId.toNonBlankString(),
                    info.openId.toNonBlankString(),
                    info.unionId?.toNonBlankString(),
                    realm?.toNonBlankString()
                )
            )
        } else {
            info.unionId?.let { wechatIdentity.unionId = it.toNonBlankString() }
        }

        if (info.phone != null) {
            val hasPhone = account.identities.filterIsInstance<PhoneIdentity>()
                .any { it.phone.value == info.phone }
            if (!hasPhone) {
                account.addIdentity(PhoneIdentity(info.phone.toNonBlankString(), realm?.toNonBlankString()))
            }
        }
    }
}
