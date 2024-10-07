package io.github.liqiha0.template.core.domain.specification

import io.github.liqiha0.template.core.domain.model.iam.Token
import org.springframework.data.jpa.domain.PredicateSpecification
import java.util.*

object TokenSpecification {
    fun accessTokenEqual(accessToken: String): PredicateSpecification<Token> = PredicateSpecification<Token> { root, criteriaBuilder ->
        criteriaBuilder.equal(root.get<String>("accessToken"), accessToken)
    }

    fun principalIdEqual(userId: UUID): PredicateSpecification<Token> = PredicateSpecification<Token> { root, criteriaBuilder ->
        criteriaBuilder.equal(root.get<UUID>("principalId"), userId)
    }
}
