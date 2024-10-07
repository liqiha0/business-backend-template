package io.github.liqiha0.template.core.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.util.UUID

@ConfigurationProperties("core.security.superuser")
data class SuperuserProperties(
    val username: String = "root",
    val password: String? = null,
    val enabled: Boolean = false,
    val realm: String? = null,
    val accessToken: String = UUID.randomUUID().toString(),
    val principalId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000000")
) {
    init {
        check(!enabled || !password.isNullOrBlank()) {
            "启用超级用户时必须显式配置 core.security.superuser.password"
        }
    }
}
