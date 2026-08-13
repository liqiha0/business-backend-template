package io.github.liqiha0.template.storage.unit

import io.github.liqiha0.template.storage.infrastructure.config.S3StorageConfig
import io.github.liqiha0.template.storage.infrastructure.config.S3StorageProperties
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import java.time.Duration

class S3StorageConfigTest {
    @Test
    fun `S3 客户端仅在必要时计算和验证校验和`() {
        val properties = S3StorageProperties(
            region = "us-east-1",
            endpoint = "http://localhost:9000",
        )
        val credentials = StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test"))

        S3StorageConfig().s3Client(properties, credentials).use { client ->
            assertThat(client.serviceClientConfiguration().requestChecksumCalculation())
                .isEqualTo(RequestChecksumCalculation.WHEN_REQUIRED)
            assertThat(client.serviceClientConfiguration().responseChecksumValidation())
                .isEqualTo(ResponseChecksumValidation.WHEN_REQUIRED)
        }
    }

    @Test
    fun `启用路径样式时预签名器生成路径样式请求`() {
        val properties = S3StorageProperties(
            region = "us-east-1",
            endpoint = "http://localhost:9000",
            pathStyleAccess = true,
        )
        val credentials = StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test"))

        S3StorageConfig().s3Presigner(properties, credentials).use { presigner ->
            val request = presigner.presignGetObject(
                GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(1))
                    .getObjectRequest(GetObjectRequest.builder().bucket("bucket").key("object.txt").build())
                    .build()
            )

            assertThat(request.url().path).isEqualTo("/bucket/object.txt")
        }
    }
}
