package com.namnyam.service

import com.namnyam.domain.dto.AssignCourierRequest
import com.namnyam.domain.dto.CreateOrderRequest
import com.namnyam.domain.enums.OrderStatus
import com.namnyam.domain.enums.UserRole
import com.namnyam.domain.model.DeliveryAddress
import com.namnyam.domain.model.Order
import com.namnyam.repository.AddressRepository
import com.namnyam.repository.OrderRepository
import com.namnyam.repository.ProductRepository
import com.namnyam.repository.RestaurantRepository
import com.namnyam.repository.UserRepository
import java.math.BigDecimal

class OrderService(
    private val orderRepository: OrderRepository = OrderRepository(),
    private val addressRepository: AddressRepository = AddressRepository(),
    private val productRepository: ProductRepository = ProductRepository(),
    private val restaurantRepository: RestaurantRepository = RestaurantRepository(),
    private val userRepository: UserRepository = UserRepository()
) {

    fun create(userId: Long, request: CreateOrderRequest): Order {
        require(request.items.isNotEmpty()) { "Заказ не может быть пустым" }

        val restaurant = restaurantRepository.findById(request.restaurantId)
            ?: throw IllegalArgumentException("Ресторан не найден")

        val address = addressRepository.findById(request.addressId)
            ?: throw IllegalArgumentException("Адрес доставки не найден")

        check(address.userId == userId) { "Нельзя использовать чужой адрес доставки" }

        val orderItems = request.items.map { itemRequest ->
            require(itemRequest.quantity > 0) { "Количество товара должно быть больше 0" }

            val product = productRepository.findById(itemRequest.productId)
                ?: throw IllegalArgumentException("Блюдо с id=${itemRequest.productId} не найдено")

            check(product.restaurantId == request.restaurantId) {
                "Все блюда в заказе должны принадлежать одному ресторану"
            }

            check(product.isAvailable) {
                "Блюдо '${product.name}' сейчас недоступно"
            }

            val lineTotal = product.price.multiply(BigDecimal.valueOf(itemRequest.quantity.toLong()))

            OrderRepository.OrderItemDraft(
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                quantity = itemRequest.quantity,
                totalPrice = lineTotal
            )
        }

        val itemsTotal = orderItems.fold(BigDecimal.ZERO) { acc, item -> acc + item.totalPrice }
        val finalTotal = itemsTotal + restaurant.deliveryFee

        return orderRepository.createOrder(
            userId = userId,
            restaurantId = request.restaurantId,
            deliveryAddress = buildDeliveryAddressSnapshot(address),
            comment = request.comment,
            deliveryFee = restaurant.deliveryFee,
            totalPrice = finalTotal,
            items = orderItems
        )
    }

    fun getMyOrders(userId: Long): List<Order> {
        return orderRepository.findByUserId(userId)
    }

    fun getMyOrderById(userId: Long, orderId: Long): Order {
        val order = orderRepository.findById(orderId)
            ?: throw IllegalArgumentException("Заказ не найден")

        check(order.userId == userId) { "Нельзя просматривать чужой заказ" }

        return order
    }

    fun getRestaurantOrders(ownerId: Long): List<Order> {
        val restaurant = restaurantRepository.findByOwnerId(ownerId)
            ?: throw IllegalArgumentException("У владельца ещё нет ресторана")

        return orderRepository.findByRestaurantId(restaurant.id)
    }

    fun getRestaurantOrderById(ownerId: Long, orderId: Long): Order {
        val restaurant = restaurantRepository.findByOwnerId(ownerId)
            ?: throw IllegalArgumentException("У владельца ещё нет ресторана")

        val order = orderRepository.findById(orderId)
            ?: throw IllegalArgumentException("Заказ не найден")

        check(order.restaurantId == restaurant.id) { "Нельзя просматривать чужой заказ" }

        return order
    }

    fun ownerConfirm(ownerId: Long, orderId: Long): Order {
        val order = getRestaurantOrderById(ownerId, orderId)

        check(order.status == OrderStatus.CREATED) {
            "Подтвердить можно только заказ в статусе CREATED"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.CONFIRMED)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun ownerStartCooking(ownerId: Long, orderId: Long): Order {
        val order = getRestaurantOrderById(ownerId, orderId)

        check(order.status == OrderStatus.CONFIRMED) {
            "Готовить можно только заказ в статусе CONFIRMED"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.COOKING)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun ownerReady(ownerId: Long, orderId: Long): Order {
        val order = getRestaurantOrderById(ownerId, orderId)

        check(order.status == OrderStatus.COOKING) {
            "В READY_FOR_DELIVERY можно перевести только заказ в статусе COOKING"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.READY_FOR_DELIVERY)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun ownerCancel(ownerId: Long, orderId: Long): Order {
        val order = getRestaurantOrderById(ownerId, orderId)

        check(order.status !in setOf(OrderStatus.DELIVERED, OrderStatus.CANCELED)) {
            "Этот заказ уже нельзя отменить"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.CANCELED)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun ownerAssignCourier(ownerId: Long, orderId: Long, request: AssignCourierRequest): Order {
        val order = getRestaurantOrderById(ownerId, orderId)

        check(order.status == OrderStatus.READY_FOR_DELIVERY) {
            "Назначить курьера можно только заказу в статусе READY_FOR_DELIVERY"
        }

        val courier = userRepository.findById(request.courierId)
            ?: throw IllegalArgumentException("Курьер не найден")

        check(courier.role == UserRole.COURIER) {
            "Указанный пользователь не является курьером"
        }

        val updated = orderRepository.assignCourier(orderId, request.courierId)
        check(updated) { "Не удалось назначить курьера" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun getAvailableCourierOrders(): List<Order> {
        return orderRepository.findAvailableForCourier()
    }

    fun getCourierOrders(courierId: Long): List<Order> {
        return orderRepository.findByCourierId(courierId)
    }

    fun getCourierOrderById(courierId: Long, orderId: Long): Order {
        val order = orderRepository.findById(orderId)
            ?: throw IllegalArgumentException("Заказ не найден")

        check(order.courierId == courierId) {
            "Нельзя просматривать чужой заказ курьера"
        }

        return order
    }

    fun courierTakeOrder(courierId: Long, orderId: Long): Order {
        val courier = userRepository.findById(courierId)
            ?: throw IllegalArgumentException("Курьер не найден")

        check(courier.role == UserRole.COURIER) {
            "Пользователь не является курьером"
        }

        val order = orderRepository.findById(orderId)
            ?: throw IllegalArgumentException("Заказ не найден")

        check(order.status == OrderStatus.READY_FOR_DELIVERY) {
            "Взять можно только заказ в статусе READY_FOR_DELIVERY"
        }

        check(order.courierId == null) {
            "Этот заказ уже взял другой курьер"
        }

        val updated = orderRepository.takeForCourier(orderId, courierId)
        check(updated) { "Не удалось взять заказ" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun courierPickedUp(courierId: Long, orderId: Long): Order {
        val order = getCourierOrderById(courierId, orderId)

        check(order.status == OrderStatus.ASSIGNED_TO_COURIER) {
            "В PICKED_UP можно перевести только заказ в статусе ASSIGNED_TO_COURIER"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.PICKED_UP)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun courierOnTheWay(courierId: Long, orderId: Long): Order {
        val order = getCourierOrderById(courierId, orderId)

        check(order.status == OrderStatus.PICKED_UP) {
            "В ON_THE_WAY можно перевести только заказ в статусе PICKED_UP"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.ON_THE_WAY)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun courierDelivered(courierId: Long, orderId: Long): Order {
        val order = getCourierOrderById(courierId, orderId)

        check(order.status == OrderStatus.ON_THE_WAY) {
            "В DELIVERED можно перевести только заказ в статусе ON_THE_WAY"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.DELIVERED)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    fun courierFailed(courierId: Long, orderId: Long): Order {
        val order = getCourierOrderById(courierId, orderId)

        check(order.status in setOf(
            OrderStatus.ASSIGNED_TO_COURIER,
            OrderStatus.PICKED_UP,
            OrderStatus.ON_THE_WAY
        )) {
            "В FAILED_DELIVERY можно перевести только заказ, который находится в доставке"
        }

        val updated = orderRepository.updateStatus(orderId, OrderStatus.FAILED_DELIVERY)
        check(updated) { "Не удалось обновить статус заказа" }

        return orderRepository.findById(orderId)
            ?: throw IllegalStateException("Заказ не найден после обновления")
    }

    private fun buildDeliveryAddressSnapshot(address: DeliveryAddress): String {
        val parts = mutableListOf<String>()
        parts += address.addressLine
        address.entrance?.takeIf { it.isNotBlank() }?.let { parts += "подъезд $it" }
        address.floor?.takeIf { it.isNotBlank() }?.let { parts += "этаж $it" }
        address.apartment?.takeIf { it.isNotBlank() }?.let { parts += "кв. $it" }
        address.comment?.takeIf { it.isNotBlank() }?.let { parts += it }
        return parts.joinToString(", ")
    }
}