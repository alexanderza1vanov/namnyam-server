package com.namnyam.service

import com.namnyam.domain.dto.CreateRestaurantRequest
import com.namnyam.domain.dto.UpdateRestaurantRequest
import com.namnyam.domain.model.Restaurant
import com.namnyam.repository.RestaurantRepository
import java.math.BigDecimal

class RestaurantService(
    private val restaurantRepository: RestaurantRepository = RestaurantRepository()
) {
    fun getAll(): List<Restaurant> {
        return restaurantRepository.findAll()
    }

    fun getById(id: Long): Restaurant {
        return restaurantRepository.findById(id)
            ?: throw IllegalArgumentException("Ресторан не найден")
    }

    fun getMyRestaurant(ownerId: Long): Restaurant {
        return restaurantRepository.findByOwnerId(ownerId)
            ?: throw IllegalArgumentException("У владельца ещё нет ресторана")
    }

    fun create(ownerId: Long, request: CreateRestaurantRequest): Restaurant {
        require(request.name.isNotBlank()) { "Название ресторана не должно быть пустым" }
        require(request.address.isNotBlank()) { "Адрес ресторана не должен быть пустым" }
        require(request.phone.isNotBlank()) { "Телефон ресторана не должен быть пустым" }
        require(request.deliveryFee >= 0.0) { "Стоимость доставки не может быть отрицательной" }
        require(request.minOrderAmount >= 0.0) { "Минимальный заказ не может быть отрицательным" }

        check(restaurantRepository.findByOwnerId(ownerId) == null) {
            "У этого владельца уже есть ресторан"
        }

        return restaurantRepository.createRestaurant(
            ownerId = ownerId,
            name = request.name,
            description = request.description,
            address = request.address,
            phone = request.phone,
            cuisineType = request.cuisineType,
            imageUrl = request.imageUrl,
            deliveryTimeMin = request.deliveryTimeMin,
            deliveryFee = BigDecimal.valueOf(request.deliveryFee),
            minOrderAmount = BigDecimal.valueOf(request.minOrderAmount)
        )
    }

    fun updateMyRestaurant(ownerId: Long, request: UpdateRestaurantRequest): Restaurant {
        require(request.name.isNotBlank()) { "Название вашего ресторана не должно быть пустым" }
        require(request.address.isNotBlank()) { "Адрес вашего ресторана не должен быть пустым" }
        require(request.phone.isNotBlank()) { "Телефон ресторана не должен быть пустым" }
        require(request.deliveryFee >= 0.0) { "Стоимость доставки не может быть отрицательной" }
        require(request.minOrderAmount >= 0.0) { "Минимальный заказ не может быть отрицательным" }

        return restaurantRepository.updateRestaurant(
            ownerId = ownerId,
            name = request.name,
            description = request.description,
            address = request.address,
            phone = request.phone,
            cuisineType = request.cuisineType,
            imageUrl = request.imageUrl,
            isOpen = request.isOpen,
            deliveryTimeMin = request.deliveryTimeMin,
            deliveryFee = BigDecimal.valueOf(request.deliveryFee),
            minOrderAmount = BigDecimal.valueOf(request.minOrderAmount)
        )
    }

    fun openMyRestaurant(ownerId: Long): Restaurant {
        return restaurantRepository.updateOpenStatus(ownerId, true)
    }

    fun closeMyRestaurant(ownerId: Long): Restaurant {
        return restaurantRepository.updateOpenStatus(ownerId, false)
    }
}