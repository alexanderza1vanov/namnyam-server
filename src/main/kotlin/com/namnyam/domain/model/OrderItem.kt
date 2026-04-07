package com.namnyam.domain.model

import java.math.BigDecimal

data class OrderItem(
    val id: Long,
    val orderId: Long,
    val productId: Long?,
    val productName: String,
    val productPrice: BigDecimal,
    val quantity: Int,
    val totalPrice: BigDecimal
)