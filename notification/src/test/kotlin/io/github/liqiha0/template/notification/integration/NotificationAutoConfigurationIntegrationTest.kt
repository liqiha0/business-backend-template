package io.github.liqiha0.template.notification.integration

import io.github.liqiha0.template.notification.NotificationAutoConfiguration
import io.github.liqiha0.template.notification.domain.service.SmsService
import io.github.liqiha0.template.notification.domain.service.WechatNotificationService
import io.github.liqiha0.template.notification.infrastructure.ConsoleLogSmsService
import io.github.liqiha0.template.notification.infrastructure.NoopWechatNotificationService
import io.github.liqiha0.template.notification.infrastructure.WxMpWechatNotificationService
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

class NotificationAutoConfigurationIntegrationTest {
    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(NotificationAutoConfiguration::class.java))

    @Test
    fun `应通过 imports 注册自动配置`() {
        val candidates = ImportCandidates.load(AutoConfiguration::class.java, javaClass.classLoader)

        assertThat(candidates).contains(NotificationAutoConfiguration::class.qualifiedName)
    }

    @Test
    fun `缺少通知配置和 SDK Bean 时应用仍可启动`() {
        contextRunner.run { context ->
            assertThat(context).hasNotFailed()
            assertThat(context).doesNotHaveBean(SmsService::class.java)
            assertThat(context).doesNotHaveBean(WechatNotificationService::class.java)
        }
    }

    @Test
    fun `显式选择 noop 时注册唯一 Noop 微信通知服务`() {
        contextRunner
            .withPropertyValues("notification.wechat.provider=noop")
            .run { context ->
                assertThat(context).hasSingleBean(WechatNotificationService::class.java)
                assertThat(context).hasSingleBean(NoopWechatNotificationService::class.java)
            }
    }

    @Test
    fun `WxMpService 存在时注册真实微信通知服务`() {
        contextRunner
            .withUserConfiguration(WxMpConfiguration::class.java)
            .run { context ->
                assertThat(context).hasSingleBean(WechatNotificationService::class.java)
                assertThat(context).hasSingleBean(WxMpWechatNotificationService::class.java)
                assertThat(context).doesNotHaveBean(NoopWechatNotificationService::class.java)
            }
    }

    @Test
    fun `console_log 注册控制台短信服务`() {
        contextRunner
            .withPropertyValues("notification.sms.provider=console_log")
            .run { context ->
                assertThat(context).hasSingleBean(SmsService::class.java)
                assertThat(context).hasSingleBean(ConsoleLogSmsService::class.java)
            }
    }

    @Test
    fun `ucloud 缺少嵌套配置时启动失败且错误可定位`() {
        contextRunner
            .withPropertyValues("notification.sms.provider=ucloud")
            .run { context ->
                assertThat(context).hasFailed()
                assertThat(context.startupFailure)
                    .hasRootCauseInstanceOf(IllegalStateException::class.java)
                    .hasRootCauseMessage("UCloud properties must be set when provider is UCLOUD")
            }
    }

    @Test
    fun `非法短信 provider 绑定失败`() {
        contextRunner
            .withPropertyValues("notification.sms.provider=invalid")
            .run { context ->
                assertThat(context).hasFailed()
                assertThat(context.startupFailure).rootCause().hasMessageContaining("invalid")
            }
    }

    @Test
    fun `消费者提供通知扩展 Bean 时默认实现应退让`() {
        contextRunner
            .withUserConfiguration(CustomNotificationConfiguration::class.java)
            .withPropertyValues(
                "notification.sms.provider=console_log",
                "notification.wechat.provider=noop",
            )
            .run { context ->
                assertThat(context).hasSingleBean(SmsService::class.java)
                assertThat(context).hasSingleBean(WechatNotificationService::class.java)
                assertThat(context).doesNotHaveBean(NoopWechatNotificationService::class.java)
                assertThat(context.getBean<SmsService>()).isSameAs(context.getBean("customSmsService"))
                assertThat(context.getBean<WechatNotificationService>())
                    .isSameAs(context.getBean("customWechatNotificationService"))
            }
    }

    @Configuration(proxyBeanMethods = false)
    class CustomNotificationConfiguration {
        @Bean
        fun customSmsService(): SmsService = mock(SmsService::class.java)

        @Bean
        fun customWechatNotificationService(): WechatNotificationService = mock(WechatNotificationService::class.java)
    }

    @Configuration(proxyBeanMethods = false)
    class WxMpConfiguration {
        @Bean
        fun wxMpService(): WxMpService = mock(WxMpService::class.java)
    }
}
