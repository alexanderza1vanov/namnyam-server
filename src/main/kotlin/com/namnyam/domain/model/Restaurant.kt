package com.namnyam.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Restaurant(
    val id: Long,
    val ownerId: Long,
    val name: String,
    val description: String?,
    val address: String,
    val phone: String,
    val cuisineType: String?,
    val imageUrl: String?,
    val isOpen: Boolean,
    val deliveryTimeMin: Int?,
    val deliveryFee: BigDecimal,
    val minOrderAmount: BigDecimal,
    val createdAt: Instant,
    val updatedAt: Instant?
)