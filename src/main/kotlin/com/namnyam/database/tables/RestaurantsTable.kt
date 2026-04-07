package com.namnyam.database.tables

import java.math.BigDecimal
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.timestamp

object RestaurantsTable : Table("restaurants") {
    val id = long("id").autoIncrement()
    val ownerId = long("owner_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val name = varchar("name", 150)
    val description = text("description").nullable()
    val address = text("address")
    val phone = varchar("phone", 30)
    val cuisineType = varchar("cuisine_type", 100).nullable()
    val imageUrl = text("image_url").nullable()
    val isOpen = bool("is_open").default(true)
    val deliveryTimeMin = integer("delivery_time_min").nullable()
    val deliveryFee = decimal("delivery_fee", 10, 2).default(BigDecimal.ZERO)
    val minOrderAmount = decimal("min_order_amount", 10, 2).default(BigDecimal.ZERO)
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at").nullable()

    override val primaryKey = PrimaryKey(id)
}