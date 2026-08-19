package io.github.liqiha0.template.vben5.interfaces.controller

import io.github.liqiha0.template.core.application.PasswordLoginService
import io.github.liqiha0.template.core.application.RbacService
import io.github.liqiha0.template.core.domain.model.iam.Authority
import io.github.liqiha0.template.core.domain.model.iam.UsernameIdentity
import io.github.liqiha0.template.core.domain.model.iam.getIdentity
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.shared.BusinessException
import io.github.liqiha0.template.core.infrastructure.config.SuperuserProperties
import io.github.liqiha0.template.core.utils.principalId
import io.github.liqiha0.template.vben5.interfaces.response.Vben5Response
import io.github.liqiha0.template.vben5.interfaces.response.Vben5Result
import io.github.liqiha0.template.vben5.interfaces.response.vben5Success
import io.swagger.v3.oas.annotations.Operation
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody

@Vben5Response
open class Vben5SystemController(
    private val passwordLoginService: PasswordLoginService,
    private val principalRepository: PrincipalRepository,
    private val rbacService: RbacService,
    private val superuserProperties: SuperuserProperties,
) {
    protected open val loginRealm: String? = null

    data class LoginBody(val username: String, val password: String)

    @PostMapping("/auth/login")
    fun login(@RequestBody body: LoginBody): Vben5Result<out Any> {
        val (username, password) = body
        val token = try {
            this.passwordLoginService.login(username, password, loginRealm)
        } catch (e: AuthenticationException) {
            throw BusinessException(e.message, cause = e)
        }
        val roles = this.rbacService.getAuthoritiesOfAccount(token.principalId).map(Authority::key)
        return vben5Success(
            mapOf(
                "roles" to roles,
                "userId" to token.principalId.toString(),
                "username" to username,
                "accessToken" to token.accessToken,
                "realName" to username
            )
        )
    }

    @GetMapping("/auth/codes")
    fun codes(): Vben5Result<List<String>> {
        return vben5Success(emptyList())
    }

    @GetMapping("/user/info")
    @Operation(summary = "获取用户信息")
    fun getUserInfo(@AuthenticationPrincipal principal: User): Map<String, Any> {
        if (superuserProperties.enabled && principal.username == superuserProperties.principalId.toString()) {
            val roles = this.rbacService.getAuthoritiesOfAccount(superuserProperties.principalId).map(Authority::key)
            val id = superuserProperties.principalId.toString()
            val username = superuserProperties.username
            return mapOf(
                "userId" to id,
                "username" to username,
                "realName" to username,
                "roles" to roles
            )
        }

        val account = this.principalRepository.findById(principal.principalId).orElseThrow()
        val credential = account.getIdentity<UsernameIdentity>()
        return mapOf(
            "userId" to account.id.toString(),
            "username" to (credential?.username ?: "未知"),
            "realName" to (credential?.username ?: "未知"),
            "roles" to this.rbacService.getAuthoritiesOfAccount(account.id).map(Authority::key)
        )
    }
}
