package com.dhruv.savediscipline.data.dao

import androidx.room.*
import com.dhruv.savediscipline.data.model.Goal
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: Goal)

    @Update
    suspend fun update(goal: Goal)

    @Delete
    suspend fun delete(goal: Goal)

    @Query("SELECT * FROM goals WHERE id = :id")
    fun getGoalById(id: Long): Flow<Goal?>

    @Query("SELECT * FROM goals WHERE userId = :userId AND isAchieved = 0 ORDER BY createdAt DESC")
    fun getActiveGoals(userId: String): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND isAchieved = 1 ORDER BY createdAt DESC")
    fun getArchivedGoals(userId: String): Flow<List<Goal>>

    @Query("UPDATE goals SET savedAmount = savedAmount + :amount WHERE id = :id")
    suspend fun updateGoalProgress(id: Long, amount: Double)
}
