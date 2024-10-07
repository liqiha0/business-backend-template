package io.github.liqiha0.template.storage.unit

import io.github.liqiha0.template.storage.domain.service.PutObjectRequest
import io.github.liqiha0.template.storage.infrastructure.s3.S3ObjectStorage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.PutObjectRequest as AwsPutObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectResponse
import java.io.InputStream

class S3ObjectStorageTest {
    @Test
    fun `已知长度上传在交给 S3 SDK 前不预读输入流`() {
        val client = Mockito.mock(S3Client::class.java)
        Mockito.`when`(client.putObject(Mockito.any(AwsPutObjectRequest::class.java), Mockito.any(RequestBody::class.java)))
            .thenReturn(PutObjectResponse.builder().build())
        val input = FailOnReadInputStream()
        val ref = S3ObjectStorage(client).put(PutObjectRequest("bucket", "object.bin", input, 4))
        assertThat(ref.bucket).isEqualTo("bucket")
        assertThat(ref.key).isEqualTo("object.bin")
        assertThat(input.closed).isTrue()
    }
}

private class FailOnReadInputStream : InputStream() {
    var closed = false
        private set
    override fun read(): Int = error("S3ObjectStorage must not pre-read the stream")
    override fun close() { closed = true }
}
