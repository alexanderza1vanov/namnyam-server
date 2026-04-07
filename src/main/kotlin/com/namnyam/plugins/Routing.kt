package com.namnyam.plugins

import com.namnyam.routes.addressRoutes
import com.namnyam.routes.authRoutes
import com.namnyam.routes.categoryRoutes
import com.namnyam.routes.orderRoutes
import com.namnyam.routes.productRoutes
import com.namnyam.routes.restaurantRoutes
import com.namnyam.security.JwtConfig
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    val jwtConfig = JwtConfig.from(environment)

    routing {
        get("/") {
            call.respondText("NamNyam server is running")
        }

        get("/health") {
            call.respond(mapOf("status" to "ok"))
        }

        authRoutes(jwtConfig = jwtConfig)
        restaurantRoutes()
        categoryRoutes()
        productRoutes()
        addressRoutes()
        orderRoutes()
    }
}