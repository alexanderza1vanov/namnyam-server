package com.namnyam.domain.model

import com.namnyam.domain.enums.UserRole
import java.time.Instant

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val role: UserRole,
    val isActive: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant?
)