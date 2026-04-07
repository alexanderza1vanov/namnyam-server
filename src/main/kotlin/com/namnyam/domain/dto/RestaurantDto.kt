package com.namnyam.domain.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateRestaurantRequest(
    val name: String,
    val description: String? = null,
    val address: String,
    val phone: String,
    val cuisineType: String? = null,
    val imageUrl: String? = null,
    val deliveryTimeMin: Int? = null,
    val deliveryFee: Double = 0.0,
    val minOrderAmount: Double = 0.0
)

@Serializable
data class UpdateRestaurantRequest(
    val name: String,
    val description: String? = null,
    val address: String,
    val phone: String,
    val cuisineType: String? = null,
    val imageUrl: String? = null,
    val isOpen: Boolean,
    val deliveryTimeMin: Int? = null,
    val deliveryFee: Double = 0.0,
    val minOrderAmount: Double = 0.0
)

@Serializable
data class RestaurantResponse(
    val id: Long,
    val ownerId: Long,
    val name: String,
    val description: String? = null,
    val address: String,
    val phone: String,
    val cuisineType: String? = null,
    val imageUrl: String? = null,
    val isOpen: Boolean,
    val deliveryTimeMin: Int? = null,
    val deliveryFee: Double,
    val minOrderAmount: Double
)