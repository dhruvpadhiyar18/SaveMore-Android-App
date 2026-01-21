package com.dhruv.savediscipline.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhruv.savediscipline.data.model.Goal
import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType
import com.dhruv.savediscipline.data.repository.GoalRepository
import com.dhruv.savediscipline.data.repository.TransactionRepository
import kotlinx.coroutines.flow.*

class DashboardViewModel(
    transactionRepository: TransactionRepository,
    goalRepository: GoalRepository,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.allTransactions,
        goalRepository.getActiveGoals(),
    ) { transactions, goals ->
        val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        
        DashboardUiState(
            recentTransactions = transactions.take(10),
            activeGoals = goals,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netBalance = totalIncome - totalExpense
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )
}

data class DashboardUiState(
    val recentTransactions: List<Transaction> = emptyList(),
    val activeGoals: List<Goal> = emptyList(),
    val netBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0
)
