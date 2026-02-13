package com.example.myproject.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// 1. Bảng Users (usersDTO)
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String, // mapping từ password_hash
    val fullName: String,     // mapping từ full_name
    val email: String,
    val phone: String,
    val role: String,         // ADMIN, USER...
    val createdAt: String     // ISO8601 Format
)

// 2. Bảng Notifications (notificationsDTO)
@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,          // Khóa ngoại trỏ về User
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: String,
    val relatedFlightId: Int
)

// 3. Bảng SystemLogs (systemlogsDTO)
@Entity(tableName = "system_logs")
data class SystemLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val actionType: String,
    val details: String,
    val timestamp: String
)