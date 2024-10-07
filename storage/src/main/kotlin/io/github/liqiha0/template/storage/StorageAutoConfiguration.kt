package io.github.liqiha0.template.storage

import io.github.liqiha0.template.storage.infrastructure.config.S3StorageConfig
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Import

@AutoConfiguration
@Import(S3StorageConfig::class)
class StorageAutoConfiguration
