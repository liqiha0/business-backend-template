package io.github.liqiha0.template.wechat.unit

import io.github.liqiha0.template.core.domain.model.iam.Principal
import io.github.liqiha0.template.core.domain.model.iam.WechatIdentity
import io.github.liqiha0.template.core.domain.repository.PrincipalRepository
import io.github.liqiha0.template.core.domain.shared.toNonBlankString
import io.github.liqiha0.template.wechat.domain.model.WechatAuthInfo
import io.github.liqiha0.template.wechat.domain.service.WechatIdentityService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.data.jpa.domain.PredicateSpecification
import java.util.Optional

class WechatIdentityServiceTest {
    private val repository = Mockito.mock(PrincipalRepository::class.java)
    private val service = WechatIdentityService(repository)

    @Test
    fun `同一 OpenID 的不同 appId 不合并或覆盖已有微信身份`() {
        val existing = Principal(
            identities = mutableSetOf(
                WechatIdentity(
                    appId = "app-a".toNonBlankString(),
                    openId = "shared-open-id".toNonBlankString(),
                    unionId = "union-a".toNonBlankString(),
                )
            )
        )
        Mockito.`when`(
            repository.findOne(Mockito.any<PredicateSpecification<Principal>>())
        ).thenReturn(Optional.empty(), Optional.of(existing))

        val reconciled = service.reconcile(
            WechatAuthInfo(
                appId = "app-b",
                openId = "shared-open-id",
                unionId = null,
                phone = "13800000000",
            )
        )

        val identities = reconciled.identities.filterIsInstance<WechatIdentity>()
            .associate { it.appId.value to (it.openId.value to it.unionId?.value) }
        assertThat(identities).containsExactlyInAnyOrderEntriesOf(
            mapOf(
                "app-a" to ("shared-open-id" to "union-a"),
                "app-b" to ("shared-open-id" to null),
            )
        )
    }

    @Test
    fun `微信返回空 unionId 时保留已有 unionId`() {
        val identity = WechatIdentity(
            appId = "app".toNonBlankString(),
            openId = "open-id".toNonBlankString(),
            unionId = "known-union-id".toNonBlankString(),
        )
        val existing = Principal(identities = mutableSetOf(identity))
        Mockito.`when`(
            repository.findOne(Mockito.any<PredicateSpecification<Principal>>())
        ).thenReturn(Optional.of(existing))

        service.reconcile(
            WechatAuthInfo(
                appId = "app",
                openId = "open-id",
                unionId = null,
            )
        )

        assertThat(identity.unionId?.value).isEqualTo("known-union-id")
    }
}
