package com.dhruv.savediscipline.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dhruv.savediscipline.data.dao.GoalDao
import com.dhruv.savediscipline.data.dao.TransactionDao
import com.dhruv.savediscipline.data.local.entities.TransactionEntity
import com.dhruv.savediscipline.data.model.Goal

@Database(entities = [TransactionEntity::class, Goal::class], version = 5, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun goalDao(): GoalDao

    companion object {
        const val DATABASE_NAME = "save_more_db"
    }
}
