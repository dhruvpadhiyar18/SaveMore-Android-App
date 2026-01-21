package com.dhruv.savediscipline.ui.screens.reconciliation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType
import com.dhruv.savediscipline.data.repository.TransactionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReconciliationViewModel(private val repository: TransactionRepository) : ViewModel() {

    fun reconcileBalance(actualBalance: Double) {
        viewModelScope.launch {
            val transactions = repository.allTransactions.first()
            val currentBalance = transactions.filter { it.type != TransactionType.ADJUSTMENT }
                .sumOf { if (it.type == TransactionType.INCOME) it.amount else -it.amount }

            val difference = actualBalance - currentBalance

            if (difference != 0.0) {
                val adjustment = Transaction(
                    amount = difference,
                    type = TransactionType.ADJUSTMENT,
                    category = "Reconciliation",
                    paymentMode = "System",
                    timestamp = System.currentTimeMillis(),
                    note = "Balance adjusted to match real-world cash."
                )
                repository.insert(adjustment)
            }
        }
    }
}
