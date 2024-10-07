package io.github.liqiha0.template.order.application

import io.github.liqiha0.template.order.domain.model.order.Order
import io.github.liqiha0.template.order.domain.model.order.PaymentChannel
import io.github.liqiha0.template.order.domain.repository.OrderRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OrderApplicationService(
    private val orderRepository: OrderRepository
) {
    @Transactional
    fun <T : Order<*>> place(order: T): T {
        orderRepository.save(order)
        return order
    }

    @Transactional
    fun paymentComplete(id: String, paymentChannel: PaymentChannel) {
        val order = this.orderRepository.findById(id).orElseThrow()
        order.complete(paymentChannel)
        this.orderRepository.save(order)
    }
}

