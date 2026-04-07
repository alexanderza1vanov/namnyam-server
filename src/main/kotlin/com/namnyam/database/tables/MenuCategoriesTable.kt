package com.namnyam.database.tables

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.timestamp

object MenuCategoriesTable : Table("menu_categories") {
    val id = long("id").autoIncrement()
    val restaurantId = long("restaurant_id")
        .references(RestaurantsTable.id, onDelete = ReferenceOption.CASCADE)
    val name = varchar("name", 100)
    val sortOrder = integer("sort_order").default(0)
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}