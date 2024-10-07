package io.github.liqiha0.template.storage.domain.service

import java.time.Duration

data class PresignUploadRequest(
    val bucket: String,
    val key: String,
    val contentType: String? = null,
    val ttl: Duration? = null,
)
