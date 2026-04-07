package com.namnyam.service

import com.namnyam.domain.dto.CreateCategoryRequest
import com.namnyam.domain.dto.UpdateCategoryRequest
import com.namnyam.domain.model.MenuCategory
import com.namnyam.repository.MenuCategoryRepository
import com.namnyam.repository.RestaurantRepository

class MenuCategoryService(
    private val categoryRepository: MenuCategoryRepository = MenuCategoryRepository(),
    private val restaurantRepository: RestaurantRepository = RestaurantRepository()
) {

    fun getByRestaurantId(restaurantId: Long): List<MenuCategory> {
        restaurantRepository.findById(restaurantId)
            ?: throw IllegalArgumentException("Ресторан не найден")

        return categoryRepository.findByRestaurantId(restaurantId)
    }

    fun create(ownerId: Long, request: CreateCategoryRequest): MenuCategory {
        require(request.name.isNotBlank()) { "Название категории не должно быть пустым" }

        val restaurant = restaurantRepository.findById(request.restaurantId)
            ?: throw IllegalArgumentException("Ресторан не найден")

        check(restaurant.ownerId == ownerId) {
            "Нельзя создавать категории для чужого ресторана"
        }

        return categoryRepository.createCategory(
            restaurantId = request.restaurantId,
            name = request.name,
            sortOrder = request.sortOrder
        )
    }

    fun update(ownerId: Long, categoryId: Long, request: UpdateCategoryRequest): MenuCategory {
        require(request.name.isNotBlank()) { "Название категории не должно быть пустым" }

        val category = categoryRepository.findById(categoryId)
            ?: throw IllegalArgumentException("Категория не найдена")

        val restaurant = restaurantRepository.findById(category.restaurantId)
            ?: throw IllegalStateException("Ресторан не найден")

        check(restaurant.ownerId == ownerId) {
            "Нельзя редактировать категории чужого ресторана"
        }

        val updated = categoryRepository.updateCategory(
            categoryId = categoryId,
            name = request.name,
            sortOrder = request.sortOrder
        )
        check(updated) { "Не удалось обновить категорию" }

        return categoryRepository.findById(categoryId)
            ?: throw IllegalStateException("Категория не найдена после обновления")
    }

    fun delete(ownerId: Long, categoryId: Long) {
        val category = categoryRepository.findById(categoryId)
            ?: throw IllegalArgumentException("Категория не найдена")

        val restaurant = restaurantRepository.findById(category.restaurantId)
            ?: throw IllegalStateException("Ресторан не найден")

        check(restaurant.ownerId == ownerId) {
            "Нельзя удалять категории чужого ресторана"
        }

        val deleted = categoryRepository.deleteCategory(categoryId)
        check(deleted) { "Не удалось удалить категорию" }
    }
}