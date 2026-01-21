package com.dhruv.savediscipline

import android.app.Application
import androidx.room.Room
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.dhruv.savediscipline.data.local.AppDatabase
import com.dhruv.savediscipline.data.preferences.PreferenceManager
import com.dhruv.savediscipline.data.repository.GoalRepository
import com.dhruv.savediscipline.data.repository.TransactionRepository
import com.dhruv.savediscipline.ui.viewmodel.ViewModelFactory
import com.dhruv.savediscipline.worker.DailyReminderWorker
import java.util.concurrent.TimeUnit

class SaveMoreApp : Application() {

    private val database by lazy {
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration()
        .build()
    }

    val transactionRepository by lazy { TransactionRepository(database) }
    val goalRepository by lazy { GoalRepository(database.goalDao()) }
    val preferenceManager by lazy { PreferenceManager(this) }
    
    val viewModelFactory: ViewModelFactory by lazy {
        ViewModelFactory(transactionRepository, goalRepository, preferenceManager)
    }

    override fun onCreate() {
        super.onCreate()
        // We now call this after getting permission in MainActivity
    }

    fun scheduleHourlyReminder() {
        val workRequest = PeriodicWorkRequestBuilder<DailyReminderWorker>(
            1, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "hourly_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
