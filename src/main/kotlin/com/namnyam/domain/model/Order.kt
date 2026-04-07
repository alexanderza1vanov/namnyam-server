package com.namnyam.domain.model

import com.namnyam.domain.enums.OrderStatus
import java.math.BigDecimal
import java.time.Instant

data class Order(
    val id: Long,
    val userId: Long,
    val restaurantId: Long,
    val courierId: Long?,
    val status: OrderStatus,
    val deliveryAddress: String,
    val comment: String?,
    val deliveryFee: BigDecimal,
    val totalPrice: BigDecimal,
    val createdAt: Instant,
    val updatedAt: Instant?,
    val items: List<OrderItem>
)