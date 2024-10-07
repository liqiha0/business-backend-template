package io.github.liqiha0.template.core.unit

import io.github.liqiha0.template.core.infrastructure.config.SuperuserProperties
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class SuperuserPropertiesTest {
    @Test
    fun `启用超级用户时必须提供密码`() {
        assertThatThrownBy { SuperuserProperties(enabled = true) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("启用超级用户时必须显式配置 core.security.superuser.password")
    }
}
