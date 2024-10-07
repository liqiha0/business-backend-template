package io.github.liqiha0.template.core.application

import io.github.liqiha0.template.core.domain.model.iam.*
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.repository.TokenRepository
import io.github.liqiha0.template.core.domain.shared.BusinessException
import io.github.liqiha0.template.core.domain.shared.toNonBlankString
import io.github.liqiha0.template.core.domain.specification.PrincipalSpecification
import io.github.liqiha0.template.core.domain.specification.TokenSpecification.principalIdEqual
import org.springframework.stereotype.Service
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class PrincipalApplicationService(
    private val principalRepository: PrincipalRepository,
    private val tokenRepository: TokenRepository,
    private val passwordEncoder: PasswordEncoder,
) {
    @Transactional
    fun createPrincipal(username: String, password: String, roleIds: Set<UUID> = emptySet(), realm: String? = null): Principal {
        val exists = principalRepository.count(
            PrincipalSpecification.hasIdentity(UsernameIdentity::class, "username", username, realm)
        ) > 0
        if (exists) {
            throw BusinessException("用户名已存在")
        }

        val identity = UsernameIdentity(username.toNonBlankString(), realm?.toNonBlankString())
        val credential = PasswordCredential(requireNotNull(passwordEncoder.encode(password)))
        val principal = Principal(
            roleIds = roleIds,
            identities = setOf(identity),
            credentials = setOf(credential),
            realm = realm
        )
        return principalRepository.save(principal)
    }

    @Transactional
    fun deletePrincipal(principalId: UUID) {
        tokenRepository.delete(principalIdEqual(principalId))
        principalRepository.deleteById(principalId)
    }

    @Transactional
    fun ban(userId: UUID) {
        val account = this.principalRepository.findById(userId).orElseThrow()
        account.disabled = true
        this.principalRepository.save(account)
        this.tokenRepository.delete(principalIdEqual(userId))
    }

    @Transactional
    fun unban(userId: UUID) {
        val account = this.principalRepository.findById(userId).orElseThrow()
        account.disabled = false
        this.principalRepository.save(account)
    }

    /**
     * 修改用户密码（需验证旧密码）
     */
    @Transactional
    fun changePassword(principalId: UUID, oldPassword: String, newPassword: String) {
        val principal = principalRepository.findById(principalId)
            .orElseThrow { BusinessException("用户不存在") }

        val passwordCredential = principal.getCredential<PasswordCredential>()
            ?: throw BusinessException("该用户没有密码凭证")

        if (!passwordEncoder.matches(oldPassword, passwordCredential.passwordHash)) {
            throw BusinessException("旧密码错误")
        }

        passwordCredential.passwordHash = requireNotNull(passwordEncoder.encode(newPassword))
        principalRepository.save(principal)
    }

    /**
     * 重置用户密码（管理员操作，无需验证旧密码）
     */
    @Transactional
    fun resetPassword(principalId: UUID, newPassword: String) {
        val principal = principalRepository.findById(principalId)
            .orElseThrow { BusinessException("用户不存在") }

        val passwordCredential = principal.getCredential<PasswordCredential>()
        if (passwordCredential != null) {
            passwordCredential.passwordHash = requireNotNull(passwordEncoder.encode(newPassword))
        } else {
            principal.addCredential(PasswordCredential(requireNotNull(passwordEncoder.encode(newPassword))))
        }
        principalRepository.save(principal)
    }
}
