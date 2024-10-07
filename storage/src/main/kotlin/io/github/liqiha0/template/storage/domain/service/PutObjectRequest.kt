package io.github.liqiha0.template.storage.domain.service

import java.io.InputStream

data class PutObjectRequest(
    val bucket: String,
    val key: String,
    val inputStream: InputStream,
    val contentLength: Long,
    val contentType: String? = null,
    val metadata: Map<String, String> = emptyMap(),
)
