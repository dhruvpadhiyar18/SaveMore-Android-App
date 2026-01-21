package com.dhruv.savediscipline.data.model

// This is the App-level model. The UI and ViewModels should ONLY use this.
data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val paymentMode: String,
    val timestamp: Long,
    val note: String? = null,
    val goalId: Long? = null,
    val isEdited: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class TransactionType {
    INCOME, EXPENSE, ADJUSTMENT
}
