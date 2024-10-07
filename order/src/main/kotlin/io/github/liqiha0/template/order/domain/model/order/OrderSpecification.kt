package io.github.liqiha0.template.order.domain.model.order

import org.springframework.data.jpa.domain.PredicateSpecification
import java.util.UUID

object OrderSpecification {
    fun idEqual(id: String): PredicateSpecification<Order<*>> {
        return PredicateSpecification { root, criteriaBuilder ->
            criteriaBuilder.equal(root.get<String>("id"), id)
        }
    }

    fun principalIdEqual(principalId: UUID): PredicateSpecification<Order<*>> {
        return PredicateSpecification { root, criteriaBuilder ->
            criteriaBuilder.equal(root.get<UUID>("principalId"), principalId)
        }
    }
}
