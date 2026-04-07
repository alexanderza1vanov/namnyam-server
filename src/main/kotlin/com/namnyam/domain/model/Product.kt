package com.namnyam.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Product(
    val id: Long,
    val restaurantId: Long,
    val categoryId: Long?,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val weightGrams: Int?,
    val ingredients: String?,
    val imageUrl: String?,
    val isAvailable: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant?
)