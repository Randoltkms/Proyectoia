package com.example.machine_learning.DATABASE

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.machine_learning.DAO.UserDao
import com.example.machine_learning.ENTIDADES.UserEntity
import com.example.machine_learning.UTILS.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.util.Date
import java.util.UUID

@Database(entities = [UserEntity::class], version = 5, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                // Crear administrador por defecto
                runBlocking(Dispatchers.IO) {
                    val userDao = instance.userDao()
                    val adminCount = userDao.countUserByEmail("admin@example.com")
                    if (adminCount == 0) {
                        val admin = UserEntity(
                            userId = UUID.randomUUID().toString(),
                            email = "admin@example.com",
                            passwordHash = SecurityUtils.hashPassword("Admin123"),
                            firstName = "Admin",
                            lastName = "User",
                            userType = "admin",
                            profilePicturePath = null, // Actualizado a profilePicturePath
                            createdAt = Date(),
                            updatedAt = Date(),
                            isActive = true
                        )
                        userDao.insertUser(admin)
                    }
                }

                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}