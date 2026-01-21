package com.dhruv.savediscipline.ui.screens.transactions

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType
import com.dhruv.savediscipline.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class EditTransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    var originalTransaction: Transaction? by mutableStateOf(null)
        private set

    // Staged UI State
    var amount by mutableStateOf("")
    var type by mutableStateOf(TransactionType.EXPENSE)
    var category by mutableStateOf("")
    var date by mutableStateOf(System.currentTimeMillis())
    var note by mutableStateOf("")

    private var undoBuffer: Pair<Transaction, Transaction>? = null

    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            repository.getTransactionById(id)?.let {
                originalTransaction = it
                amount = it.amount.toString()
                type = it.type
                category = it.category
                date = it.timestamp
                note = it.note ?: ""
            }
        }
    }

    fun onAmountChange(value: String) {
        if (value.all { it.isDigit() || it == '.' }) {
            amount = value
        }
    }

    fun isInputValid(): Boolean {
        val amt = amount.toDoubleOrNull() ?: 0.0
        return amt > 0.0 && category.isNotBlank() && date <= System.currentTimeMillis()
    }

    fun saveChanges(onSuccess: () -> Unit) {
        val old = originalTransaction ?: return
        val amt = amount.toDoubleOrNull() ?: return

        val updated = old.copy(
            amount = amt,
            type = type,
            category = category,
            timestamp = date,
            note = note.takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            repository.editTransaction(old, updated)
            undoBuffer = old to updated
            onSuccess()
        }
    }

    fun undoLastEdit(onComplete: () -> Unit) {
        val (old, updated) = undoBuffer ?: return
        viewModelScope.launch {
            repository.editTransaction(updated, old)
            undoBuffer = null
            onComplete()
        }
    }
}
