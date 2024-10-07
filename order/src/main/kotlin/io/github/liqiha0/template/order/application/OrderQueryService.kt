package io.github.liqiha0.template.order.application

import io.github.liqiha0.template.order.domain.model.order.Order
import io.github.liqiha0.template.order.domain.repository.OrderRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrderQueryService(
    private val orderRepository: OrderRepository
) {
    @Transactional(readOnly = true)
    fun findById(id: String): Order<*>? = orderRepository.findById(id).orElse(null)

    @Transactional(readOnly = true)
    fun findByIds(ids: Collection<String>): Map<String, Order<*>> {
        if (ids.isEmpty()) return emptyMap()
        return orderRepository.findAllById(ids).associateBy { it.id }
    }
}
