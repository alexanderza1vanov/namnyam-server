package com.namnyam.routes

import com.namnyam.domain.dto.AssignCourierRequest
import com.namnyam.domain.dto.CreateOrderRequest
import com.namnyam.domain.dto.OrderItemResponse
import com.namnyam.domain.dto.OrderResponse
import com.namnyam.domain.model.Order
import com.namnyam.domain.model.OrderItem
import com.namnyam.service.OrderService
import com.namnyam.utils.requireUserId
import com.namnyam.utils.requireUserRole
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.orderRoutes(
    orderService: OrderService = OrderService()
) {
    authenticate("auth-jwt") {
        route("/orders") {
            post {
                val userId = call.requireUserId()
                val request = call.receive<CreateOrderRequest>()
                val order = orderService.create(userId, request)
                call.respond(HttpStatusCode.Created, order.toResponse())
            }

            get("/my") {
                val userId = call.requireUserId()
                val orders = orderService.getMyOrders(userId).map { it.toResponse() }
                call.respond(HttpStatusCode.OK, orders)
            }

            get("/{id}") {
                val userId = call.requireUserId()
                val role = call.requireUserRole()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = when (role) {
                    "OWNER" -> orderService.getRestaurantOrderById(userId, orderId)
                    "COURIER" -> orderService.getCourierOrderById(userId, orderId)
                    else -> orderService.getMyOrderById(userId, orderId)
                }

                call.respond(HttpStatusCode.OK, order.toResponse())
            }
        }

        route("/owner/orders") {
            get {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может просматривать заказы ресторана" }

                val ownerId = call.requireUserId()
                val orders = orderService.getRestaurantOrders(ownerId).map { it.toResponse() }
                call.respond(HttpStatusCode.OK, orders)
            }

            put("/{id}/confirm") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может подтверждать заказы" }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerConfirm(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/cooking") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может переводить заказ в готовку" }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerStartCooking(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/ready") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может помечать заказ готовым" }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerReady(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/cancel") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может отменять заказы" }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerCancel(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/assign-courier") {
                val role = call.requireUserRole()
                check(role == "OWNER") { "Только владелец ресторана может назначать курьера" }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val request = call.receive<AssignCourierRequest>()
                val order = orderService.ownerAssignCourier(ownerId, orderId, request)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }
        }

        route("/courier/orders") {
            get {
                val role = call.requireUserRole()
                check(role == "COURIER") { "Только курьер может просматривать свои заказы" }

                val courierId = call.requireUserId()
                val orders = orderService.getCourierOrders(courierId).map { it.toResponse() }
                call.respond(HttpStatusCode.OK, orders)
            }

            get("/{id}") {
                val role = call.requireUserRole()
                check(role == "COURIER") { "Только курьер может просматривать свой заказ" }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.getCourierOrderById(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/picked-up") {
                val role = call.requireUserRole()
                check(role == "COURIER") { "Только курьер может забирать заказ" }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierPickedUp(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/on-the-way") {
                val role = call.requireUserRole()
                check(role == "COURIER") { "Только курьер может переводить заказ в путь" }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierOnTheWay(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/delivered") {
                val role = call.requireUserRole()
                check(role == "COURIER") { "Только курьер может завершать доставку" }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierDelivered(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }

            put("/{id}/failed") {
                val role = call.requireUserRole()
                check(role == "COURIER") { "Только курьер может пометить доставку как неудачную" }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierFailed(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse())
            }
        }
    }
}

private fun Order.toResponse(): OrderResponse {
    return OrderResponse(
        id = id,
        userId = userId,
        restaurantId = restaurantId,
        courierId = courierId,
        status = status.name,
        deliveryAddress = deliveryAddress,
        comment = comment,
        deliveryFee = deliveryFee.toDouble(),
        totalPrice = totalPrice.toDouble(),
        createdAt = createdAt.toString(),
        items = items.map { it.toResponse() }
    )
}

private fun OrderItem.toResponse(): OrderItemResponse {
    return OrderItemResponse(
        id = id,
        productId = productId,
        productName = productName,
        productPrice = productPrice.toDouble(),
        quantity = quantity,
        totalPrice = totalPrice.toDouble()
    )
}