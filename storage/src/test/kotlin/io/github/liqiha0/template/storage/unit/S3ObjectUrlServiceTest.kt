package io.github.liqiha0.template.storage.unit

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import io.github.liqiha0.template.storage.infrastructure.config.S3StorageProperties
import io.github.liqiha0.template.storage.infrastructure.s3.S3ObjectUrlService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

class S3ObjectUrlServiceTest {
    @Test
    fun `publicBaseUrl 对对象 key 做 URI path 编码并保留层级`() {
        val properties = S3StorageProperties(
            region = "us-east-1",
            endpoint = "https://s3.example.com",
            routes = mapOf(
                "media" to S3StorageProperties.RouteProperties(
                    bucket = "media-bucket",
                    publicBaseUrl = "https://cdn.example.com/assets/",
                )
            ),
        )
        val service = S3ObjectUrlService(
            properties,
            mock(S3Client::class.java),
            mock(S3Presigner::class.java),
        )

        val url = service.publicUrl(StorageObjectRef("media-bucket", "folder/空 格#?.txt"))

        assertThat(url).isEqualTo(
            "https://cdn.example.com/assets/folder/%E7%A9%BA%20%E6%A0%BC%23%3F.txt"
        )
        assertThat(URI.create(url).path).isEqualTo("/assets/folder/空 格#?.txt")
    }

    @Test
    fun `SDK URL 不可用时 fallback URL 仍编码对象 key`() {
        val service = S3ObjectUrlService(
            S3StorageProperties(
                region = "us-east-1",
                endpoint = "https://s3.example.com",
                pathStyleAccess = true,
            ),
            mock(S3Client::class.java),
            mock(S3Presigner::class.java),
        )

        val url = service.publicUrl(StorageObjectRef("media-bucket", "folder/空 格#?.txt"))

        assertThat(url).isEqualTo(
            "https://s3.example.com/media-bucket/folder/%E7%A9%BA%20%E6%A0%BC%23%3F.txt"
        )
    }
}
