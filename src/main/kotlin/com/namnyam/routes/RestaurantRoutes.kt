package com.namnyam.routes

import com.namnyam.domain.dto.RestaurantResponse
import com.namnyam.domain.dto.UpdateRestaurantRequest
import com.namnyam.domain.model.Restaurant
import com.namnyam.service.RestaurantService
import com.namnyam.utils.requireUserId
import com.namnyam.utils.requireUserRole
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.restaurantRoutes(
    restaurantService: RestaurantService = RestaurantService()
) {
    route("/restaurants") {
        get {
            val restaurants = restaurantService.getAll().map { it.toResponse() }
            call.respond(HttpStatusCode.OK, restaurants)
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: throw IllegalArgumentException("Некорректный id ресторана")
            val restaurant = restaurantService.getById(id)
            call.respond(HttpStatusCode.OK, restaurant.toResponse())
        }
    }

    authenticate("auth-jwt") {
        route("/restaurants") {
            post {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может создать ресторан" }

                val ownerId = call.requireUserId()
                val request = call.receive<com.namnyam.domain.dto.CreateRestaurantRequest>()
                val restaurant = restaurantService.create(ownerId, request)
                call.respond(HttpStatusCode.Created, restaurant.toResponse())
            }

            get("/my") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может просматривать свой ресторан" }

                val ownerId = call.requireUserId()
                val restaurant = restaurantService.getMyRestaurant(ownerId)
                call.respond(HttpStatusCode.OK, restaurant.toResponse())
            }

            put("/my") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может редактировать свой ресторан" }

                val ownerId = call.requireUserId()
                val request = call.receive<UpdateRestaurantRequest>()
                val restaurant = restaurantService.updateMyRestaurant(ownerId, request)
                call.respond(HttpStatusCode.OK, restaurant.toResponse())
            }

            put("/my/open") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может открыть свой ресторан" }

                val ownerId = call.requireUserId()
                val restaurant = restaurantService.openMyRestaurant(ownerId)
                call.respond(HttpStatusCode.OK, restaurant.toResponse())
            }

            put("/my/close") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может закрыть свой ресторан" }

                val ownerId = call.requireUserId()
                val restaurant = restaurantService.closeMyRestaurant(ownerId)
                call.respond(HttpStatusCode.OK, restaurant.toResponse())
            }
        }
    }
}

private fun Restaurant.toResponse(): RestaurantResponse {
    return RestaurantResponse(
        id = id,
        ownerId = ownerId,
        name = name,
        description = description,
        address = address,
        phone = phone,
        cuisineType = cuisineType,
        imageUrl = imageUrl,
        isOpen = isOpen,
        deliveryTimeMin = deliveryTimeMin,
        deliveryFee = deliveryFee.toDouble(),
        minOrderAmount = minOrderAmount.toDouble()
    )
}