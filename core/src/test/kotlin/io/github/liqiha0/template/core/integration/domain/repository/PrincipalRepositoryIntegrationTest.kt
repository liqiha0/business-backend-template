package io.github.liqiha0.template.core.integration.domain.repository

import io.github.liqiha0.template.core.domain.model.iam.PhoneIdentity
import io.github.liqiha0.template.core.domain.model.iam.Principal
import io.github.liqiha0.template.core.domain.model.iam.WechatIdentity
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.shared.toNonBlankString
import io.github.liqiha0.template.core.domain.specification.PrincipalSpecification
import io.github.liqiha0.template.core.support.CoreRepositoryIntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

@CoreRepositoryIntegrationTest
class PrincipalRepositoryIntegrationTest {

    @Autowired
    private lateinit var repository: PrincipalRepository

    @Test
    fun `按手机号规格查询应命中真实 PostgreSQL 中的手机号身份`() {
        val saved = repository.saveAndFlush(
            Principal(
                identities = setOf(PhoneIdentity("13800000000".toNonBlankString()))
            )
        )

        val found = repository.findOne(PrincipalSpecification.hasPhone("13800000000"))

        assertThat(found).isPresent
        assertThat(found.orElseThrow().id).isEqualTo(saved.id)
    }

    @Test
    fun `相同 OpenID 的不同 appId 应作为不同微信身份保存和查询`() {
        repository.saveAndFlush(
            Principal(
                identities = setOf(
                    WechatIdentity("app-a".toNonBlankString(), "shared-open-id".toNonBlankString())
                )
            )
        )
        val second = repository.saveAndFlush(
            Principal(
                identities = setOf(
                    WechatIdentity("app-b".toNonBlankString(), "shared-open-id".toNonBlankString())
                )
            )
        )

        val found = repository.findOne(
            PrincipalSpecification.hasWechatIdentity("app-b", "shared-open-id")
        )

        assertThat(found).isPresent
        assertThat(found.orElseThrow().id).isEqualTo(second.id)
    }
}
