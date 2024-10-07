package io.github.liqiha0.template.notification.domain.service

interface WechatNotificationService {
    fun appId(): String

    fun sendTemplateMessage(
        toOpenId: String,
        templateId: String,
        data: Map<String, String>,
        url: String? = null,
        miniProgramAppId: String? = null,
        miniProgramPagePath: String? = null,
    )
}
