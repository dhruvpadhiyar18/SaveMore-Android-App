package com.dhruv.savediscipline.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// This is the DB-level entity. Only Room and the Repository should see this.
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "local_user",
    val amount: Double,
    val type: String,
    val category: String,
    val paymentMode: String,
    val timestamp: Long,
    val note: String? = null,
    val goalId: Long? = null,
    val isEdited: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
