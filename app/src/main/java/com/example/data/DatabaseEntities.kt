package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val isOnboarded: Boolean = false,
    val characterName: String = "",
    val gender: String = "" // "Boy" or "Girl"
)

@Entity(tableName = "farm_state")
data class FarmStateEntity(
    @PrimaryKey val email: String,
    val level: Int = 1,
    val xp: Int = 0,
    val health: Int = 100, // Range 0 - 100
    val lastCheckDate: String = "", // Format: "YYYY-MM-DD"
    val isDead: Boolean = false
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val title: String,
    val type: String, // "WATER", "WORKOUT", "CUSTOM"
    val targetProgress: Float, // Target: e.g. 3500 ml of water, 20 mins workout
    val currentProgress: Float = 0f, // Current progress 
    val isCompleted: Boolean = false,
    val dateString: String // Format: "YYYY-MM-DD"
)
