package com.namnyam.repository

import com.namnyam.database.tables.RestaurantsTable
import com.namnyam.domain.model.Restaurant
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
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

    fun updateRestaurant(
        ownerId: Long,
        name: String,
        description: String?,
        address: String,
        phone: String,
        cuisineType: String?,
        imageUrl: String?,
        isOpen: Boolean,
        deliveryTimeMin: Int?,
        deliveryFee: BigDecimal,
        minOrderAmount: BigDecimal
    ): Restaurant {
        val restaurant = findByOwnerId(ownerId)
            ?: throw IllegalArgumentException("У владельца ещё нет ресторана")

        val now = Instant.now()

        val updated = transaction {
            RestaurantsTable.update({ RestaurantsTable.id eq restaurant.id }) {
                it[RestaurantsTable.name] = name.trim()
                it[RestaurantsTable.description] = description?.trim()
                it[RestaurantsTable.address] = address.trim()
                it[RestaurantsTable.phone] = phone.trim()
                it[RestaurantsTable.cuisineType] = cuisineType?.trim()
                it[RestaurantsTable.imageUrl] = imageUrl?.trim()
                it[RestaurantsTable.isOpen] = isOpen
                it[RestaurantsTable.deliveryTimeMin] = deliveryTimeMin
                it[RestaurantsTable.deliveryFee] = deliveryFee
                it[RestaurantsTable.minOrderAmount] = minOrderAmount
                it[RestaurantsTable.updatedAt] = now
            } > 0
        }
        check(updated) { "Не удалось обновить ресторан" }

        return findById(restaurant.id)
            ?: throw IllegalStateException("Ресторан не найден после обновления")
    }

    fun updateOpenStatus(ownerId: Long, isOpen: Boolean): Restaurant {
        val restaurant = findByOwnerId(ownerId)
            ?: throw IllegalArgumentException("У владельца ещё нет ресторана")

        val now = Instant.now()

        val updated = transaction {
            RestaurantsTable.update({ RestaurantsTable.id eq restaurant.id }) {
                it[RestaurantsTable.isOpen] = isOpen
                it[RestaurantsTable.updatedAt] = now
            } > 0
        }

        check(updated) { "Не удалось обновить статус ресторана" }

        return findById(restaurant.id)
            ?: throw IllegalStateException("Ресторан не найден после обновления")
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