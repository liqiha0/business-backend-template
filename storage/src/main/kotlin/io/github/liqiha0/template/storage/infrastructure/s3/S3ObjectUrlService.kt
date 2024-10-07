package io.github.liqiha0.template.storage.infrastructure.s3

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import io.github.liqiha0.template.storage.domain.service.ObjectUrlService
import io.github.liqiha0.template.storage.domain.service.PresignUploadRequest
import io.github.liqiha0.template.storage.domain.service.PresignedUpload
import io.github.liqiha0.template.storage.infrastructure.config.S3StorageProperties
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.net.URI
import java.time.Duration

class S3ObjectUrlService(
    private val properties: S3StorageProperties,
    private val s3Client: S3Client,
    private val s3Presigner: S3Presigner,
) : ObjectUrlService {
    override fun publicUrl(ref: StorageObjectRef): String {
        val publicDomain = properties.routes.values.firstOrNull { it.bucket == ref.bucket }?.publicBaseUrl
        publicDomain?.takeIf { it.isNotBlank() }?.let {
            return buildPublicUrl(it, ref.key)
        }

        return runCatching {
            s3Client.utilities().getUrl { builder ->
                builder.bucket(ref.bucket).key(ref.key)
            }.toExternalForm()
        }.getOrElse {
            inferPublicUrl(ref)
        }
    }

    override fun presignUpload(request: PresignUploadRequest): PresignedUpload {
        val putObjectRequestBuilder = PutObjectRequest.builder()
            .bucket(request.bucket)
            .key(request.key)

        request.contentType?.takeIf { it.isNotBlank() }?.let { putObjectRequestBuilder.contentType(it) }

        val presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(request.ttl ?: Duration.ofMinutes(10))
            .putObjectRequest(putObjectRequestBuilder.build())
            .build()

        val presignedRequest = s3Presigner.presignPutObject(presignRequest)
        return PresignedUpload(
            url = presignedRequest.url().toExternalForm(),
            objectRef = StorageObjectRef(bucket = request.bucket, key = request.key)
        )
    }

    override fun presignDownload(ref: StorageObjectRef, ttl: Duration?, fileName: String?): String {
        val getObjectRequestBuilder = GetObjectRequest.builder()
            .bucket(ref.bucket)
            .key(ref.key)

        fileName?.takeIf { it.isNotBlank() }?.let {
            getObjectRequestBuilder.responseContentDisposition("attachment; filename=\"$it\"")
        }

        val presignRequest = GetObjectPresignRequest.builder()
            .signatureDuration(ttl ?: Duration.ofMinutes(10))
            .getObjectRequest(getObjectRequestBuilder.build())
            .build()

        return s3Presigner.presignGetObject(presignRequest).url().toExternalForm()
    }

    private fun buildPublicUrl(publicDomain: String, key: String): String {
        val base = publicDomain.trimEnd('/')
        return "$base/${encodeKey(key)}"
    }

    private fun inferPublicUrl(ref: StorageObjectRef): String {
        val endpoint = properties.endpoint.trim()
        val endpointUri = runCatching { URI.create(endpoint) }.getOrNull()

        if (properties.pathStyleAccess || endpointUri == null || endpointUri.authority.isNullOrBlank()) {
            val base = endpoint.trimEnd('/')
            return "$base/${ref.bucket}/${encodeKey(ref.key)}"
        }

        val authority = endpointUri.authority ?: endpointUri.host
        val scheme = endpointUri.scheme ?: "https"
        return "$scheme://${ref.bucket}.${authority.trim('/')}/${encodeKey(ref.key)}"
    }

    private fun encodeKey(key: String): String =
        URI(null, null, "/$key", null).toASCIIString().removePrefix("/")
}
