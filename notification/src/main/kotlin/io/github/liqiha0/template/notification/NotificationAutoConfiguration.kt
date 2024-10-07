package io.github.liqiha0.template.notification

import io.github.liqiha0.template.notification.infrastructure.NoopWechatNotificationService
import io.github.liqiha0.template.notification.infrastructure.WxMpWechatNotificationService
import io.github.liqiha0.template.notification.infrastructure.config.NotificationConfiguration
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Import

@AutoConfiguration(
    afterName = ["com.binarywang.spring.starter.wxjava.mp.config.WxMpAutoConfiguration"]
)
@Import(
    WxMpWechatNotificationService::class,
    NoopWechatNotificationService::class,
    NotificationConfiguration::class,
)
class NotificationAutoConfiguration
