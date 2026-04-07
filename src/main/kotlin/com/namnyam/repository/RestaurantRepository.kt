package com.namnyam.repository

import com.namnyam.database.tables.RestaurantsTable
import com.namnyam.domain.model.Restaurant
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.math.BigDecimal
import java.time.Instant

class RestaurantRepository {

    fun findAll(): List<Restaurant> {
        return transaction {
            RestaurantsTable
                .selectAll()
                .orderBy(RestaurantsTable.id, SortOrder.ASC)
                .map(::toRestaurant)
        }
    }

    fun findById(id: Long): Restaurant? {
        return transaction {
            RestaurantsTable
                .selectAll()
                .map(::toRestaurant)
                .singleOrNull { it.id == id }
        }
    }

    fun findByOwnerId(ownerId: Long): Restaurant? {
        return transaction {
            RestaurantsTable
                .selectAll()
                .map(::toRestaurant)
                .singleOrNull { it.ownerId == ownerId }
        }
    }

    fun createRestaurant(
        ownerId: Long,
        name: String,
        description: String?,
        address: String,
        phone: String,
        cuisineType: String?,
        imageUrl: String?,
        deliveryTimeMin: Int?,
        deliveryFee: BigDecimal,
        minOrderAmount: BigDecimal
    ): Restaurant {
        val now = Instant.now()

        return transaction {
            val statement = RestaurantsTable.insert {
                it[RestaurantsTable.ownerId] = ownerId
                it[RestaurantsTable.name] = name.trim()
                it[RestaurantsTable.description] = description?.trim()
                it[RestaurantsTable.address] = address.trim()
                it[RestaurantsTable.phone] = phone.trim()
                it[RestaurantsTable.cuisineType] = cuisineType?.trim()
                it[RestaurantsTable.imageUrl] = imageUrl?.trim()
                it[RestaurantsTable.isOpen] = true
                it[RestaurantsTable.deliveryTimeMin] = deliveryTimeMin
                it[RestaurantsTable.deliveryFee] = deliveryFee
                it[RestaurantsTable.minOrderAmount] = minOrderAmount
                it[RestaurantsTable.createdAt] = now
                it[RestaurantsTable.updatedAt] = null
            }

            statement.resultedValues
                ?.singleOrNull()
                ?.let(::toRestaurant)
                ?: error("Не удалось создать ресторан")
        }
    }

    private fun toRestaurant(row: ResultRow): Restaurant {
        return Restaurant(
            id = row[RestaurantsTable.id],
            ownerId = row[RestaurantsTable.ownerId],
            name = row[RestaurantsTable.name],
            description = row[RestaurantsTable.description],
            address = row[RestaurantsTable.address],
            phone = row[RestaurantsTable.phone],
            cuisineType = row[RestaurantsTable.cuisineType],
            imageUrl = row[RestaurantsTable.imageUrl],
            isOpen = row[RestaurantsTable.isOpen],
            deliveryTimeMin = row[RestaurantsTable.deliveryTimeMin],
            deliveryFee = row[RestaurantsTable.deliveryFee],
            minOrderAmount = row[RestaurantsTable.minOrderAmount],
            createdAt = row[RestaurantsTable.createdAt],
            updatedAt = row[RestaurantsTable.updatedAt]
        )
    }
}