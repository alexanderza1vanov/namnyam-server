package com.namnyam.domain.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class UserResponse(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String,
    val role: String
)

@Serializable
data class AuthResponse(
    val message: String,
    val token: String,
    val user: UserResponse
)

@Serializable
data class ErrorResponse(
    val error: String
)