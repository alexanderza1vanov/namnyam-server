package com.namnyam.domain.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateAddressRequest(
    val title: String,
    val addressLine: String,
    val entrance: String? = null,
    val floor: String? = null,
    val apartment: String? = null,
    val comment: String? = null,
    val isDefault: Boolean = false
)

@Serializable
data class UpdateAddressRequest(
    val title: String,
    val addressLine: String,
    val entrance: String? = null,
    val floor: String? = null,
    val apartment: String? = null,
    val comment: String? = null,
    val isDefault: Boolean = false
)

@Serializable
data class AddressResponse(
    val id: Long,
    val userId: Long,
    val title: String,
    val addressLine: String,
    val entrance: String? = null,
    val floor: String? = null,
    val apartment: String? = null,
    val comment: String? = null,
    val isDefault: Boolean
)