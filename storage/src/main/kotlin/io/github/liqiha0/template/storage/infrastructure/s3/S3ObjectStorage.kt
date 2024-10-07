package io.github.liqiha0.template.storage.infrastructure.s3

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import io.github.liqiha0.template.storage.domain.service.ObjectStorage
import io.github.liqiha0.template.storage.domain.service.PutObjectRequest
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest as AwsPutObjectRequest
import java.io.InputStream

class S3ObjectStorage(
    private val s3Client: S3Client,
) : ObjectStorage {
    override fun put(request: PutObjectRequest): StorageObjectRef {
        val putRequest = AwsPutObjectRequest.builder()
            .bucket(request.bucket)
            .key(request.key)
            .metadata(request.metadata)
            .apply { request.contentType?.let { contentType(it) } }
            .build()

        request.inputStream.use {
            s3Client.putObject(putRequest, RequestBody.fromInputStream(it, request.contentLength))
        }

        return StorageObjectRef(bucket = request.bucket, key = request.key)
    }

    override fun read(ref: StorageObjectRef): InputStream {
        val request = GetObjectRequest.builder()
            .bucket(ref.bucket)
            .key(ref.key)
            .build()
        return s3Client.getObject(request)
    }

    override fun delete(ref: StorageObjectRef) {
        s3Client.deleteObject { builder ->
            builder.bucket(ref.bucket).key(ref.key)
        }
    }
}
