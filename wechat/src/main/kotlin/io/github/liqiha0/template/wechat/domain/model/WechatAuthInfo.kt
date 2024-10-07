package io.github.liqiha0.template.wechat.domain.model

/**
 * Value Object representing the authentication information retrieved from WeChat.
 * Acts as an Anti-Corruption Layer model to isolate the domain from WeChat SDK specifics.
 */
data class WechatAuthInfo(
    val appId: String,
    val openId: String,
    val unionId: String?,
    val phone: String? = null,
    val isSubscribed: Boolean = false
)
