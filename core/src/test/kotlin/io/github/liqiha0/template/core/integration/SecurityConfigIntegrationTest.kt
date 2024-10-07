package io.github.liqiha0.template.core.integration

import io.github.liqiha0.template.core.domain.service.AuthorityRegistry
import io.github.liqiha0.template.core.infrastructure.config.SecurityConfig
import io.github.liqiha0.template.core.infrastructure.security.BearerTokenFilter
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.security.access.hierarchicalroles.RoleHierarchy
import org.springframework.security.core.Authentication
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain

class SecurityConfigIntegrationTest {
    private val contextRunner = ApplicationContextRunner()
        .withUserConfiguration(SecurityConfig::class.java)
        .withBean(AuthorityRegistry::class.java, { AuthorityRegistry() })
        .withBean(AuthenticationProvider::class.java, {
            object : AuthenticationProvider {
                override fun authenticate(authentication: Authentication) = null
                override fun supports(authentication: Class<*>) = false
            }
        })

    @Test
    fun `默认应提供辅助 Bean 且不提供安全链`() {
        contextRunner.run { context ->
            assertThat(context).hasSingleBean(PasswordEncoder::class.java)
            assertThat(context).hasSingleBean(AuthenticationManager::class.java)
            assertThat(context).hasSingleBean(BearerTokenFilter::class.java)
            assertThat(context).hasSingleBean(RoleHierarchy::class.java)
            assertThat(context).doesNotHaveBean(SecurityFilterChain::class.java)
        }
    }

    @Test
    fun `消费者同类型 Bean 应覆盖默认实现`() {
        val passwordEncoder = BCryptPasswordEncoder()
        val authenticationManager = AuthenticationManager { it }
        val bearerTokenFilter = BearerTokenFilter(authenticationManager)
        val roleHierarchy = RoleHierarchy { it }

        contextRunner
            .withBean(PasswordEncoder::class.java, { passwordEncoder })
            .withBean(AuthenticationManager::class.java, { authenticationManager })
            .withBean(BearerTokenFilter::class.java, { bearerTokenFilter })
            .withBean(RoleHierarchy::class.java, { roleHierarchy })
            .run { context ->
                assertThat(context.getBean(PasswordEncoder::class.java)).isSameAs(passwordEncoder)
                assertThat(context.getBean(AuthenticationManager::class.java)).isSameAs(authenticationManager)
                assertThat(context.getBean(BearerTokenFilter::class.java)).isSameAs(bearerTokenFilter)
                assertThat(context.getBean(RoleHierarchy::class.java)).isSameAs(roleHierarchy)
            }
    }
}
