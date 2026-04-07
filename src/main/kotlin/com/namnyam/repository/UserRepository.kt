package com.namnyam.repository

import com.namnyam.database.tables.UsersTable
import com.namnyam.domain.enums.UserRole
import com.namnyam.domain.model.User
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.time.Instant

class UserRepository {

    fun findById(id: Long): User? {
        return transaction {
            UsersTable
                .selectAll()
                .map(::toUser)
                .singleOrNull { it.id == id }
        }
    }

    fun findByEmail(email: String): User? {
        val normalizedEmail = email.trim().lowercase()

        return transaction {
            UsersTable
                .selectAll()
                .map(::toUser)
                .singleOrNull { it.email == normalizedEmail }
        }
    }

    fun findByPhone(phone: String): User? {
        val normalizedPhone = phone.trim()

        return transaction {
            UsersTable
                .selectAll()
                .map(::toUser)
                .singleOrNull { it.phone == normalizedPhone }
        }
    }

    fun createUser(
        name: String,
        email: String,
        phone: String,
        passwordHash: String,
        role: UserRole
    ): User {
        val normalizedName = name.trim()
        val normalizedEmail = email.trim().lowercase()
        val normalizedPhone = phone.trim()
        val now = Instant.now()

        return transaction {
            val statement = UsersTable.insert {
                it[UsersTable.name] = normalizedName
                it[UsersTable.email] = normalizedEmail
                it[UsersTable.phone] = normalizedPhone
                it[UsersTable.passwordHash] = passwordHash
                it[UsersTable.role] = role.name
                it[UsersTable.isActive] = true
                it[UsersTable.createdAt] = now
                it[UsersTable.updatedAt] = null
            }

            statement.resultedValues
                ?.singleOrNull()
                ?.let(::toUser)
                ?: error("Не удалось создать пользователя")
        }
    }

    private fun toUser(row: ResultRow): User {
        return User(
            id = row[UsersTable.id],
            name = row[UsersTable.name],
            email = row[UsersTable.email],
            phone = row[UsersTable.phone],
            passwordHash = row[UsersTable.passwordHash],
            role = UserRole.valueOf(row[UsersTable.role]),
            isActive = row[UsersTable.isActive],
            createdAt = row[UsersTable.createdAt],
            updatedAt = row[UsersTable.updatedAt]
        )
    }
}