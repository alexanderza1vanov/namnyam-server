package com.namnyam.security

import io.ktor.server.application.ApplicationEnvironment

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String
) {
    companion object {
        fun from(environment: ApplicationEnvironment): JwtConfig {
            val config = environment.config.config("jwt")

            return JwtConfig(
                secret = config.property("secret").getString(),
                issuer = config.property("issuer").getString(),
                audience = config.property("audience").getString(),
                realm = config.property("realm").getString()
            )
        }
    }
}