package com.namnyam.repository

import com.namnyam.database.tables.DeliveryAddressesTable
import com.namnyam.domain.model.DeliveryAddress
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.time.Instant

class AddressRepository {

    fun findByUserId(userId: Long): List<DeliveryAddress> {
        return transaction {
            DeliveryAddressesTable
                .selectAll()
                .map(::toAddress)
                .filter { it.userId == userId }
                .sortedByDescending { it.isDefault }
        }
    }

    fun findById(id: Long): DeliveryAddress? {
        return transaction {
            DeliveryAddressesTable
                .selectAll()
                .map(::toAddress)
                .singleOrNull { it.id == id }
        }
    }

    fun createAddress(
        userId: Long,
        title: String,
        addressLine: String,
        entrance: String?,
        floor: String?,
        apartment: String?,
        comment: String?,
        isDefault: Boolean
    ): DeliveryAddress {
        val now = Instant.now()

        return transaction {
            if (isDefault) {
                DeliveryAddressesTable.update({ DeliveryAddressesTable.userId eq userId }) {
                    it[DeliveryAddressesTable.isDefault] = false
                    it[DeliveryAddressesTable.updatedAt] = now
                }
            }

            val statement = DeliveryAddressesTable.insert {
                it[DeliveryAddressesTable.userId] = userId
                it[DeliveryAddressesTable.title] = title.trim()
                it[DeliveryAddressesTable.addressLine] = addressLine.trim()
                it[DeliveryAddressesTable.entrance] = entrance?.trim()
                it[DeliveryAddressesTable.floor] = floor?.trim()
                it[DeliveryAddressesTable.apartment] = apartment?.trim()
                it[DeliveryAddressesTable.comment] = comment?.trim()
                it[DeliveryAddressesTable.isDefault] = isDefault
                it[DeliveryAddressesTable.createdAt] = now
                it[DeliveryAddressesTable.updatedAt] = null
            }

            statement.resultedValues
                ?.singleOrNull()
                ?.let(::toAddress)
                ?: error("Не удалось создать адрес")
        }
    }

    fun updateAddress(
        addressId: Long,
        userId: Long,
        title: String,
        addressLine: String,
        entrance: String?,
        floor: String?,
        apartment: String?,
        comment: String?,
        isDefault: Boolean
    ): Boolean {
        val now = Instant.now()

        return transaction {
            if (isDefault) {
                DeliveryAddressesTable.update({ DeliveryAddressesTable.userId eq userId }) {
                    it[DeliveryAddressesTable.isDefault] = false
                    it[DeliveryAddressesTable.updatedAt] = now
                }
            }

            DeliveryAddressesTable.update({ DeliveryAddressesTable.id eq addressId }) {
                it[DeliveryAddressesTable.title] = title.trim()
                it[DeliveryAddressesTable.addressLine] = addressLine.trim()
                it[DeliveryAddressesTable.entrance] = entrance?.trim()
                it[DeliveryAddressesTable.floor] = floor?.trim()
                it[DeliveryAddressesTable.apartment] = apartment?.trim()
                it[DeliveryAddressesTable.comment] = comment?.trim()
                it[DeliveryAddressesTable.isDefault] = isDefault
                it[DeliveryAddressesTable.updatedAt] = now
            } > 0
        }
    }

    fun deleteAddress(addressId: Long): Boolean {
        return transaction {
            DeliveryAddressesTable.deleteWhere { DeliveryAddressesTable.id eq addressId } > 0
        }
    }

    private fun toAddress(row: ResultRow): DeliveryAddress {
        return DeliveryAddress(
            id = row[DeliveryAddressesTable.id],
            userId = row[DeliveryAddressesTable.userId],
            title = row[DeliveryAddressesTable.title],
            addressLine = row[DeliveryAddressesTable.addressLine],
            entrance = row[DeliveryAddressesTable.entrance],
            floor = row[DeliveryAddressesTable.floor],
            apartment = row[DeliveryAddressesTable.apartment],
            comment = row[DeliveryAddressesTable.comment],
            isDefault = row[DeliveryAddressesTable.isDefault],
            createdAt = row[DeliveryAddressesTable.createdAt],
            updatedAt = row[DeliveryAddressesTable.updatedAt]
        )
    }
}