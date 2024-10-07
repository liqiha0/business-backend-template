package io.github.liqiha0.template.notification.infrastructure

import io.github.liqiha0.template.notification.domain.service.WechatNotificationService
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service

@Service
@ConditionalOnMissingBean(WechatNotificationService::class)
@ConditionalOnProperty(prefix = "notification.wechat", name = ["provider"], havingValue = "noop")
class NoopWechatNotificationService : WechatNotificationService {
    override fun appId(): String = ""
    override fun sendTemplateMessage(
        toOpenId: String,
        templateId: String,
        data: Map<String, String>,
        url: String?,
        miniProgramAppId: String?,
        miniProgramPagePath: String?,
    ) {
        // no-op
    }
}
