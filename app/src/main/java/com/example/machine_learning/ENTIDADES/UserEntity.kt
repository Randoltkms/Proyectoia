package com.example.machine_learning.ENTIDADES

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true), Index(value = ["userId"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val passwordHash: String,
    val firstName: String?,
    val lastName: String?,
    val userType: String = "client",
    val profilePicturePath: String?, // Cambiar a String
    val createdAt: Date,
    val updatedAt: Date,
    val isActive: Boolean = true
){
    // Necesario para Room cuando usas ByteArray
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UserEntity) return false
        return userId == other.userId
    }

    override fun hashCode(): Int {
        return userId.hashCode()
    }
}