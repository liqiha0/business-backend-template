package io.github.liqiha0.template.core.domain.specification

import io.github.liqiha0.template.core.domain.model.iam.*
import jakarta.persistence.criteria.JoinType
import jakarta.persistence.criteria.Predicate
import jakarta.persistence.criteria.Path
import org.springframework.data.jpa.domain.PredicateSpecification
import kotlin.reflect.KClass

object PrincipalSpecification {

    fun <T : Identity> hasIdentity(
        type: Class<T>,
        field: String,
        value: Any,
        realm: String? = null
    ): PredicateSpecification<Principal> {
        return PredicateSpecification { root, cb ->
            val predicates = mutableListOf<Predicate>()

            predicates += if (realm == null) {
                cb.isNull(root.get<String>("realm"))
            } else {
                cb.equal(root.get<String>("realm"), realm)
            }

            val identityJoin = root.join<Principal, Identity>("_identities", JoinType.INNER)
            val typedIdentityPath = typedIdentityPath(identityJoin, cb, type)
            predicates += cb.equal(typedIdentityPath.get<Any>(field), value)

            cb.and(*predicates.toTypedArray())
        }
    }

    private fun <T : Identity> typedIdentityPath(
        identityJoin: Path<Identity>,
        cb: jakarta.persistence.criteria.CriteriaBuilder,
        type: Class<T>
    ): Path<T> = cb.treat(identityJoin, type)

    fun <T : Identity> hasIdentity(
        type: KClass<T>,
        field: String,
        value: Any,
        realm: String? = null
    ): PredicateSpecification<Principal> = hasIdentity(type.java, field, value, realm)

    fun hasUsername(username: String): PredicateSpecification<Principal> =
        hasIdentity(UsernameIdentity::class, "username", username)

    fun hasOpenId(openId: String): PredicateSpecification<Principal> =
        hasIdentity(WechatIdentity::class, "openId", openId)

    fun hasWechatIdentity(
        appId: String,
        openId: String,
        realm: String? = null,
    ): PredicateSpecification<Principal> {
        return PredicateSpecification { root, cb ->
            val predicates = mutableListOf<Predicate>()

            predicates += if (realm == null) {
                cb.isNull(root.get<String>("realm"))
            } else {
                cb.equal(root.get<String>("realm"), realm)
            }

            val identityJoin = root.join<Principal, Identity>("_identities", JoinType.INNER)
            val wechatIdentity = typedIdentityPath(identityJoin, cb, WechatIdentity::class.java)
            predicates += cb.equal(wechatIdentity.get<Any>("appId"), appId)
            predicates += cb.equal(wechatIdentity.get<Any>("openId"), openId)

            cb.and(*predicates.toTypedArray())
        }
    }

    fun hasPhone(phone: String, realm: String? = null): PredicateSpecification<Principal> =
        hasIdentity(PhoneIdentity::class, "phone", phone, realm)

    fun hasWechatUnionId(unionId: String): PredicateSpecification<Principal> =
        hasIdentity(WechatIdentity::class, "unionId", unionId)
}
