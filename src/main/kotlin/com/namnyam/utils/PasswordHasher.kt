package com.namnyam.utils

import java.nio.charset.StandardCharsets
import java.security.MessageDigest

object PasswordHasher {

    private const val SALT = "namnyam_course_project_salt"

    fun hash(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest((SALT + password).toByteArray(StandardCharsets.UTF_8))

        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(password: String, hashedPassword: String): Boolean {
        return hash(password) == hashedPassword
    }
}