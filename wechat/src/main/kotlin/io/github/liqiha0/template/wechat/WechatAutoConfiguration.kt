package io.github.liqiha0.template.wechat

import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.wechat.application.WechatAuthService
import io.github.liqiha0.template.wechat.domain.gateway.WechatGateway
import io.github.liqiha0.template.wechat.domain.service.WechatIdentityService
import io.github.liqiha0.template.wechat.infrastructure.gateway.WechatGatewayImpl
import me.chanjar.weixin.mp.api.WxMpService
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

@AutoConfiguration(
    afterName = [
        "com.binarywang.spring.starter.wxjava.miniapp.autoconfigure.WxMaMultiAutoConfiguration",
        "com.binarywang.spring.starter.wxjava.mp.config.WxMpAutoConfiguration",
    ]
)
class WechatAutoConfiguration {
    @Bean
    @ConditionalOnBean(WxMaMultiServices::class, WxMpService::class)
    @ConditionalOnMissingBean(WechatGateway::class)
    fun wechatGateway(wxMaMultiServices: WxMaMultiServices, wxMpService: WxMpService): WechatGateway =
        WechatGatewayImpl(wxMaMultiServices, wxMpService)

    @Bean
    @ConditionalOnBean(PrincipalRepository::class)
    @ConditionalOnMissingBean(WechatIdentityService::class)
    fun wechatIdentityService(principalRepository: PrincipalRepository): WechatIdentityService =
        WechatIdentityService(principalRepository)

    @Bean
    @ConditionalOnBean(WechatGateway::class, PrincipalRepository::class, WechatIdentityService::class)
    @ConditionalOnMissingBean(WechatAuthService::class)
    fun wechatAuthService(
        wechatGateway: WechatGateway,
        principalRepository: PrincipalRepository,
        wechatIdentityService: WechatIdentityService,
    ): WechatAuthService = WechatAuthService(wechatGateway, principalRepository, wechatIdentityService)
}
