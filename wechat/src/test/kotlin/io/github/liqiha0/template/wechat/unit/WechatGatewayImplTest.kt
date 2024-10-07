package io.github.liqiha0.template.wechat.unit

import cn.binarywang.wx.miniapp.api.WxMaQrcodeService
import cn.binarywang.wx.miniapp.api.WxMaService
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices
import io.github.liqiha0.template.wechat.domain.gateway.WechatGateway
import io.github.liqiha0.template.wechat.domain.gateway.WechatQrcodeLineColor
import io.github.liqiha0.template.wechat.infrastructure.gateway.WechatGatewayImpl
import me.chanjar.weixin.mp.api.WxMpService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

class WechatGatewayImplTest {
    @Test
    fun `domain gateway 使用自身 lineColor 类型而不泄漏 SDK 类型`() {
        val method = WechatGateway::class.java.methods.single { it.name == "createMiniAppQrcodeUnlimitBytes" }

        assertThat(method.parameterTypes.map { it.name })
            .doesNotContain("cn.binarywang.wx.miniapp.bean.WxMaCodeLineColor")
            .contains(WechatQrcodeLineColor::class.java.name)
    }

    @Test
    fun `创建小程序码时完整转发参数并转换 lineColor`() {
        val multiServices = mock(WxMaMultiServices::class.java)
        val maService = mock(WxMaService::class.java)
        val qrcodeService = mock(WxMaQrcodeService::class.java)
        val expected = byteArrayOf(1, 2, 3)
        `when`(multiServices.getWxMaService("member-app")).thenReturn(maService)
        `when`(maService.qrcodeService).thenReturn(qrcodeService)
        `when`(
            qrcodeService.createWxaCodeUnlimitBytes(
                "member:42",
                "pages/member/detail",
                false,
                "trial",
                280,
                false,
                cn.binarywang.wx.miniapp.bean.WxMaCodeLineColor("12", "34", "56"),
                true,
            )
        ).thenReturn(expected)
        val gateway: WechatGateway = WechatGatewayImpl(multiServices, mock(WxMpService::class.java))

        val actual = gateway.createMiniAppQrcodeUnlimitBytes(
            appName = "member-app",
            scene = "member:42",
            page = "pages/member/detail",
            checkPath = false,
            envVersion = "trial",
            width = 280,
            autoColor = false,
            lineColor = WechatQrcodeLineColor(12, 34, 56),
            isHyaline = true,
        )

        assertThat(actual).isEqualTo(expected)
        verify(multiServices).getWxMaService("member-app")
        verify(qrcodeService).createWxaCodeUnlimitBytes(
            "member:42",
            "pages/member/detail",
            false,
            "trial",
            280,
            false,
            cn.binarywang.wx.miniapp.bean.WxMaCodeLineColor("12", "34", "56"),
            true,
        )
    }

    @Test
    fun `lineColor 拒绝非法 RGB 值`() {
        org.assertj.core.api.Assertions.assertThatIllegalArgumentException()
            .isThrownBy { WechatQrcodeLineColor(256, 0, 0) }
    }
}
