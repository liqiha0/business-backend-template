package io.github.liqiha0.template.storage.domain.service

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import java.time.Duration

interface ObjectUrlService {
    fun publicUrl(ref: StorageObjectRef): String

    fun presignUpload(request: PresignUploadRequest): PresignedUpload

    fun presignDownload(
        ref: StorageObjectRef,
        ttl: Duration? = null,
        fileName: String? = null,
    ): String
}
