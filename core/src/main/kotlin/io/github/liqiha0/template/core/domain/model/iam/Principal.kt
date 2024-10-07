package io.github.liqiha0.template.core.domain.model.iam

import io.github.liqiha0.template.core.domain.shared.AuditableAggregateRoot
import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import java.util.*

@Entity
open class Principal(
    @Type(JsonType::class)
    @Column(columnDefinition = "jsonb", nullable = false)
    var roleIds: Set<UUID> = emptySet(),
    identities: Set<Identity>,
    credentials: Set<Credential> = emptySet(),
    @Column(nullable = true) val realm: String? = null,
    disabled: Boolean = false
) : AuditableAggregateRoot<Principal>() {

    init {
        require(identities.isNotEmpty())
    }

    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true)
    @JoinColumn(name = "principal_id", nullable = false)
    protected var _identities = identities.toMutableSet()
    val identities: Set<Identity> get() = this._identities

    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true)
    @JoinColumn(name = "principal_id", nullable = false)
    private var _credentials = credentials.toMutableSet()
    val credentials: Set<Credential> get() = this._credentials

    @Id
    val id: UUID = UUID.randomUUID()

    @Column(nullable = false)
    var disabled: Boolean = disabled
        set(value) {
            if (field != value) {
                field = value
                val event = if (value) {
                    PrincipalDisabledEvent(this.id)
                } else {
                    PrincipalEnabledEvent(this.id)
                }
                this.registerEvent(event)
            }
        }

    init {
        this.registerEvent(PrincipalCreatedEvent(this.id))
    }

    fun addIdentity(identity: Identity) {
        this._identities.add(identity)
    }

    fun removeIdentity(identity: Identity) {
        this._identities.remove(identity)
    }

    fun addCredential(credential: Credential) {
        this._credentials.add(credential)
    }
}

inline fun <reified T : Identity> Principal.getIdentity(): T? =
    this.identities.find { it is T } as T?

inline fun <reified T : Identity> Principal.getIdentity(predicate: (T) -> Boolean): T? =
    this.identities.find { it is T && predicate(it as T) } as T?

inline fun <reified T : Credential> Principal.getCredential(): T? =
    this.credentials.find { it is T } as T?

inline fun <reified T : Credential> Principal.getCredential(predicate: (T) -> Boolean): T? =
    this.credentials.find { it is T && predicate(it as T) } as T?

class PrincipalDisabledEvent(val principalId: UUID)
class PrincipalEnabledEvent(val principalId: UUID)
class PrincipalCreatedEvent(val principalId: UUID)
