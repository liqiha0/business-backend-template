package io.github.liqiha0.template.core.application

import io.github.liqiha0.template.core.domain.model.iam.*
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.shared.NonBlankString
import io.github.liqiha0.template.core.domain.specification.PrincipalSpecification
import io.github.liqiha0.template.core.infrastructure.config.SuperuserProperties
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.DisabledException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import kotlin.jvm.optionals.getOrNull

@Service
class PasswordLoginService(
    private val principalRepository: PrincipalRepository,
    private val passwordEncoder: PasswordEncoder,
    private val tokenManager: TokenManager,
    private val superuser: SuperuserProperties,
) {
    fun login(username: String, password: String, realm: String? = null): Token {
        if (superuser.enabled && username == superuser.username && realm == superuser.realm) {
            val superuserPassword = superuser.password
                ?: throw IllegalStateException("启用超级用户时必须显式配置 core.security.superuser.password")
            val matches = passwordEncoder.matches(password, passwordEncoder.encode(superuserPassword))
            if (!matches) {
                throw BadCredentialsException("用户名或密码错误")
            }
            if (superuser.accessToken.isNotBlank()) {
                return Token(superuser.principalId, NonBlankString(superuser.accessToken))
            }
            val superuserAccount = principalRepository.findByIdOrNull(superuser.principalId)
                ?: throw BadCredentialsException("用户名或密码错误")
            return tokenManager.createToken(superuserAccount.id)
        }

        val account = principalRepository.findOne(
            PrincipalSpecification.hasIdentity(UsernameIdentity::class, "username", username, realm)
        ).getOrNull()
            ?: principalRepository.findOne(
                PrincipalSpecification.hasIdentity(PhoneIdentity::class, "phone", username, realm)
            ).getOrNull()
            ?: throw BadCredentialsException("用户名或密码错误")

        if (account.disabled) {
            throw DisabledException("账号已禁用")
        }

        val passwordCredential = account.getCredential<PasswordCredential>()
            ?: throw BadCredentialsException("用户名或密码错误")

        if (!passwordEncoder.matches(password, passwordCredential.passwordHash)) {
            throw BadCredentialsException("用户名或密码错误")
        }

        return tokenManager.createToken(account.id)
    }
}
