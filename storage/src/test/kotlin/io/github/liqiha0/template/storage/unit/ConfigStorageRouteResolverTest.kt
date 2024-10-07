package io.github.liqiha0.template.storage.unit

import io.github.liqiha0.template.storage.domain.model.StorageRoute
import io.github.liqiha0.template.storage.infrastructure.config.ConfigStorageRouteResolver
import io.github.liqiha0.template.storage.infrastructure.config.S3StorageProperties
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.time.Duration

class ConfigStorageRouteResolverTest {
    private val routeProperties = S3StorageProperties.RouteProperties(
        bucket = "media-bucket",
        keyPrefix = "public/media",
        publicBaseUrl = "https://cdn.example.com/assets",
        uploadTtl = Duration.ofMinutes(3),
    )
    private val resolver = ConfigStorageRouteResolver(
        S3StorageProperties(
            region = "us-east-1",
            endpoint = "https://s3.example.com",
            routes = mapOf("media" to routeProperties),
        )
    )

    @Test
    fun `映射 route 的完整存储策略`() {
        val route = StorageRoute("media")

        val policy = resolver.resolve(route)

        assertThat(policy.route).isEqualTo(route)
        assertThat(policy.bucket).isEqualTo(routeProperties.bucket)
        assertThat(policy.keyPrefix).isEqualTo(routeProperties.keyPrefix)
        assertThat(policy.publicBaseUrl).isEqualTo(routeProperties.publicBaseUrl)
        assertThat(policy.uploadTtl).isEqualTo(routeProperties.uploadTtl)
    }

    @Test
    fun `未知 route 抛出包含 route 名称的清晰错误`() {
        assertThatThrownBy { resolver.resolve(StorageRoute("missing")) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("未配置 storage route: missing")
    }
}
