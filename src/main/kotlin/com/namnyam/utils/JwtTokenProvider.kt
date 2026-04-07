package com.namnyam.utils

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.namnyam.domain.model.User
import com.namnyam.security.JwtConfig
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Date

object JwtTokenProvider {

    fun generateToken(user: User, jwtConfig: JwtConfig): String {
        val now = Instant.now()
        val expiresAt = Date.from(now.plus(30, ChronoUnit.DAYS))

        return JWT.create()
            .withIssuer(jwtConfig.issuer)
            .withAudience(jwtConfig.audience)
            .withClaim("userId", user.id)
            .withClaim("email", user.email)
            .withClaim("role", user.role.name)
            .withExpiresAt(expiresAt)
            .sign(Algorithm.HMAC256(jwtConfig.secret))
    }
}