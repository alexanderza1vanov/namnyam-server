package com.namnyam.routes

import com.namnyam.domain.dto.AuthResponse
import com.namnyam.domain.dto.LoginRequest
import com.namnyam.domain.dto.RegisterRequest
import com.namnyam.domain.dto.UserResponse
import com.namnyam.domain.model.User
import com.namnyam.security.JwtConfig
import com.namnyam.service.AuthService
import com.namnyam.utils.JwtTokenProvider
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(
    jwtConfig: JwtConfig,
    authService: AuthService = AuthService()
) {
    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val user = authService.register(request)
            val token = JwtTokenProvider.generateToken(user, jwtConfig)

            call.respond(
                HttpStatusCode.Created,
                AuthResponse(
                    message = "Пользователь успешно зарегистрирован",
                    token = token,
                    user = user.toResponse()
                )
            )
        }

        post("/login") {
            val request = call.receive<LoginRequest>()
            val user = authService.login(request)
            val token = JwtTokenProvider.generateToken(user, jwtConfig)

            call.respond(
                HttpStatusCode.OK,
                AuthResponse(
                    message = "Вход выполнен успешно",
                    token = token,
                    user = user.toResponse()
                )
            )
        }

        authenticate("auth-jwt") {
            get("/me") {
                val principal = call.principal<JWTPrincipal>()
                    ?: throw SecurityException("Токен недействителен")

                val userId = principal.payload.getClaim("userId").asLong()
                    ?: throw SecurityException("Токен не содержит userId")

                val user = authService.findById(userId)
                    ?: throw SecurityException("Пользователь не найден")

                call.respond(HttpStatusCode.OK, user.toResponse())
            }
        }
    }
}

private fun User.toResponse(): UserResponse {
    return UserResponse(
        id = id,
        name = name,
        email = email,
        phone = phone,
        role = role.name
    )
}