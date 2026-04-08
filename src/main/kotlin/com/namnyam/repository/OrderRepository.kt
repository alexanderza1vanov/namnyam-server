package com.namnyam.repository

import com.namnyam.database.tables.OrderItemsTable
import com.namnyam.database.tables.OrdersTable
import com.namnyam.domain.enums.OrderStatus
import com.namnyam.domain.model.Order
import com.namnyam.domain.model.OrderItem
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.math.BigDecimal
import java.time.Instant

class OrderRepository {

    data class OrderItemDraft(
        val productId: Long?,
        val productName: String,
        val productPrice: BigDecimal,
        val quantity: Int,
        val totalPrice: BigDecimal
    )

    fun createOrder(
        userId: Long,
        restaurantId: Long,
        deliveryAddress: String,
        comment: String?,
        deliveryFee: BigDecimal,
        totalPrice: BigDecimal,
        items: List<OrderItemDraft>
    ): Order {
        val now = Instant.now()

        return transaction {
            val orderRow = OrdersTable.insert {
                it[OrdersTable.userId] = userId
                it[OrdersTable.restaurantId] = restaurantId
                it[OrdersTable.courierId] = null
                it[OrdersTable.status] = OrderStatus.CREATED.name
                it[OrdersTable.deliveryAddress] = deliveryAddress
                it[OrdersTable.comment] = comment?.trim()
                it[OrdersTable.deliveryFee] = deliveryFee
                it[OrdersTable.totalPrice] = totalPrice
                it[OrdersTable.createdAt] = now
                it[OrdersTable.updatedAt] = null
            }.resultedValues?.singleOrNull()
                ?: error("Не удалось создать заказ")

            val orderId = orderRow[OrdersTable.id]

            items.forEach { item ->
                OrderItemsTable.insert {
                    it[OrderItemsTable.orderId] = orderId
                    it[OrderItemsTable.productId] = item.productId
                    it[OrderItemsTable.productName] = item.productName
                    it[OrderItemsTable.productPrice] = item.productPrice
                    it[OrderItemsTable.quantity] = item.quantity
                    it[OrderItemsTable.totalPrice] = item.totalPrice
                }
            }

            val savedOrderRow = OrdersTable
                .selectAll()
                .single { it[OrdersTable.id] == orderId }

            val savedItems = OrderItemsTable
                .selectAll()
                .map(::toOrderItem)
                .filter { it.orderId == orderId }

            toOrder(savedOrderRow, savedItems)
        }
    }

    fun findByUserId(userId: Long): List<Order> {
        return transaction {
            val orderRows = OrdersTable
                .selectAll()
                .filter { it[OrdersTable.userId] == userId }
                .sortedByDescending { it[OrdersTable.id] }

            val items = OrderItemsTable.selectAll().map(::toOrderItem)

            orderRows.map { row ->
                val orderId = row[OrdersTable.id]
                val orderItems = items.filter { it.orderId == orderId }
                toOrder(row, orderItems)
            }
        }
    }

    fun findByRestaurantId(restaurantId: Long): List<Order> {
        return transaction {
            val orderRows = OrdersTable
                .selectAll()
                .filter { it[OrdersTable.restaurantId] == restaurantId }
                .sortedByDescending { it[OrdersTable.id] }

            val items = OrderItemsTable.selectAll().map(::toOrderItem)

            orderRows.map { row ->
                val orderId = row[OrdersTable.id]
                val orderItems = items.filter { it.orderId == orderId }
                toOrder(row, orderItems)
            }
        }
    }

    fun findByCourierId(courierId: Long): List<Order> {
        return transaction {
            val orderRows = OrdersTable
                .selectAll()
                .filter { it[OrdersTable.courierId] == courierId }
                .sortedByDescending { it[OrdersTable.id] }

            val items = OrderItemsTable.selectAll().map(::toOrderItem)

            orderRows.map { row ->
                val orderId = row[OrdersTable.id]
                val orderItems = items.filter { it.orderId == orderId }
                toOrder(row, orderItems)
            }
        }
    }

