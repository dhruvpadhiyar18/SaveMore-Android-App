package com.dhruv.savediscipline.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dhruv.savediscipline.data.preferences.PreferenceManager
import com.dhruv.savediscipline.data.repository.GoalRepository
import com.dhruv.savediscipline.data.repository.TransactionRepository
import com.dhruv.savediscipline.ui.screens.dashboard.DashboardViewModel
import com.dhruv.savediscipline.ui.screens.goals.GoalViewModel
import com.dhruv.savediscipline.ui.screens.reconciliation.ReconciliationViewModel
import com.dhruv.savediscipline.ui.screens.settings.SettingsViewModel
import com.dhruv.savediscipline.ui.screens.transactions.EditTransactionViewModel
import com.dhruv.savediscipline.ui.screens.transactions.TransactionViewModel

class ViewModelFactory(
    private val transactionRepository: TransactionRepository,
    private val goalRepository: GoalRepository,
    private val preferenceManager: PreferenceManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(transactionRepository, goalRepository) as T
            }
            modelClass.isAssignableFrom(TransactionViewModel::class.java) -> {
                TransactionViewModel(transactionRepository, goalRepository, preferenceManager) as T
            }
            modelClass.isAssignableFrom(GoalViewModel::class.java) -> {
                GoalViewModel(goalRepository, preferenceManager) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(preferenceManager) as T
            }
            modelClass.isAssignableFrom(EditTransactionViewModel::class.java) -> {
                EditTransactionViewModel(transactionRepository) as T
            }
            modelClass.isAssignableFrom(ReconciliationViewModel::class.java) -> {
                ReconciliationViewModel(transactionRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
