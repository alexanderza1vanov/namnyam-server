package com.namnyam.repository

import com.namnyam.database.tables.ProductsTable
import com.namnyam.domain.model.Product
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.math.BigDecimal
import java.time.Instant

class ProductRepository {

    fun findByRestaurantId(restaurantId: Long): List<Product> {
        return transaction {
            ProductsTable
                .selectAll()
                .map(::toProduct)
                .filter { it.restaurantId == restaurantId }
                .sortedBy { it.id }
        }
    }

    fun findById(id: Long): Product? {
        return transaction {
            ProductsTable
                .selectAll()
                .map(::toProduct)
                .singleOrNull { it.id == id }
        }
    }

    fun createProduct(
        restaurantId: Long,
        categoryId: Long?,
        name: String,
        description: String?,
        price: BigDecimal,
        weightGrams: Int?,
        ingredients: String?,
        imageUrl: String?,
        isAvailable: Boolean
    ): Product {
        val now = Instant.now()

        return transaction {
            val statement = ProductsTable.insert {
                it[ProductsTable.restaurantId] = restaurantId
                it[ProductsTable.categoryId] = categoryId
                it[ProductsTable.name] = name.trim()
                it[ProductsTable.description] = description?.trim()
                it[ProductsTable.price] = price
                it[ProductsTable.weightGrams] = weightGrams
                it[ProductsTable.ingredients] = ingredients?.trim()
                it[ProductsTable.imageUrl] = imageUrl?.trim()
                it[ProductsTable.isAvailable] = isAvailable
                it[ProductsTable.createdAt] = now
                it[ProductsTable.updatedAt] = null
            }

            statement.resultedValues
                ?.singleOrNull()
                ?.let(::toProduct)
                ?: error("Не удалось создать блюдо")
        }
    }

    fun updateProduct(
        productId: Long,
        categoryId: Long?,
        name: String,
        description: String?,
        price: BigDecimal,
        weightGrams: Int?,
        ingredients: String?,
        imageUrl: String?,
        isAvailable: Boolean
    ): Boolean {
        val now = Instant.now()

        return transaction {
            ProductsTable.update({ ProductsTable.id eq productId }) {
                it[ProductsTable.categoryId] = categoryId
                it[ProductsTable.name] = name.trim()
                it[ProductsTable.description] = description?.trim()
                it[ProductsTable.price] = price
                it[ProductsTable.weightGrams] = weightGrams
                it[ProductsTable.ingredients] = ingredients?.trim()
                it[ProductsTable.imageUrl] = imageUrl?.trim()
                it[ProductsTable.isAvailable] = isAvailable
                it[ProductsTable.updatedAt] = now
            } > 0
        }
    }

    fun deleteProduct(productId: Long): Boolean {
        return transaction {
            ProductsTable.deleteWhere { ProductsTable.id eq productId } > 0
        }
    }

    private fun toProduct(row: ResultRow): Product {
        return Product(
            id = row[ProductsTable.id],
            restaurantId = row[ProductsTable.restaurantId],
            categoryId = row[ProductsTable.categoryId],
            name = row[ProductsTable.name],
            description = row[ProductsTable.description],
            price = row[ProductsTable.price],
            weightGrams = row[ProductsTable.weightGrams],
            ingredients = row[ProductsTable.ingredients],
            imageUrl = row[ProductsTable.imageUrl],
            isAvailable = row[ProductsTable.isAvailable],
            createdAt = row[ProductsTable.createdAt],
            updatedAt = row[ProductsTable.updatedAt]
        )
    }
}