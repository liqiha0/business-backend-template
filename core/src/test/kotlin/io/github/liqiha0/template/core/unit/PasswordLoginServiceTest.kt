package io.github.liqiha0.template.core.unit

import io.github.liqiha0.template.core.application.PasswordLoginService
import io.github.liqiha0.template.core.application.TokenManager
import io.github.liqiha0.template.core.domain.model.iam.PasswordCredential
import io.github.liqiha0.template.core.domain.model.iam.Principal
import io.github.liqiha0.template.core.domain.model.iam.UsernameIdentity
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.shared.toNonBlankString
import io.github.liqiha0.template.core.infrastructure.config.SuperuserProperties
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.data.jpa.domain.PredicateSpecification
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.DisabledException
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.Optional

class PasswordLoginServiceTest {
    private val repository = Mockito.mock(PrincipalRepository::class.java)
    private val passwordEncoder = Mockito.mock(PasswordEncoder::class.java)
    private val tokenManager = Mockito.mock(TokenManager::class.java)
    private val service = PasswordLoginService(repository, passwordEncoder, tokenManager, SuperuserProperties())

    @Test
    fun `不存在账号时抛出统一凭证异常`() {
        Mockito.`when`(repository.findOne(Mockito.any<PredicateSpecification<Principal>>())).thenReturn(Optional.empty())
        assertBadCredentials { service.login("missing", "bad") }
    }

    @Test
    fun `账号没有密码凭证时抛出统一凭证异常`() {
        Mockito.`when`(repository.findOne(Mockito.any<PredicateSpecification<Principal>>())).thenReturn(Optional.of(principal()))
        assertBadCredentials { service.login("alice", "bad") }
    }

    @Test
    fun `密码错误时抛出统一凭证异常`() {
        val principal = principal(setOf(PasswordCredential("encoded")))
        Mockito.`when`(repository.findOne(Mockito.any<PredicateSpecification<Principal>>())).thenReturn(Optional.of(principal))
        Mockito.`when`(passwordEncoder.matches("bad", "encoded")).thenReturn(false)
        assertBadCredentials { service.login("alice", "bad") }
    }

    @Test
    fun `禁用账号抛出禁用异常`() {
        val principal = principal().apply { disabled = true }
        Mockito.`when`(repository.findOne(Mockito.any<PredicateSpecification<Principal>>())).thenReturn(Optional.of(principal))
        assertThatThrownBy { service.login("alice", "bad") }
            .isInstanceOf(DisabledException::class.java)
            .hasMessage("账号已禁用")
    }

    private fun principal(credentials: Set<PasswordCredential> = emptySet()) = Principal(
        identities = setOf(UsernameIdentity("alice".toNonBlankString())), credentials = credentials,
    )

    private fun assertBadCredentials(block: () -> Unit) {
        assertThatThrownBy(block).isInstanceOf(BadCredentialsException::class.java).hasMessage("用户名或密码错误")
    }
}
