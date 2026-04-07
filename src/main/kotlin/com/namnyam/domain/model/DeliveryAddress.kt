package com.namnyam.domain.model

import java.time.Instant

data class DeliveryAddress(
    val id: Long,
    val userId: Long,
    val title: String,
    val addressLine: String,
    val entrance: String?,
    val floor: String?,
    val apartment: String?,
    val comment: String?,
    val isDefault: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant?
)