package io.github.liqiha0.template.notification.infrastructure

import io.github.liqiha0.template.notification.domain.service.WechatNotificationService
import me.chanjar.weixin.mp.api.WxMpService
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.stereotype.Service

@Service
@ConditionalOnClass(WxMpService::class)
@ConditionalOnBean(WxMpService::class)
@ConditionalOnMissingBean(WechatNotificationService::class)
class WxMpWechatNotificationService(
    private val wxMpService: WxMpService
) : WechatNotificationService {
    override fun appId(): String = wxMpService.wxMpConfigStorage.appId

    override fun sendTemplateMessage(
        toOpenId: String,
        templateId: String,
        data: Map<String, String>,
        url: String?,
        miniProgramAppId: String?,
        miniProgramPagePath: String?,
    ) {
        val msg = WxMpTemplateMessage().apply {
            this.toUser = toOpenId
            this.templateId = templateId
            this.url = url
            if (miniProgramAppId != null && miniProgramPagePath != null) {
                this.miniProgram = WxMpTemplateMessage.MiniProgram().apply {
                    appid = miniProgramAppId
                    pagePath = miniProgramPagePath
                }
            }
            this.data = data.map { (k, v) -> WxMpTemplateData(k, v) }
        }
        wxMpService.templateMsgService.sendTemplateMsg(msg)
    }
}
