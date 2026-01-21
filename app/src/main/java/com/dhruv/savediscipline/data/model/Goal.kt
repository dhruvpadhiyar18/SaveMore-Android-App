package com.dhruv.savediscipline.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// UI/Domain Model for Goals
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "local_user",
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val deadline: Long? = null,
    val isAchieved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
