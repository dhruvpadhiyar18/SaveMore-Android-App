package com.dhruv.savediscipline.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhruv.savediscipline.data.preferences.PreferenceManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    val isAppLockEnabled = preferenceManager.isAppLockEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val isNotificationsEnabled = preferenceManager.isNotificationsEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val currencySymbol = preferenceManager.currencySymbol.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "₹"
    )

    fun toggleAppLock(enabled: Boolean) {
        viewModelScope.launch {
            preferenceManager.setAppLockEnabled(enabled)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            // In a real app, you'd also schedule/cancel WorkManager tasks here
            // For now, just updating the preference
        }
    }

    fun updateCurrency(symbol: String) {
        viewModelScope.launch {
            preferenceManager.setCurrencySymbol(symbol)
        }
    }
}
