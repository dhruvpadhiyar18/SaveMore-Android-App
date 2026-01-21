package com.dhruv.savediscipline.data.local.dao

import androidx.room.*
import com.dhruv.savediscipline.data.local.entities.TransactionEntity
import com.dhruv.savediscipline.data.local.entities.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastTransaction(): TransactionEntity?

    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getSumByTypeInRange(type: TransactionType, startTime: Long, endTime: Long): Double?
}
