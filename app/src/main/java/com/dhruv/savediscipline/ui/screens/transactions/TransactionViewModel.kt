package com.dhruv.savediscipline.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType
import com.dhruv.savediscipline.data.preferences.PreferenceManager
import com.dhruv.savediscipline.data.repository.GoalRepository
import com.dhruv.savediscipline.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val transactionRepository: TransactionRepository,
    private val goalRepository: GoalRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    fun addTransaction(
        type: TransactionType,
        amount: Double,
        category: String,
        paymentMode: String,
        note: String?,
        timestamp: Long = System.currentTimeMillis(),
        linkedGoalId: Long? = null
    ) {
        viewModelScope.launch {
            val transaction = Transaction(
                type = type,
                amount = amount,
                category = category,
                paymentMode = paymentMode,
                note = note,
                timestamp = timestamp,
                goalId = linkedGoalId
            )
            transactionRepository.insert(transaction)
            preferenceManager.incrementStreak()
        }
    }
}
