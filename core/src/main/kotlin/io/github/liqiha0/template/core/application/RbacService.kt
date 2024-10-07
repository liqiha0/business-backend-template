package io.github.liqiha0.template.core.application

import io.github.liqiha0.template.core.domain.model.iam.Administrator
import io.github.liqiha0.template.core.domain.model.iam.Authority
import io.github.liqiha0.template.core.domain.model.iam.Role
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.repository.RoleRepository
import io.github.liqiha0.template.core.domain.service.AuthorityRegistry
import io.github.liqiha0.template.core.infrastructure.config.SuperuserProperties
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class RbacService(
    private val principalRepository: PrincipalRepository,
    private val roleRepository: RoleRepository,
    private val authorityRegistry: AuthorityRegistry,
    private val superuser: SuperuserProperties,
) {

    @Transactional
    fun createRole(displayName: String, authorities: Set<String>): Role {
        val role = Role(displayName, authorities)
        return this.roleRepository.save(role)
    }

    @Transactional
    fun deleteRole(id: UUID) {
        val role = this.roleRepository.findById(id).orElseThrow()
        this.roleRepository.delete(role)
    }

    @Transactional
    fun updateRole(id: UUID, displayName: String, authorities: Set<String>) {
        val role = this.roleRepository.findById(id).orElseThrow()
        role.displayName = displayName
        role.authority = authorities
        this.roleRepository.save(role)
    }

    fun getAuthoritiesOfAccount(id: UUID): Set<Authority> {
        if (superuser.enabled && id == superuser.principalId) {
            return getAuthoritiesOfSuperuser()
        }

        val account = this.principalRepository.findByIdOrNull(id) ?: throw NoSuchElementException()

        val roles = this.roleRepository.findAllById(account.roleIds)
        return buildSet {
            roles.forEach { role ->
                role.authority.forEach { authorityKey ->
                    this@RbacService.authorityRegistry.getAuthority(authorityKey)?.let { authority ->
                        add(authority)
                        addAll(getChildAuthorities(authority))
                    }
                }
            }
        }
    }

    fun getAuthoritiesOfSuperuser(): Set<Authority> {
        return setOf(Administrator) + getChildAuthorities(Administrator)
    }

    private fun getChildAuthorities(authority: Authority): Set<Authority> {
        return this.authorityRegistry.getAllAuthorities()
            .filter { it.parent == authority }
            .flatMap { child -> setOf(child) + getChildAuthorities(child) }
            .toSet()
    }
}