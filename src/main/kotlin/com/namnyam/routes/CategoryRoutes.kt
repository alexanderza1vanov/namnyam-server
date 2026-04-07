package com.namnyam.routes

import com.namnyam.domain.dto.CategoryResponse
import com.namnyam.domain.dto.CreateCategoryRequest
import com.namnyam.domain.dto.UpdateCategoryRequest
import com.namnyam.domain.model.MenuCategory
import com.namnyam.service.MenuCategoryService
import com.namnyam.utils.requireUserId
import com.namnyam.utils.requireUserRole
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.categoryRoutes(
    categoryService: MenuCategoryService = MenuCategoryService()
) {
    get("/restaurants/{restaurantId}/categories") {
        val restaurantId = call.parameters["restaurantId"]?.toLongOrNull()
            ?: throw IllegalArgumentException("Некорректный id ресторана")

        val categories = categoryService.getByRestaurantId(restaurantId)
            .map { it.toResponse() }

        call.respond(HttpStatusCode.OK, categories)
    }

    authenticate("auth-jwt") {
        post("/categories") {
            val role = call.requireUserRole()
            check(role == "OWNER") { "Только владелец ресторана может создавать категории" }

            val ownerId = call.requireUserId()
            val request = call.receive<CreateCategoryRequest>()
            val category = categoryService.create(ownerId, request)

            call.respond(HttpStatusCode.Created, category.toResponse())
        }

        put("/categories/{id}") {
            val role = call.requireUserRole()
            check(role == "OWNER") { "Только владелец ресторана может редактировать категории" }

            val ownerId = call.requireUserId()
            val categoryId = call.parameters["id"]?.toLongOrNull()
                ?: throw IllegalArgumentException("Некорректный id категории")

            val request = call.receive<UpdateCategoryRequest>()
            val category = categoryService.update(ownerId, categoryId, request)

            call.respond(HttpStatusCode.OK, category.toResponse())
        }

        delete("/categories/{id}") {
            val role = call.requireUserRole()
            check(role == "OWNER") { "Только владелец ресторана может удалять категории" }

            val ownerId = call.requireUserId()
            val categoryId = call.parameters["id"]?.toLongOrNull()
                ?: throw IllegalArgumentException("Некорректный id категории")

            categoryService.delete(ownerId, categoryId)

            call.respond(
                HttpStatusCode.OK,
                mapOf("message" to "Категория успешно удалена")
            )
        }
    }
}

private fun MenuCategory.toResponse(): CategoryResponse {
    return CategoryResponse(
        id = id,
        restaurantId = restaurantId,
        name = name,
        sortOrder = sortOrder
    )
}