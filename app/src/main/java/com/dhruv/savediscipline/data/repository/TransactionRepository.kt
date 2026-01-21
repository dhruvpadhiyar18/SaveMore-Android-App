package com.dhruv.savediscipline.data.repository

import androidx.room.withTransaction
import com.dhruv.savediscipline.data.local.AppDatabase
import com.dhruv.savediscipline.data.mapper.toEntity
import com.dhruv.savediscipline.data.mapper.toModel
import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TransactionRepository(private val database: AppDatabase) {
    private val transactionDao = database.transactionDao()
    private val goalDao = database.goalDao()

    val allTransactions: Flow<List<Transaction>> =
        transactionDao.getAllTransactions("local_user").map { entities ->
            entities.map { it.toModel() }
        }

    suspend fun getTransactionById(id: Long): Transaction? {
        return withContext(Dispatchers.IO) {
            transactionDao.getTransactionById(id).first()?.toModel()
        }
    }

    suspend fun editTransaction(old: Transaction, new: Transaction) {
        withContext(Dispatchers.IO) {
            database.withTransaction {
                // Revert Old Side Effects
                if (old.goalId != null && old.type == TransactionType.INCOME) {
                    goalDao.updateGoalProgress(old.goalId, -old.amount)
                }

                // Apply New Side Effects
                if (new.goalId != null && new.type == TransactionType.INCOME) {
                    goalDao.updateGoalProgress(new.goalId, new.amount)
                }

                transactionDao.update(new.toEntity())
            }
        }
    }

    suspend fun insert(transaction: Transaction) {
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val entity = transaction.toEntity()
                transactionDao.insert(entity)
                if (entity.goalId != null && entity.type == com.dhruv.savediscipline.data.model.TransactionType.INCOME.name) {
                    goalDao.updateGoalProgress(entity.goalId, entity.amount)
                }
            }
        }
    }

    suspend fun delete(transaction: Transaction) {
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val entity = transaction.toEntity()
                transactionDao.delete(entity)
                if (entity.goalId != null && entity.type == com.dhruv.savediscipline.data.model.TransactionType.INCOME.name) {
                    goalDao.updateGoalProgress(entity.goalId, -entity.amount)
                }
            }
        }
    }

    suspend fun getLastTransaction(): Transaction? {
        return withContext(Dispatchers.IO) {
            transactionDao.getAllTransactions("local_user").first().firstOrNull()?.toModel()
        }
    }
}
