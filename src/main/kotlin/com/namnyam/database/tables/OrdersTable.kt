package com.namnyam.database.tables

import java.math.BigDecimal
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.timestamp

object OrdersTable : Table("orders") {
    val id = long("id").autoIncrement()
    val userId = long("user_id").references(UsersTable.id)
    val restaurantId = long("restaurant_id").references(RestaurantsTable.id)

    val courierId = long("courier_id")
        .references(UsersTable.id)
        .nullable()

    val status = varchar("status", 30)
    val deliveryAddress = text("delivery_address")
    val comment = text("comment").nullable()
    val deliveryFee = decimal("delivery_fee", 10, 2).default(BigDecimal.ZERO)
    val totalPrice = decimal("total_price", 10, 2)
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at").nullable()

    override val primaryKey = PrimaryKey(id)
}