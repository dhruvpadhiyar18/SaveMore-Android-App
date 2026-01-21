package com.dhruv.savediscipline.data.repository

import com.dhruv.savediscipline.data.dao.GoalDao
import com.dhruv.savediscipline.data.model.Goal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class GoalRepository(private val goalDao: GoalDao) {

    fun getActiveGoals(): Flow<List<Goal>> = goalDao.getActiveGoals("local_user")

    fun getArchivedGoals(): Flow<List<Goal>> = goalDao.getArchivedGoals("local_user")

    suspend fun getGoalById(id: Long): Goal? {
        return withContext(Dispatchers.IO) {
            goalDao.getGoalById(id).first()
        }
    }

    suspend fun insert(goal: Goal) {
        withContext(Dispatchers.IO) {
            goalDao.insert(goal)
        }
    }

    suspend fun update(goal: Goal) {
        withContext(Dispatchers.IO) {
            goalDao.update(goal)
        }
    }

    suspend fun delete(goal: Goal) {
        withContext(Dispatchers.IO) {
            goalDao.delete(goal)
        }
    }
}
