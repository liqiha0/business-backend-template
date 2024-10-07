package io.github.liqiha0.template.storage.infrastructure.config

import io.github.liqiha0.template.storage.domain.model.StorageRoute
import io.github.liqiha0.template.storage.domain.model.StorageRoutePolicy
import io.github.liqiha0.template.storage.domain.service.StorageRouteResolver

class ConfigStorageRouteResolver(
    private val properties: S3StorageProperties,
) : StorageRouteResolver {
    override fun resolve(route: StorageRoute): StorageRoutePolicy {
        val routeProperties = properties.routes[route.value]
            ?: throw IllegalArgumentException("未配置 storage route: ${route.value}")

        return StorageRoutePolicy(
            route = route,
            bucket = routeProperties.bucket,
            keyPrefix = routeProperties.keyPrefix,
            publicBaseUrl = routeProperties.publicBaseUrl,
            uploadTtl = routeProperties.uploadTtl,
        )
    }
}
