package com.dhruv.savediscipline.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class GoalType {
    FIXED, TIME_BASED, EMERGENCY_FUND, RECURRING
}

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double?, // Null for Emergency Fund (infinite)
    val currentAmount: Double = 0.0,
    val type: GoalType,
    val deadline: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val categoryId: String? = null
)
