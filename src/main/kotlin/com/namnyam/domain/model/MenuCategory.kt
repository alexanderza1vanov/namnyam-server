package com.namnyam.domain.model

import java.time.Instant

data class MenuCategory(
    val id: Long,
    val restaurantId: Long,
    val name: String,
    val sortOrder: Int,
    val createdAt: Instant
)