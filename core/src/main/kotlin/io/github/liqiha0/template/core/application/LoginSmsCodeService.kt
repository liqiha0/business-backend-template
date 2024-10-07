package io.github.liqiha0.template.core.application

interface LoginSmsCodeService {
    fun send(phoneNumber: String)

    fun verify(codeId: String, code: String): Boolean
}