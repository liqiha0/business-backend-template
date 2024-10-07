package io.github.liqiha0.template.core.domain.model.iam

import io.github.liqiha0.template.core.domain.shared.NonBlankString
import jakarta.persistence.*
import java.util.*

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
abstract class Identity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    abstract val realm: NonBlankString?
}

@Entity
@Table(uniqueConstraints = [UniqueConstraint(columnNames = ["realm", "username"])])
class UsernameIdentity(
    @Column(nullable = false)
    val username: NonBlankString,
    override val realm: NonBlankString? = null,
) : Identity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UsernameIdentity) return false
        return username == other.username
    }

    override fun hashCode(): Int = username.hashCode()
}

@Entity
@Table(uniqueConstraints = [UniqueConstraint(columnNames = ["realm", "phone"])])
class PhoneIdentity(
    val phone: NonBlankString,
    override val realm: NonBlankString? = null,
) : Identity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PhoneIdentity) return false
        return phone == other.phone
    }

    override fun hashCode(): Int = phone.hashCode()
}

@Entity
@Table(uniqueConstraints = [UniqueConstraint(columnNames = ["realm", "appId", "openId"])])
class WechatIdentity(
    @Column(nullable = false)
    val appId: NonBlankString,
    @Column(nullable = false)
    val openId: NonBlankString,
    @Column(nullable = true)
    var unionId: NonBlankString? = null,
    override val realm: NonBlankString? = null,
) : Identity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is WechatIdentity) return false
        return realm == other.realm && appId == other.appId && openId == other.openId
    }

    override fun hashCode(): Int {
        var result = realm?.hashCode() ?: 0
        result = 31 * result + appId.hashCode()
        result = 31 * result + openId.hashCode()
        return result
    }
}
