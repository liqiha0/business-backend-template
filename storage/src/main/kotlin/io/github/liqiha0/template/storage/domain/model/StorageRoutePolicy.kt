package io.github.liqiha0.template.storage.domain.model

import java.time.Duration

data class StorageRoutePolicy(
    val route: StorageRoute,
    val bucket: String,
    val keyPrefix: String? = null,
    val publicBaseUrl: String? = null,
    val uploadTtl: Duration = Duration.ofMinutes(10),
)
