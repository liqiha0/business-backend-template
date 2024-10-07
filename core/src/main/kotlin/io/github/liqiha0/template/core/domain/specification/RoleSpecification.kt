package io.github.liqiha0.template.core.domain.specification

import io.github.liqiha0.template.core.domain.model.iam.Role
import org.springframework.data.jpa.domain.PredicateSpecification

object RoleSpecification {
    fun displayNameLike(displayName: String): PredicateSpecification<Role> {
        return PredicateSpecification<Role> { root, criteriaBuilder ->
            criteriaBuilder.like(root.get("displayName"), displayName)
        }
    }
}
