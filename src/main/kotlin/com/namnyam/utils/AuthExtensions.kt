package com.namnyam.utils

import io.ktor.server.auth.jwt.*
import io.ktor.server.application.*
import io.ktor.server.auth.*

fun ApplicationCall.requireUserId(): Long {
    val principal = principal<JWTPrincipal>()
        ?: throw SecurityException("Требуется авторизация")

    return principal.payload.getClaim("userId").asLong()
        ?: throw SecurityException("Токен не содержит userId")
}

fun ApplicationCall.requireUserRole(): String {
    val principal = principal<JWTPrincipal>()
        ?: throw SecurityException("Требуется авторизация")

    return principal.payload.getClaim("role").asString()
        ?: throw SecurityException("Токен не содержит role")
}