package io.github.liqiha0.template.wechat.infrastructure.gateway

import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices
import io.github.liqiha0.template.wechat.domain.gateway.WechatGateway
import io.github.liqiha0.template.wechat.domain.gateway.WechatQrcodeLineColor
import io.github.liqiha0.template.wechat.domain.model.WechatAuthInfo
import cn.binarywang.wx.miniapp.bean.WxMaCodeLineColor
import me.chanjar.weixin.common.api.WxConsts
import me.chanjar.weixin.common.bean.menu.WxMenu
import me.chanjar.weixin.common.bean.menu.WxMenuButton
import me.chanjar.weixin.mp.api.WxMpService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class WechatGatewayImpl(
    private val wxMaMultiServices: WxMaMultiServices,
    private val wxMpService: WxMpService
) : WechatGateway {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun getMiniAppAuthInfo(appName: String, code: String, phoneCode: String): WechatAuthInfo {
        val maService = wxMaMultiServices.getWxMaService(appName)
        val phoneInfo = maService.userService.getPhoneNumber(phoneCode)
        val session = maService.jsCode2SessionInfo(code)

        return WechatAuthInfo(
            appId = maService.wxMaConfig.appid,
            openId = session.openid,
            unionId = session.unionid,
            phone = phoneInfo.purePhoneNumber
        )
    }

    override fun getOfficialAccountAuthInfo(code: String): WechatAuthInfo {
        val accessToken = wxMpService.oAuth2Service.getAccessToken(code)
        val appId = wxMpService.wxMpConfigStorage.appId

        return WechatAuthInfo(
            appId = appId,
            openId = accessToken.openId,
            unionId = accessToken.unionId
        )
    }

    override fun getUserInfo(openId: String): WechatAuthInfo {
        val userInfo = wxMpService.userService.userInfo(openId)
        val appId = wxMpService.wxMpConfigStorage.appId

        return WechatAuthInfo(
            appId = appId,
            openId = userInfo.openId,
            unionId = userInfo.unionId,
            isSubscribed = userInfo.subscribe
        )
    }

    override fun getOfficialAccountAppId(): String {
        return wxMpService.wxMpConfigStorage.appId
    }

    override fun getMiniAppAppId(appName: String): String {
        return this.wxMaMultiServices.getWxMaService(appName).wxMaConfig.appid
    }

    override fun createMenu(appName: String, pagePath: String) {
        val miniappAppId = wxMaMultiServices.getWxMaService(appName).wxMaConfig.appid

        val menu = WxMenu()
        val button = WxMenuButton()
        button.type = WxConsts.MenuButtonType.MINIPROGRAM
        button.name = "会员详情"
        button.appId = miniappAppId
        button.pagePath = pagePath

        menu.buttons.add(button)

        try {
            wxMpService.menuService.menuCreate(menu)
            log.info("微信公众号菜单创建成功")
        } catch (e: Exception) {
            log.error("微信公众号菜单创建失败", e)
            throw e
        }
    }

    override fun createMiniAppQrcodeUnlimitBytes(
        appName: String,
        scene: String,
        page: String?,
        checkPath: Boolean,
        envVersion: String,
        width: Int,
        autoColor: Boolean,
        lineColor: WechatQrcodeLineColor?,
        isHyaline: Boolean
    ): ByteArray {
        val maService = wxMaMultiServices.getWxMaService(appName)
        return maService.qrcodeService.createWxaCodeUnlimitBytes(
            scene,
            page,
            checkPath,
            envVersion,
            width,
            autoColor,
            lineColor?.let {
                WxMaCodeLineColor(it.red.toString(), it.green.toString(), it.blue.toString())
            },
            isHyaline
        )
    }
}
