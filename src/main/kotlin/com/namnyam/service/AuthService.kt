package com.namnyam.service

import com.namnyam.domain.dto.LoginRequest
import com.namnyam.domain.dto.RegisterRequest
import com.namnyam.domain.enums.UserRole
import com.namnyam.domain.model.User
import com.namnyam.repository.UserRepository
import com.namnyam.utils.PasswordHasher

class AuthService(
    private val userRepository: UserRepository = UserRepository()
) {

    fun findById(id: Long): User? {
        return userRepository.findById(id)
    }

    fun register(request: RegisterRequest): User {
        val name = request.name.trim()
        val email = request.email.trim().lowercase()
        val phone = request.phone.trim()
        val password = request.password.trim()

        require(name.isNotBlank()) { "Имя не должно быть пустым" }
        require(email.isNotBlank()) { "Email не должен быть пустым" }
        require("@" in email) { "Некорректный email" }
        require(phone.isNotBlank()) { "Телефон не должен быть пустым" }
        require(password.length >= 6) { "Пароль должен содержать минимум 6 символов" }

        val role = parseRole(request.role)

        check(role != UserRole.ADMIN) { "Регистрация с ролью ADMIN запрещена" }
        check(userRepository.findByEmail(email) == null) { "Пользователь с таким email уже существует" }
        check(userRepository.findByPhone(phone) == null) { "Пользователь с таким телефоном уже существует" }

        val passwordHash = PasswordHasher.hash(password)

        return userRepository.createUser(
            name = name,
            email = email,
            phone = phone,
            passwordHash = passwordHash,
            role = role
        )
    }

    fun login(request: LoginRequest): User {
        val email = request.email.trim().lowercase()
        val password = request.password.trim()

        require(email.isNotBlank()) { "Email не должен быть пустым" }
        require(password.isNotBlank()) { "Пароль не должен быть пустым" }

        val user = userRepository.findByEmail(email)
            ?: throw SecurityException("Неверный email или пароль")

        check(user.isActive) { "Пользователь деактивирован" }

        val isPasswordValid = PasswordHasher.verify(password, user.passwordHash)
        if (!isPasswordValid) {
            throw SecurityException("Неверный email или пароль")
        }

        return user
    }

    private fun parseRole(role: String): UserRole {
        return try {
            UserRole.valueOf(role.trim().uppercase())
        } catch (_: Exception) {
            throw IllegalArgumentException("Некорректная роль пользователя")
        }
    }
}