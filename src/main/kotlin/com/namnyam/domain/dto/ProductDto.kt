package com.namnyam.domain.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateProductRequest(
    val restaurantId: Long,
    val categoryId: Long? = null,
    val name: String,
    val description: String? = null,
    val price: Double,
    val weightGrams: Int? = null,
    val ingredients: String? = null,
    val imageUrl: String? = null,
    val isAvailable: Boolean = true
)

@Serializable
data class UpdateProductRequest(
    val categoryId: Long? = null,
    val name: String,
    val description: String? = null,
    val price: Double,
    val weightGrams: Int? = null,
    val ingredients: String? = null,
    val imageUrl: String? = null,
    val isAvailable: Boolean
)

@Serializable
data class ProductResponse(
    val id: Long,
    val restaurantId: Long,
    val categoryId: Long?,
    val name: String,
    val description: String? = null,
    val price: Double,
    val weightGrams: Int? = null,
    val ingredients: String? = null,
    val imageUrl: String? = null,
    val isAvailable: Boolean
)
