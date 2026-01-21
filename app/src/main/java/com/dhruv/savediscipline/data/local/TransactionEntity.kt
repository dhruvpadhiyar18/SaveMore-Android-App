package com.dhruv.savediscipline.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dhruv.savediscipline.data.model.TransactionType

// This is the DB-level entity. Only Room and the Repository should see this.
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String, // Added for future multi-user support
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val paymentMode: String,
    val timestamp: Long,
    val note: String? = null,
    val goalId: Long? = null,
    val isEdited: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
