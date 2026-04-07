package com.namnyam.domain.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateCategoryRequest(
    val restaurantId: Long,
    val name: String,
    val sortOrder: Int = 0
)

@Serializable
data class UpdateCategoryRequest(
    val name: String,
    val sortOrder: Int = 0
)

@Serializable
data class CategoryResponse(
    val id: Long,
    val restaurantId: Long,
    val name: String,
    val sortOrder: Int
)