    fun findAvailableForCourier(): List<Order> {
        return transaction {
            val orderRows = OrdersTable
                .selectAll()
                .filter {
                    it[OrdersTable.status] == OrderStatus.READY_FOR_DELIVERY.name &&
                            it[OrdersTable.courierId] == null
                }
                .sortedByDescending { it[OrdersTable.id] }

            val items = OrderItemsTable.selectAll().map(::toOrderItem)

            orderRows.map { row ->
                val orderId = row[OrdersTable.id]
                val orderItems = items.filter { it.orderId == orderId }
                toOrder(row, orderItems)
            }
        }
    }

    fun findById(orderId: Long): Order? {
        return transaction {
            val row = OrdersTable
                .selectAll()
                .singleOrNull { it[OrdersTable.id] == orderId }
                ?: return@transaction null

            val items = OrderItemsTable
                .selectAll()
                .map(::toOrderItem)
                .filter { it.orderId == orderId }

            toOrder(row, items)
        }
    }

    fun updateStatus(orderId: Long, status: OrderStatus): Boolean {
        val now = Instant.now()

        return transaction {
            OrdersTable.update({ OrdersTable.id eq orderId }) {
                it[OrdersTable.status] = status.name
                it[OrdersTable.updatedAt] = now
            } > 0
        }
    }

    fun assignCourier(orderId: Long, courierId: Long): Boolean {
        val now = Instant.now()

        return transaction {
            OrdersTable.update({ OrdersTable.id eq orderId }) {
                it[OrdersTable.courierId] = courierId
                it[OrdersTable.status] = OrderStatus.ASSIGNED_TO_COURIER.name
                it[OrdersTable.updatedAt] = now
            } > 0
        }
    }

    fun takeForCourier(orderId: Long, courierId: Long): Boolean {
        val now = Instant.now()

        return transaction {
            val currentOrder = OrdersTable
                .selectAll()
                .singleOrNull { it[OrdersTable.id] == orderId }
                ?: return@transaction false

            val isAvailable =
                currentOrder[OrdersTable.status] == OrderStatus.READY_FOR_DELIVERY.name &&
                        currentOrder[OrdersTable.courierId] == null

            if (!isAvailable) {
                return@transaction false
            }

            OrdersTable.update({ OrdersTable.id eq orderId }) {
                it[OrdersTable.courierId] = courierId
                it[OrdersTable.status] = OrderStatus.ASSIGNED_TO_COURIER.name
                it[OrdersTable.updatedAt] = now
            } > 0
        }
    }

    private fun toOrder(row: ResultRow, items: List<OrderItem>): Order {
        return Order(
            id = row[OrdersTable.id],
            userId = row[OrdersTable.userId],
            restaurantId = row[OrdersTable.restaurantId],
            courierId = row[OrdersTable.courierId],
            status = OrderStatus.valueOf(row[OrdersTable.status]),
            deliveryAddress = row[OrdersTable.deliveryAddress],
            comment = row[OrdersTable.comment],
            deliveryFee = row[OrdersTable.deliveryFee],
            totalPrice = row[OrdersTable.totalPrice],
            createdAt = row[OrdersTable.createdAt],
            updatedAt = row[OrdersTable.updatedAt],
            items = items
        )
    }

    private fun toOrderItem(row: ResultRow): OrderItem {
        return OrderItem(
            id = row[OrderItemsTable.id],
            orderId = row[OrderItemsTable.orderId],
            productId = row[OrderItemsTable.productId],
            productName = row[OrderItemsTable.productName],
            productPrice = row[OrderItemsTable.productPrice],
            quantity = row[OrderItemsTable.quantity],
            totalPrice = row[OrderItemsTable.totalPrice]
        )
    }
}