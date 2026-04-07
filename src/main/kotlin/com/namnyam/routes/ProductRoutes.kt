package com.namnyam.routes

import com.namnyam.domain.dto.CreateProductRequest
import com.namnyam.domain.dto.ProductResponse
import com.namnyam.domain.dto.UpdateProductRequest
import com.namnyam.domain.model.Product
import com.namnyam.service.ProductService
import com.namnyam.utils.requireUserId
import com.namnyam.utils.requireUserRole
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.productRoutes(
    productService: ProductService = ProductService()
) {
    get("/restaurants/{restaurantId}/products") {
        val restaurantId = call.parameters["restaurantId"]?.toLongOrNull()
            ?: throw IllegalArgumentException("Некорректный id ресторана")

        val products = productService.getByRestaurantId(restaurantId)
            .map { it.toResponse() }

        call.respond(HttpStatusCode.OK, products)
    }

    get("/products/{id}") {
        val id = call.parameters["id"]?.toLongOrNull()
            ?: throw IllegalArgumentException("Некорректный id блюда")

        val product = productService.getById(id)
        call.respond(HttpStatusCode.OK, product.toResponse())
    }

    authenticate("auth-jwt") {
        post("/products") {
            val role = call.requireUserRole()
            check(role == "OWNER") { "Только владелец ресторана может добавлять блюда" }

            val ownerId = call.requireUserId()
            val request = call.receive<CreateProductRequest>()
            val product = productService.create(ownerId, request)

            call.respond(HttpStatusCode.Created, product.toResponse())
        }

        put("/products/{id}") {
            val role = call.requireUserRole()
            check(role == "OWNER") { "Только владелец ресторана может редактировать блюда" }

            val ownerId = call.requireUserId()
            val productId = call.parameters["id"]?.toLongOrNull()
                ?: throw IllegalArgumentException("Некорректный id блюда")

            val request = call.receive<UpdateProductRequest>()
            val product = productService.update(ownerId, productId, request)

            call.respond(HttpStatusCode.OK, product.toResponse())
        }

        delete("/products/{id}") {
            val role = call.requireUserRole()
            check(role == "OWNER") { "Только владелец ресторана может удалять блюда" }

            val ownerId = call.requireUserId()
            val productId = call.parameters["id"]?.toLongOrNull()
                ?: throw IllegalArgumentException("Некорректный id блюда")

            productService.delete(ownerId, productId)

            call.respond(
                HttpStatusCode.OK,
                mapOf("message" to "Блюдо успешно удалено")
            )
        }
    }
}

private fun Product.toResponse(): ProductResponse {
    return ProductResponse(
        id = id,
        restaurantId = restaurantId,
        categoryId = categoryId,
        name = name,
        description = description,
        price = price.toDouble(),
        weightGrams = weightGrams,
        ingredients = ingredients,
        imageUrl = imageUrl,
        isAvailable = isAvailable
    )
}