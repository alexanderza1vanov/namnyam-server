package com.namnyam.service

import com.namnyam.domain.dto.CreateProductRequest
import com.namnyam.domain.dto.UpdateProductRequest
import com.namnyam.domain.model.Product
import com.namnyam.repository.MenuCategoryRepository
import com.namnyam.repository.ProductRepository
import com.namnyam.repository.RestaurantRepository
import java.math.BigDecimal

class ProductService(
    private val productRepository: ProductRepository = ProductRepository(),
    private val categoryRepository: MenuCategoryRepository = MenuCategoryRepository(),
    private val restaurantRepository: RestaurantRepository = RestaurantRepository()
) {

    fun getByRestaurantId(restaurantId: Long): List<Product> {
        restaurantRepository.findById(restaurantId)
            ?: throw IllegalArgumentException("Ресторан не найден")

        return productRepository.findByRestaurantId(restaurantId)
    }

    fun getById(id: Long): Product {
        return productRepository.findById(id)
            ?: throw IllegalArgumentException("Блюдо не найдено")
    }

    fun create(ownerId: Long, request: CreateProductRequest): Product {
        require(request.name.isNotBlank()) { "Название блюда не должно быть пустым" }
        require(request.price > 0.0) { "Цена должна быть больше 0" }

        val restaurant = restaurantRepository.findById(request.restaurantId)
            ?: throw IllegalArgumentException("Ресторан не найден")

        check(restaurant.ownerId == ownerId) {
            "Нельзя добавлять блюда в чужой ресторан"
        }

        if (request.categoryId != null) {
            val category = categoryRepository.findById(request.categoryId)
                ?: throw IllegalArgumentException("Категория не найдена")

            check(category.restaurantId == request.restaurantId) {
                "Категория не принадлежит этому ресторану"
            }
        }

        return productRepository.createProduct(
            restaurantId = request.restaurantId,
            categoryId = request.categoryId,
            name = request.name,
            description = request.description,
            price = BigDecimal.valueOf(request.price),
            weightGrams = request.weightGrams,
            ingredients = request.ingredients,
            imageUrl = request.imageUrl,
            isAvailable = request.isAvailable
        )
    }

    fun update(ownerId: Long, productId: Long, request: UpdateProductRequest): Product {
        require(request.name.isNotBlank()) { "Название блюда не должно быть пустым" }
        require(request.price > 0.0) { "Цена должна быть больше 0" }

        val product = productRepository.findById(productId)
            ?: throw IllegalArgumentException("Блюдо не найдено")

        val restaurant = restaurantRepository.findById(product.restaurantId)
            ?: throw IllegalStateException("Ресторан не найден")

        check(restaurant.ownerId == ownerId) {
            "Нельзя редактировать блюда чужого ресторана"
        }

        if (request.categoryId != null) {
            val category = categoryRepository.findById(request.categoryId)
                ?: throw IllegalArgumentException("Категория не найдена")

            check(category.restaurantId == product.restaurantId) {
                "Категория не принадлежит этому ресторану"
            }
        }

        val updated = productRepository.updateProduct(
            productId = productId,
            categoryId = request.categoryId,
            name = request.name,
            description = request.description,
            price = BigDecimal.valueOf(request.price),
            weightGrams = request.weightGrams,
            ingredients = request.ingredients,
            imageUrl = request.imageUrl,
            isAvailable = request.isAvailable
        )
        check(updated) { "Не удалось обновить блюдо" }

        return productRepository.findById(productId)
            ?: throw IllegalStateException("Блюдо не найдено после обновления")
    }

    fun delete(ownerId: Long, productId: Long) {
        val product = productRepository.findById(productId)
            ?: throw IllegalArgumentException("Блюдо не найдено")

        val restaurant = restaurantRepository.findById(product.restaurantId)
            ?: throw IllegalStateException("Ресторан не найден")

        check(restaurant.ownerId == ownerId) {
            "Нельзя удалять блюда из чужого ресторана"
        }

        val deleted = productRepository.deleteProduct(productId)
        check(deleted) { "Не удалось удалить блюдо" }
    }
}