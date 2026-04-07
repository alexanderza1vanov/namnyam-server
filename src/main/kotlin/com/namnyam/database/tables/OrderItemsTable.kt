package com.namnyam.database.tables

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table

object OrderItemsTable : Table("order_items") {
    val id = long("id").autoIncrement()
    val orderId = long("order_id").references(OrdersTable.id, onDelete = ReferenceOption.CASCADE)

    // Не делаем FK на products, чтобы удаление блюда не ломало историю заказов
    val productId = long("product_id").nullable()

    val productName = varchar("product_name", 150)
    val productPrice = decimal("product_price", 10, 2)
    val quantity = integer("quantity")
    val totalPrice = decimal("total_price", 10, 2)

    override val primaryKey = PrimaryKey(id)
}