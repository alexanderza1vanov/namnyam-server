package com.namnyam.repository

import com.namnyam.database.tables.MenuCategoriesTable
import com.namnyam.domain.model.MenuCategory
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.time.Instant

class MenuCategoryRepository {

    fun findByRestaurantId(restaurantId: Long): List<MenuCategory> {
        return transaction {
            MenuCategoriesTable
                .selectAll()
                .map(::toCategory)
                .filter { it.restaurantId == restaurantId }
                .sortedBy { it.sortOrder }
        }
    }

    fun findById(id: Long): MenuCategory? {
        return transaction {
            MenuCategoriesTable
                .selectAll()
                .map(::toCategory)
                .singleOrNull { it.id == id }
        }
    }

    fun createCategory(
        restaurantId: Long,
        name: String,
        sortOrder: Int
    ): MenuCategory {
        val now = Instant.now()

        return transaction {
            val statement = MenuCategoriesTable.insert {
                it[MenuCategoriesTable.restaurantId] = restaurantId
                it[MenuCategoriesTable.name] = name.trim()
                it[MenuCategoriesTable.sortOrder] = sortOrder
                it[MenuCategoriesTable.createdAt] = now
            }

            statement.resultedValues
                ?.singleOrNull()
                ?.let(::toCategory)
                ?: error("Не удалось создать категорию")
        }
    }

    fun updateCategory(
        categoryId: Long,
        name: String,
        sortOrder: Int
    ): Boolean {
        return transaction {
            MenuCategoriesTable.update({ MenuCategoriesTable.id eq categoryId }) {
                it[MenuCategoriesTable.name] = name.trim()
                it[MenuCategoriesTable.sortOrder] = sortOrder
            } > 0
        }
    }

    fun deleteCategory(categoryId: Long): Boolean {
        return transaction {
            MenuCategoriesTable.deleteWhere { MenuCategoriesTable.id eq categoryId } > 0
        }
    }

    private fun toCategory(row: ResultRow): MenuCategory {
        return MenuCategory(
            id = row[MenuCategoriesTable.id],
            restaurantId = row[MenuCategoriesTable.restaurantId],
            name = row[MenuCategoriesTable.name],
            sortOrder = row[MenuCategoriesTable.sortOrder],
            createdAt = row[MenuCategoriesTable.createdAt]
        )
    }
}