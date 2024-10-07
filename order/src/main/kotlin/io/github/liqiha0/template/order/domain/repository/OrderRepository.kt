package io.github.liqiha0.template.order.domain.repository

import io.github.liqiha0.template.order.domain.model.order.Order
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor

interface OrderRepository : JpaRepository<Order<*>, String>, JpaSpecificationExecutor<Order<*>>