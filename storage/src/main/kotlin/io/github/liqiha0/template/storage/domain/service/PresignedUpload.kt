package io.github.liqiha0.template.storage.domain.service

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef

data class PresignedUpload(
    val url: String,
    val objectRef: StorageObjectRef,
)
