package io.github.liqiha0.template.order.unit

import io.github.liqiha0.template.core.domain.shared.moneyOf
import io.github.liqiha0.template.order.domain.model.order.Order
import io.github.liqiha0.template.order.domain.model.order.OrderCancelledEvent
import io.github.liqiha0.template.order.domain.model.order.OrderCompletedEvent
import io.github.liqiha0.template.order.domain.model.order.OrderCreatedEvent
import io.github.liqiha0.template.order.domain.model.order.PaymentChannel
import io.github.liqiha0.template.order.domain.model.order.PaymentStatus
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Test
import java.util.UUID

class OrderTest {
    @Test
    fun `创建订单时为待支付并注册创建事件`() {
        val order = TestOrder()

        assertThat(order.paymentStatus).isEqualTo(PaymentStatus.PENDING)
        assertThat(order.paymentChannel).isNull()
        val event = order.recordedEvents().single()
        assertThat(event).isInstanceOf(OrderCreatedEvent::class.java)
        assertThat((event as OrderCreatedEvent).orderId).isEqualTo(order.id)
    }

    @Test
    fun `完成订单时记录支付渠道并只注册完成事件`() {
        val order = TestOrder().apply { clearRecordedEvents() }

        order.complete(PaymentChannel.ALIPAY)

        assertThat(order.paymentStatus).isEqualTo(PaymentStatus.COMPLETED)
        assertThat(order.paymentChannel).isEqualTo(PaymentChannel.ALIPAY)
        val event = order.recordedEvents().single()
        assertThat(event).isInstanceOf(OrderCompletedEvent::class.java)
        assertThat((event as OrderCompletedEvent).orderId).isEqualTo(order.id)
    }

    @Test
    fun `取消订单时只注册取消事件`() {
        val order = TestOrder().apply { clearRecordedEvents() }

        order.cancel()

        assertThat(order.paymentStatus).isEqualTo(PaymentStatus.CANCELLED)
        assertThat(order.paymentChannel).isNull()
        val event = order.recordedEvents().single()
        assertThat(event).isInstanceOf(OrderCancelledEvent::class.java)
        assertThat((event as OrderCancelledEvent).orderId).isEqualTo(order.id)
    }

    @Test
    fun `非法状态转换失败且不改变状态渠道或事件`() {
        TestOrder().apply { complete(PaymentChannel.ALIPAY) }
            .assertRejected { complete(PaymentChannel.WECHAT_PAY) }
        TestOrder().apply { cancel() }
            .assertRejected { cancel() }
        TestOrder().apply { complete(PaymentChannel.BALANCE) }
            .assertRejected { cancel() }
        TestOrder().apply { cancel() }
            .assertRejected { complete(PaymentChannel.WECHAT_PAY) }
    }

    private fun TestOrder.assertRejected(action: TestOrder.() -> Unit) {
        val status = paymentStatus
        val channel = paymentChannel
        val events = recordedEvents().toList()

        assertThatIllegalArgumentException().isThrownBy { action() }
        assertThat(paymentStatus).isEqualTo(status)
        assertThat(paymentChannel).isEqualTo(channel)
        assertThat(recordedEvents()).containsExactlyElementsOf(events)
    }

    private class TestOrder : Order<TestOrder>(UUID.randomUUID(), moneyOf(100)) {
        fun recordedEvents(): Collection<Any> = domainEvents()

        fun clearRecordedEvents() = clearDomainEvents()
    }
}
