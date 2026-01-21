package com.dhruv.savediscipline.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferenceManager(private val context: Context) {

    companion object {
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DAILY_REMINDER_TIME = longPreferencesKey("daily_reminder_time")
        val DISCIPLINE_SCORE = intPreferencesKey("discipline_score")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val LAST_LOG_DATE = longPreferencesKey("last_log_date")
    }

    val currencySymbol: Flow<String> = context.dataStore.data.map { it[CURRENCY_SYMBOL] ?: "₹" }
    val isAppLockEnabled: Flow<Boolean> = context.dataStore.data.map { it[APP_LOCK_ENABLED] ?: false }
    val isNotificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATIONS_ENABLED] ?: true }
    val disciplineScore: Flow<Int> = context.dataStore.data.map { it[DISCIPLINE_SCORE] ?: 100 }
    val streakCount: Flow<Int> = context.dataStore.data.map { it[STREAK_COUNT] ?: 0 }

    suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit { it[CURRENCY_SYMBOL] = symbol }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[APP_LOCK_ENABLED] = enabled }
    }

    suspend fun updateDisciplineScore(score: Int) {
        context.dataStore.edit { it[DISCIPLINE_SCORE] = score }
    }

    suspend fun incrementStreak() {
        context.dataStore.edit { 
            val current = it[STREAK_COUNT] ?: 0
            it[STREAK_COUNT] = current + 1
            it[LAST_LOG_DATE] = System.currentTimeMillis()
        }
    }
}
