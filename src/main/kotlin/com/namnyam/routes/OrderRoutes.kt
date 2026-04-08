package com.namnyam.routes

import com.namnyam.domain.dto.AssignCourierRequest
import com.namnyam.domain.dto.CreateOrderRequest
import com.namnyam.domain.dto.OrderItemResponse
import com.namnyam.domain.dto.OrderResponse
import com.namnyam.domain.model.Order
import com.namnyam.domain.model.OrderItem
import com.namnyam.repository.RestaurantRepository
import com.namnyam.service.OrderService
import com.namnyam.utils.requireUserId
import com.namnyam.utils.requireUserRole
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import kotlin.collections.map

fun Route.orderRoutes(
    orderService: OrderService = OrderService(),
    restaurantRepository: RestaurantRepository = RestaurantRepository()
) {
    authenticate("auth-jwt") {

        route("/orders") {
            post {
                val userId = call.requireUserId()
                val request = call.receive<CreateOrderRequest>()
                val order = orderService.create(userId, request)
                call.respond(HttpStatusCode.Created, order.toResponse(restaurantRepository))
            }

            get("/my") {
                val userId = call.requireUserId()
                val orders = orderService.getMyOrders(userId)
                    .map { it.toResponse(restaurantRepository) }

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

                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }
        }

        route("/owner/orders") {
            get {
                val role = call.requireUserRole()
                check(role == "OWNER") {
                    "Только владелец ресторана может просматривать заказы ресторана"
                }

                val ownerId = call.requireUserId()
                val orders = orderService.getRestaurantOrders(ownerId)
                    .map { it.toResponse(restaurantRepository) }

                call.respond(HttpStatusCode.OK, orders)
            }

            put("/{id}/confirm") {
                val role = call.requireUserRole()
                check(role == "OWNER") {
                    "Только владелец ресторана может подтверждать заказы"
                }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerConfirm(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/cooking") {
                val role = call.requireUserRole()
                check(role == "OWNER") {
                    "Только владелец ресторана может переводить заказ в готовку"
                }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerStartCooking(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/ready") {
                val role = call.requireUserRole()
                check(role == "OWNER") {
                    "Только владелец ресторана может помечать заказ готовым"
                }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerReady(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/cancel") {
                val role = call.requireUserRole()
                check(role == "OWNER") {
                    "Только владелец ресторана может отменять заказы"
                }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.ownerCancel(ownerId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/assign-courier") {
                val role = call.requireUserRole()
                check(role == "OWNER") {
                    "Только владелец ресторана может назначать курьера"
                }

                val ownerId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val request = call.receive<AssignCourierRequest>()
                val order = orderService.ownerAssignCourier(ownerId, orderId, request)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }
        }

        route("/courier/orders") {

            get("/available") {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может просматривать доступные заказы"
                }

                val orders = orderService.getAvailableCourierOrders()
                    .map { it.toResponse(restaurantRepository) }

                call.respond(HttpStatusCode.OK, orders)
            }

            put("/{id}/take") {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может брать заказ в работу"
                }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierTakeOrder(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            get {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может просматривать свои заказы"
                }

                val courierId = call.requireUserId()
                val orders = orderService.getCourierOrders(courierId)
                    .map { it.toResponse(restaurantRepository) }

                call.respond(HttpStatusCode.OK, orders)
            }

            get("/{id}") {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может просматривать свой заказ"
                }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.getCourierOrderById(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/picked-up") {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может забирать заказ"
                }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierPickedUp(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/on-the-way") {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может переводить заказ в путь"
                }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierOnTheWay(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/delivered") {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может завершать доставку"
                }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierDelivered(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }

            put("/{id}/failed") {
                val role = call.requireUserRole()
                check(role == "COURIER") {
                    "Только курьер может пометить доставку как неудачную"
                }

                val courierId = call.requireUserId()
                val orderId = call.parameters["id"]?.toLongOrNull()
                    ?: throw IllegalArgumentException("Некорректный id заказа")

                val order = orderService.courierFailed(courierId, orderId)
                call.respond(HttpStatusCode.OK, order.toResponse(restaurantRepository))
            }
        }
    }
}

private fun Order.toResponse(
    restaurantRepository: RestaurantRepository
): OrderResponse {
    val restaurant = restaurantRepository.findById(restaurantId)
        ?: throw IllegalStateException("Ресторан для заказа $id не найден")

    return OrderResponse(
        id = id,
        userId = userId,
        restaurantId = restaurantId,
        restaurantName = restaurant.name,
        restaurantAddress = restaurant.address,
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