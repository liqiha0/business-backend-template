package io.github.liqiha0.template.core.unit

import io.github.liqiha0.template.core.infrastructure.config.GlobalTransactionConfig
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.transaction.annotation.Transactional

class GlobalTransactionConfigTest {
    @Test
    fun `Transactional 应对所有 Throwable 类型保持预期回滚`() {
        val method = TransactionalService::class.java.getDeclaredMethod("execute")
        val attribute = GlobalTransactionConfig().customTransactionAttributeSource()
            .getTransactionAttribute(method, TransactionalService::class.java)!!

        assertThat(attribute.rollbackOn(Exception())).isTrue()
        assertThat(attribute.rollbackOn(RuntimeException())).isTrue()
        assertThat(attribute.rollbackOn(Error())).isTrue()
    }

    private class TransactionalService {
        @Transactional
        fun execute() = Unit
    }
}
