package io.github.liqiha0.template.core.infrastructure.config

import io.github.liqiha0.template.core.domain.model.iam.Authority
import io.github.liqiha0.template.core.domain.service.AuthorityRegistry
import io.github.liqiha0.template.core.infrastructure.security.BearerTokenFilter
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.access.hierarchicalroles.RoleHierarchy
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder


@Configuration
@EnableMethodSecurity
class SecurityConfig {

    @Bean
    @ConditionalOnMissingBean(BearerTokenFilter::class)
    fun bearerTokenFilter(authenticationManager: AuthenticationManager): BearerTokenFilter {
        return BearerTokenFilter(authenticationManager)
    }

    @Bean
    @ConditionalOnMissingBean(PasswordEncoder::class)
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }

    @Bean
    @ConditionalOnMissingBean(AuthenticationManager::class)
    fun authenticationManager(
        authenticationProviders: List<AuthenticationProvider>
    ): AuthenticationManager {
        return ProviderManager(authenticationProviders)
    }

    @Bean
    @ConditionalOnMissingBean(RoleHierarchy::class)
    fun roleHierarchy(authorityRegistry: AuthorityRegistry): RoleHierarchy {
        fun buildHierarchy(authority: Authority, hierarchy: StringBuilder, visited: MutableSet<Authority>) {
            if (visited.contains(authority)) return
            visited.add(authority)

            authority.parent?.let { parent ->
                hierarchy.append("${authority.key} > ${parent.key}\n")
                buildHierarchy(parent, hierarchy, visited)
            }
        }

        fun getHierarchy(): String {
            val hierarchy = StringBuilder()
            val visited = mutableSetOf<Authority>()

            authorityRegistry.getAllAuthorities().forEach { authority ->
                buildHierarchy(authority, hierarchy, visited)
            }

            return hierarchy.toString()
        }

        val roleHierarchy = RoleHierarchyImpl.fromHierarchy(getHierarchy())
        return roleHierarchy
    }
}
