package io.github.liqiha0.template.notification.domain.exception

open class SmsException(
    override val message: String,
    override val cause: Throwable? = null
) : RuntimeException(message, cause)

class InvalidPhoneNumberException(
    message: String = "手机号格式无效",
    cause: Throwable? = null
) : SmsException(message, cause)

class InsufficientBalanceException(
    message: String = "短信余额不足",
    cause: Throwable? = null
) : SmsException(message, cause)

class TemplateNotFoundException(
    message: String = "短信模板不存在或未审核通过",
    cause: Throwable? = null
) : SmsException(message, cause)

class SignatureNotFoundException(
    message: String = "短信签名不存在或未审核通过",
    cause: Throwable? = null
) : SmsException(message, cause)

class SmsProviderException(
    message: String,
    cause: Throwable? = null
) : SmsException(message, cause)
