package io.github.liqiha0.template.storage.unit

import io.github.liqiha0.template.storage.domain.model.StorageObjectRef
import io.github.liqiha0.template.storage.domain.model.StorageRoute
import io.github.liqiha0.template.storage.domain.model.StorageRoutePolicy
import io.github.liqiha0.template.storage.domain.service.ObjectStorage
import io.github.liqiha0.template.storage.domain.service.ObjectUrlService
import io.github.liqiha0.template.storage.domain.service.PresignUploadRequest
import io.github.liqiha0.template.storage.domain.service.PresignedUpload
import io.github.liqiha0.template.storage.domain.service.StorageRouteResolver
import io.github.liqiha0.template.storage.infrastructure.service.DefaultStorageService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import java.time.Duration

class DefaultStorageServiceTest {
    @Test
    fun `generateUpload 只解析一次 route 并使用同一 policy`() {
        val route = StorageRoute("avatar")
        val policy = StorageRoutePolicy(
            route = route,
            bucket = "avatar-bucket",
            keyPrefix = "users/avatar",
            uploadTtl = Duration.ofMinutes(7),
        )
        val routeResolver = mock(StorageRouteResolver::class.java)
        val objectStorage = mock(ObjectStorage::class.java)
        val objectUrlService = mock(ObjectUrlService::class.java)
        `when`(routeResolver.resolve(route)).thenReturn(policy)
        `when`(
            objectUrlService.presignUpload(
                org.mockito.ArgumentMatchers.any(PresignUploadRequest::class.java)
                    ?: PresignUploadRequest("", "")
            )
        )
            .thenReturn(PresignedUpload("https://example.com/upload", StorageObjectRef("ignored", "ignored")))

        DefaultStorageService(routeResolver, objectStorage, objectUrlService)
            .generateUpload(route, "photo.png", "image/png", "primary")

        val requestCaptor = ArgumentCaptor.forClass(PresignUploadRequest::class.java)
        verify(routeResolver, times(1)).resolve(route)
        verify(objectUrlService).presignUpload(requestCaptor.capture() ?: PresignUploadRequest("", ""))
        assertThat(requestCaptor.value.bucket).isEqualTo(policy.bucket)
        assertThat(requestCaptor.value.key).startsWith("${policy.keyPrefix}/")
        assertThat(requestCaptor.value.key).endsWith("-primary.png")
        assertThat(requestCaptor.value.ttl).isEqualTo(policy.uploadTtl)
    }
}
