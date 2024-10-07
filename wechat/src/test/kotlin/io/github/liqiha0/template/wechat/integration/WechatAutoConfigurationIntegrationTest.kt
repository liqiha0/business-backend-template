package io.github.liqiha0.template.wechat.integration

import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.wechat.WechatAutoConfiguration
import io.github.liqiha0.template.wechat.application.WechatAuthService
import io.github.liqiha0.template.wechat.domain.gateway.WechatGateway
import io.github.liqiha0.template.wechat.domain.service.WechatIdentityService
import me.chanjar.weixin.mp.api.WxMpService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.context.annotation.ImportCandidates
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.beans.factory.getBean

class WechatAutoConfigurationIntegrationTest {
    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(WechatAutoConfiguration::class.java))

    @Test
    fun `应通过 imports 注册自动配置`() {
        val candidates = ImportCandidates.load(AutoConfiguration::class.java, javaClass.classLoader)

        assertThat(candidates).contains(WechatAutoConfiguration::class.qualifiedName)
    }

    @Test
    fun `缺少微信 SDK Bean 时应用仍可启动`() {
        contextRunner.run { context ->
            assertThat(context).hasNotFailed()
            assertThat(context).doesNotHaveBean(WechatGateway::class.java)
            assertThat(context).doesNotHaveBean(WechatAuthService::class.java)
        }
    }

    @Test
    fun `消费者提供 WechatGateway 时默认实现应退让`() {
        contextRunner
            .withUserConfiguration(CustomGatewayConfiguration::class.java)
            .run { context ->
                assertThat(context).hasSingleBean(WechatGateway::class.java)
                assertThat(context.getBean<WechatGateway>()).isSameAs(context.getBean("customWechatGateway"))
            }
    }

    @Test
    fun `SDK 和 repository 就绪时应装配微信服务`() {
        contextRunner
            .withUserConfiguration(WechatDependenciesConfiguration::class.java)
            .run { context ->
                assertThat(context).hasSingleBean(WechatGateway::class.java)
                assertThat(context).hasSingleBean(WechatIdentityService::class.java)
                assertThat(context).hasSingleBean(WechatAuthService::class.java)
            }
    }

    @Configuration(proxyBeanMethods = false)
    class CustomGatewayConfiguration {
        @Bean
        fun wxMaMultiServices(): WxMaMultiServices = mock(WxMaMultiServices::class.java)

        @Bean
        fun wxMpService(): WxMpService = mock(WxMpService::class.java)

        @Bean
        fun customWechatGateway(): WechatGateway = mock(WechatGateway::class.java)
    }

    @Configuration(proxyBeanMethods = false)
    class WechatDependenciesConfiguration {
        @Bean
        fun wxMaMultiServices(): WxMaMultiServices = mock(WxMaMultiServices::class.java)

        @Bean
        fun wxMpService(): WxMpService = mock(WxMpService::class.java)

        @Bean
        fun principalRepository(): PrincipalRepository = mock(PrincipalRepository::class.java)
    }
}
