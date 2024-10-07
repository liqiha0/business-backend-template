package io.github.liqiha0.template.wechat.domain.gateway

import io.github.liqiha0.template.wechat.domain.model.WechatAuthInfo

interface WechatGateway {
    fun getMiniAppAuthInfo(appName: String, code: String, phoneCode: String): WechatAuthInfo

    fun getOfficialAccountAuthInfo(code: String): WechatAuthInfo

    fun getUserInfo(openId: String): WechatAuthInfo

    fun getOfficialAccountAppId(): String
    fun getMiniAppAppId(appName: String): String

    fun createMenu(appName: String, pagePath: String)

    fun createMiniAppQrcodeUnlimitBytes(
        appName: String,
        scene: String,
        page: String? = null,
        checkPath: Boolean = true,
        envVersion: String = "release",
        width: Int = 430,
        autoColor: Boolean = true,
        lineColor: WechatQrcodeLineColor? = null,
        isHyaline: Boolean = false,
    ): ByteArray
}

data class WechatQrcodeLineColor(
    val red: Int,
    val green: Int,
    val blue: Int,
) {
    init {
        require(red in 0..255 && green in 0..255 && blue in 0..255) {
            "Wechat QR code line color must use RGB values from 0 to 255"
        }
    }
}
