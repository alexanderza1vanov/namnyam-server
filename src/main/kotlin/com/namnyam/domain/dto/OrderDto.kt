package com.namnyam.domain.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateOrderItemRequest(
    val productId: Long,
    val quantity: Int
)

@Serializable
data class CreateOrderRequest(
    val restaurantId: Long,
    val addressId: Long,
    val comment: String? = null,
    val items: List<CreateOrderItemRequest>
)

@Serializable
data class AssignCourierRequest(
    val courierId: Long
)

@Serializable
data class OrderItemResponse(
    val id: Long,
    val productId: Long?,
    val productName: String,
    val productPrice: Double,
    val quantity: Int,
    val totalPrice: Double
)

@Serializable
data class OrderResponse(
    val id: Long,
    val userId: Long,
    val restaurantId: Long,
    val restaurantName: String,
    val restaurantAddress: String,
    val courierId: Long?,
    val status: String,
    val deliveryAddress: String,
    val comment: String? = null,
    val deliveryFee: Double,
    val totalPrice: Double,
    val createdAt: String,
    val items: List<OrderItemResponse>
)