package io.github.liqiha0.template.storage.domain.service

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import java.io.InputStream

interface ObjectStorage {
    fun put(request: PutObjectRequest): StorageObjectRef

    fun read(ref: StorageObjectRef): InputStream

    fun delete(ref: StorageObjectRef)
}
