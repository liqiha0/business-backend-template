package io.github.liqiha0.template.storage.domain.service

import io.github.liqiha0.template.storage.domain.model.StorageRoute
import io.github.liqiha0.template.storage.domain.model.StorageRoutePolicy

interface StorageRouteResolver {
    fun resolve(route: StorageRoute): StorageRoutePolicy
}
