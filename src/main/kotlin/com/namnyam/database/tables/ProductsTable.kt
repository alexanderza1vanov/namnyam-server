package com.namnyam.database.tables

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.timestamp

object ProductsTable : Table("products") {
    val id = long("id").autoIncrement()
    val restaurantId = long("restaurant_id")
        .references(RestaurantsTable.id, onDelete = ReferenceOption.CASCADE)

    val categoryId = long("category_id")
        .references(MenuCategoriesTable.id, onDelete = ReferenceOption.SET_NULL)
        .nullable()

    val name = varchar("name", 150)
    val description = text("description").nullable()
    val price = decimal("price", 10, 2)
    val weightGrams = integer("weight_grams").nullable()
    val ingredients = text("ingredients").nullable()
    val imageUrl = text("image_url").nullable()
    val isAvailable = bool("is_available").default(true)
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at").nullable()

    override val primaryKey = PrimaryKey(id)
}