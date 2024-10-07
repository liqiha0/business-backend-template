package io.github.liqiha0.template.core.unit

import io.github.liqiha0.template.core.domain.model.iam.WechatIdentity
import io.github.liqiha0.template.core.domain.shared.toNonBlankString
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class WechatIdentityTest {
    @Test
    fun `更新 unionId 不改变微信身份的集合语义`() {
        val identity = WechatIdentity("app".toNonBlankString(), "open".toNonBlankString(), "union-before".toNonBlankString(), "realm".toNonBlankString())
        val identities = mutableSetOf(identity)
        identity.unionId = "union-after".toNonBlankString()
        assertThat(identities).contains(identity)
        assertThat(identity).isEqualTo(WechatIdentity("app".toNonBlankString(), "open".toNonBlankString(), null, "realm".toNonBlankString()))
    }
}
