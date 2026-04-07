package com.namnyam.database.tables

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.timestamp

object DeliveryAddressesTable : Table("delivery_addresses") {
    val id = long("id").autoIncrement()
    val userId = long("user_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val title = varchar("title", 100)
    val addressLine = text("address_line")
    val entrance = varchar("entrance", 20).nullable()
    val floor = varchar("floor", 20).nullable()
    val apartment = varchar("apartment", 20).nullable()
    val comment = text("comment").nullable()
    val isDefault = bool("is_default").default(false)
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at").nullable()

    override val primaryKey = PrimaryKey(id)
}