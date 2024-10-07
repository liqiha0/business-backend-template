package io.github.liqiha0.template.vben5.interfaces.controller

import io.github.liqiha0.template.core.domain.shared.AuditableAggregateRoot
import io.github.liqiha0.template.vben5.interfaces.response.Vben5ResponseWrapper
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.anyIterable
import org.mockito.Mockito.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.same
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.data.repository.CrudRepository
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.ZonedDateTime
import java.util.Optional

class Vben5CrudControllerWebMvcTest {
    private lateinit var repository: CrudRepository<TestEntity, Long>
    private lateinit var mockMvc: MockMvc
    private lateinit var updaterCall: Pair<TestEntity, TestEntity>

    @BeforeEach
    fun setUp() {
        @Suppress("UNCHECKED_CAST")
        repository = mock(CrudRepository::class.java) as CrudRepository<TestEntity, Long>
        val controller = TestCrudController(repository) { from, to ->
            updaterCall = from to to
            to.name = from.name
        }
        mockMvc = mockMvc(controller)
    }

    @Test
    fun `基类提供完整 CRUD WebMvc 契约并统一包装响应`() {
        val existing = entity(1, "before")
        val second = entity(2, "second")
        val created = entity(3, "created")
        `when`(repository.findById(1)).thenReturn(Optional.of(existing))
        `when`(repository.findAllById(anyIterable())).thenReturn(listOf(existing, second))
        `when`(repository.save(any(TestEntity::class.java))).thenReturn(created, existing)

        mockMvc.perform(get("/test-entities/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("ok"))
            .andExpect(jsonPath("$.data.id").value(1))
            .andExpect(jsonPath("$.data.name").value("before"))

        mockMvc.perform(
            post("/test-entities/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[1,2]")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data[0].id").value(1))
            .andExpect(jsonPath("$.data[1].id").value(2))

        mockMvc.perform(
            post("/test-entities")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"request-created"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.id").value(3))
            .andExpect(jsonPath("$.data.name").value("created"))

        val savedOnCreate = ArgumentCaptor.forClass(TestEntity::class.java)
        verify(repository).save(savedOnCreate.capture())
        assertThat(savedOnCreate.value.name).isEqualTo("request-created")

        mockMvc.perform(
            put("/test-entities/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":99,"name":"after"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.id").value(1))
            .andExpect(jsonPath("$.data.name").value("after"))

        assertThat(updaterCall.first.id).isEqualTo(99)
        assertThat(updaterCall.second).isSameAs(existing)
        verify(repository).save(same(existing))

        mockMvc.perform(delete("/test-entities/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("ok"))
            .andExpect(jsonPath("$.data").doesNotExist())

        verify(repository).deleteById(1)
    }

    @Test
    fun `资源不存在时返回 Vben5 业务错误响应`() {
        `when`(repository.findById(404)).thenReturn(Optional.empty())

        mockMvc.perform(get("/test-entities/404"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value(-1))
            .andExpect(jsonPath("$.message").value("资源不存在"))
            .andExpect(jsonPath("$.data").doesNotExist())
    }

    @Test
    fun `未提供 updater 时抛出框架配置错误`() {
        val existing = entity(1, "before")
        `when`(repository.findById(1)).thenReturn(Optional.of(existing))
        val mvc = mockMvc(TestCrudController(repository))

        assertThatThrownBy {
            mvc.perform(
                put("/test-entities/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"after"}""")
            )
        }
            .hasRootCauseInstanceOf(IllegalStateException::class.java)
            .rootCause()
            .hasMessage("Vben5 CRUD update requires an updater")
    }

    private fun mockMvc(controller: TestCrudController): MockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(Vben5ResponseWrapper())
            .build()

    private fun entity(id: Long, name: String) = TestEntity(id, name).also {
        it.initializeAuditFields()
    }
}

@RestController
@RequestMapping("/test-entities")
private class TestCrudController(
    repository: CrudRepository<TestEntity, Long>,
    updater: ((TestEntity, TestEntity) -> Unit)? = null,
) : Vben5CrudController<TestEntity, Long>(repository, updater)

private class TestEntity(
    var id: Long? = null,
    var name: String = "",
) : AuditableAggregateRoot<TestEntity>() {
    fun initializeAuditFields() {
        val now = ZonedDateTime.parse("2026-01-01T00:00:00Z")
        createdDate = now
        lastModifiedDate = now
    }
}
