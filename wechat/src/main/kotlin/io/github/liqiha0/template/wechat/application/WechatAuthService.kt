package io.github.liqiha0.template.wechat.application

import io.github.liqiha0.template.wechat.domain.gateway.WechatGateway
import io.github.liqiha0.template.core.domain.model.iam.Principal
import io.github.liqiha0.template.core.domain.model.iam.WechatIdentity
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.wechat.domain.service.WechatIdentityService
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class WechatAuthService(
    private val wechatGateway: WechatGateway,
    private val principalRepository: PrincipalRepository,
    private val wechatIdentityService: WechatIdentityService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun findOrRegisterUserWithPhone(
        appName: String,
        code: String,
        phoneCode: String,
        realm: String? = null
    ): Principal {
        val authInfo = wechatGateway.getMiniAppAuthInfo(appName, code, phoneCode)
        return this.principalRepository.save(wechatIdentityService.reconcile(authInfo, realm))
    }

    @Transactional
    fun findOrRegisterByOauth2(code: String, realm: String? = null): Principal {
        val authInfo = wechatGateway.getOfficialAccountAuthInfo(code)
        return this.principalRepository.save(wechatIdentityService.reconcile(authInfo, realm))
    }

    fun isUserSubscribed(principalId: UUID): Boolean {
        val principal = this.principalRepository.findByIdOrNull(principalId) ?: throw NoSuchElementException()
        val officialAccountAppId = wechatGateway.getOfficialAccountAppId()

        val wechatIdentity = principal.identities.filterIsInstance<WechatIdentity>()
            .firstOrNull { it.appId.value == officialAccountAppId } ?: return false

        val userInfo = wechatGateway.getUserInfo(wechatIdentity.openId.value)
        return userInfo.isSubscribed
    }

    @Transactional
    fun handleSubscribe(openId: String, realm: String? = null): Principal {
        log.info("处理微信订阅事件，openId: {}", openId)
        val authInfo = wechatGateway.getUserInfo(openId)
        return this.principalRepository.save(wechatIdentityService.reconcile(authInfo, realm))
    }
}
