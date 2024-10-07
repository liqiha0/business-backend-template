package io.github.liqiha0.template.storage.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "storage.s3")
data class S3StorageProperties(
    val region: String,
    val accessKeyId: String? = null,
    val secretAccessKey: String? = null,
    val sessionToken: String? = null,
    val endpoint: String,
    val pathStyleAccess: Boolean = false,
    val routes: Map<String, RouteProperties> = emptyMap(),
) {
    data class RouteProperties(
        val bucket: String,
        val publicBaseUrl: String? = null,
        val keyPrefix: String? = null,
        val uploadTtl: Duration = Duration.ofMinutes(10),
    )
}
