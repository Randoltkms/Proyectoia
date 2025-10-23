package com.example.machine_learning.UTILS

import android.util.Base64
import java.security.MessageDigest

object SecurityUtils {
    fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return Base64.encodeToString(digest, Base64.DEFAULT)
    }

    fun verifyPassword(inputPassword: String, hashedPassword: String): Boolean {
        val inputHash = hashPassword(inputPassword)
        return inputHash == hashedPassword
    }
}