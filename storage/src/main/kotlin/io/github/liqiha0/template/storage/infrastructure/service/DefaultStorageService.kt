package io.github.liqiha0.template.storage.infrastructure.service

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import io.github.liqiha0.template.storage.domain.model.StorageRoute
import io.github.liqiha0.template.storage.domain.model.StorageRoutePolicy
import io.github.liqiha0.template.storage.domain.service.ObjectStorage
import io.github.liqiha0.template.storage.domain.service.ObjectUrlService
import io.github.liqiha0.template.storage.domain.service.PresignUploadRequest
import io.github.liqiha0.template.storage.domain.service.PutObjectRequest
import io.github.liqiha0.template.storage.domain.service.StorageRouteResolver
import io.github.liqiha0.template.storage.domain.service.StorageService
import java.io.InputStream
import java.time.Duration
import java.util.UUID

class DefaultStorageService(
    private val routeResolver: StorageRouteResolver,
    private val objectStorage: ObjectStorage,
    private val objectUrlService: ObjectUrlService,
) : StorageService {
    override fun getPublicUrl(ref: StorageObjectRef): String = objectUrlService.publicUrl(ref)

    override fun generateDownloadUrl(ref: StorageObjectRef, fileName: String?, ttl: Duration?): String {
        return objectUrlService.presignDownload(ref, ttl, fileName)
    }

    override fun read(ref: StorageObjectRef): InputStream = objectStorage.read(ref)

    override fun save(
        route: StorageRoute,
        inputStream: InputStream,
        contentLength: Long,
        originalName: String?,
        contentType: String?,
        keySuffix: String?,
    ): StorageObjectRef {
        val policy = routeResolver.resolve(route)
        val key = generateObjectKey(policy, originalName, keySuffix)
        return objectStorage.put(
            PutObjectRequest(
                bucket = policy.bucket,
                key = key,
                inputStream = inputStream,
                contentLength = contentLength,
                contentType = contentType,
            )
        )
    }

    override fun generateUpload(
        route: StorageRoute,
        fileName: String,
        contentType: String?,
        keySuffix: String?,
    ) = routeResolver.resolve(route).let { policy ->
        objectUrlService.presignUpload(
            PresignUploadRequest(
                bucket = policy.bucket,
                key = generateObjectKey(policy, fileName, keySuffix),
                contentType = contentType,
                ttl = policy.uploadTtl,
            )
        )
    }

    private fun generateObjectKey(
        policy: StorageRoutePolicy,
        originalName: String?,
        keySuffix: String?,
    ): String {
        val uuid = UUID.randomUUID().toString().replace("-", "")
        val extension = originalName?.substringAfterLast('.', "")?.takeIf { it.isNotBlank() }
        val fileName = buildString {
            append(uuid)
            keySuffix?.takeIf { it.isNotBlank() }?.let { append("-").append(it.trim('/')) }
            extension?.let { append('.').append(it) }
        }
        val prefix = policy.keyPrefix?.replace('\\', '/')?.trim('/')
        return if (prefix.isNullOrBlank()) fileName else "$prefix/$fileName"
    }
}
