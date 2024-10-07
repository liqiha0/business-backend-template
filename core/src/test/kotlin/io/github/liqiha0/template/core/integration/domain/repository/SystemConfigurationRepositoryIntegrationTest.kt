package io.github.liqiha0.template.core.integration.domain.repository

import io.github.liqiha0.template.core.domain.model.config.SystemConfiguration
import io.github.liqiha0.template.core.domain.model.config.SystemConfigurationId
import io.github.liqiha0.template.core.domain.repository.SystemConfigurationRepository
import io.github.liqiha0.template.core.support.CoreRepositoryIntegrationTest
import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.json.JsonMapper

@CoreRepositoryIntegrationTest
class SystemConfigurationRepositoryIntegrationTest {
    @Autowired private lateinit var repository: SystemConfigurationRepository
    @Autowired private lateinit var entityManager: EntityManager

    @Test
    fun `Jackson 3 JsonNode 可经 PostgreSQL JSONB 往返`() {
        val id = SystemConfigurationId("test", "jackson3-round-trip")
        val expected = JsonMapper.builder().build().readTree(
            """{"enabled":true,"nested":{"count":2},"items":["a","b"]}"""
        )
        repository.saveAndFlush(SystemConfiguration(id, expected))
        entityManager.clear()
        assertThat(repository.findById(id).orElseThrow().value).isEqualTo(expected)
    }
}
