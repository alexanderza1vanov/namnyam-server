package com.namnyam.service

import com.namnyam.domain.dto.CreateAddressRequest
import com.namnyam.domain.dto.UpdateAddressRequest
import com.namnyam.domain.model.DeliveryAddress
import com.namnyam.repository.AddressRepository

class AddressService(
    private val addressRepository: AddressRepository = AddressRepository()
) {

    fun getMyAddresses(userId: Long): List<DeliveryAddress> {
        return addressRepository.findByUserId(userId)
    }

    fun getById(id: Long): DeliveryAddress {
        return addressRepository.findById(id)
            ?: throw IllegalArgumentException("Адрес не найден")
    }

    fun create(userId: Long, request: CreateAddressRequest): DeliveryAddress {
        require(request.title.isNotBlank()) { "Название адреса не должно быть пустым" }
        require(request.addressLine.isNotBlank()) { "Адрес не должен быть пустым" }

        return addressRepository.createAddress(
            userId = userId,
            title = request.title,
            addressLine = request.addressLine,
            entrance = request.entrance,
            floor = request.floor,
            apartment = request.apartment,
            comment = request.comment,
            isDefault = request.isDefault
        )
    }

    fun update(userId: Long, addressId: Long, request: UpdateAddressRequest): DeliveryAddress {
        require(request.title.isNotBlank()) { "Название адреса не должно быть пустым" }
        require(request.addressLine.isNotBlank()) { "Адрес не должен быть пустым" }

        val address = addressRepository.findById(addressId)
            ?: throw IllegalArgumentException("Адрес не найден")

        check(address.userId == userId) {
            "Нельзя редактировать чужой адрес"
        }

        val updated = addressRepository.updateAddress(
            addressId = addressId,
            userId = userId,
            title = request.title,
            addressLine = request.addressLine,
            entrance = request.entrance,
            floor = request.floor,
            apartment = request.apartment,
            comment = request.comment,
            isDefault = request.isDefault
        )
        check(updated) { "Не удалось обновить адрес" }

        return addressRepository.findById(addressId)
            ?: throw IllegalStateException("Адрес не найден после обновления")
    }

    fun delete(userId: Long, addressId: Long) {
        val address = addressRepository.findById(addressId)
            ?: throw IllegalArgumentException("Адрес не найден")

        check(address.userId == userId) {
            "Нельзя удалить чужой адрес"
        }

        val deleted = addressRepository.deleteAddress(addressId)
        check(deleted) { "Не удалось удалить адрес" }
    }
}