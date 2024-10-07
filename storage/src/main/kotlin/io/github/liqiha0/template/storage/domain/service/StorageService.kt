package io.github.liqiha0.template.storage.domain.service

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import io.github.liqiha0.template.storage.domain.model.StorageRoute
import java.io.InputStream
import java.time.Duration

interface StorageService {
    fun getPublicUrl(ref: StorageObjectRef): String

    fun generateDownloadUrl(
        ref: StorageObjectRef,
        fileName: String? = null,
        ttl: Duration? = null,
    ): String

    fun read(ref: StorageObjectRef): InputStream

    fun save(
        route: StorageRoute,
        inputStream: InputStream,
        contentLength: Long,
        originalName: String? = null,
        contentType: String? = null,
        keySuffix: String? = null,
    ): StorageObjectRef

    fun generateUpload(
        route: StorageRoute,
        fileName: String,
        contentType: String? = null,
        keySuffix: String? = null,
    ): PresignedUpload
}
