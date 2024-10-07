package io.github.liqiha0.template.core.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource
import org.springframework.transaction.interceptor.DelegatingTransactionAttribute
import org.springframework.transaction.interceptor.TransactionAttribute
import org.springframework.transaction.interceptor.TransactionAttributeSource
import java.lang.reflect.Method

import org.springframework.context.annotation.Primary

/**
 * 全局事务配置
 * 修改 Spring 事务的默认回滚行为：让所有的 Exception (包括 Checked Exception) 都触发回滚。
 * 原生 Spring 默认只回滚 RuntimeException 和 Error。
 */
@Configuration
class GlobalTransactionConfig {

    @Bean
    @Primary
    fun customTransactionAttributeSource(): TransactionAttributeSource {
        return object : AnnotationTransactionAttributeSource() {
            override fun findTransactionAttribute(method: Method): TransactionAttribute? {
                val attribute = super.findTransactionAttribute(method) ?: return null
                return wrapAttribute(attribute)
            }

            override fun findTransactionAttribute(clazz: Class<*>): TransactionAttribute? {
                val attribute = super.findTransactionAttribute(clazz) ?: return null
                return wrapAttribute(attribute)
            }

            private fun wrapAttribute(attribute: TransactionAttribute): TransactionAttribute {
                return object : DelegatingTransactionAttribute(attribute) {
                    override fun rollbackOn(ex: Throwable): Boolean {
                        if (ex is Exception) {
                            return true
                        }
                        return super.rollbackOn(ex)
                    }
                }
            }
        }
    }
}
