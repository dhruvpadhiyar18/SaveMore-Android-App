package com.dhruv.savediscipline.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhruv.savediscipline.data.model.Goal
import com.dhruv.savediscipline.data.preferences.PreferenceManager
import com.dhruv.savediscipline.data.repository.GoalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GoalViewModel(
    private val goalRepository: GoalRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    val activeGoals: StateFlow<List<Goal>> = goalRepository.getActiveGoals()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val archivedGoals: StateFlow<List<Goal>> = goalRepository.getArchivedGoals()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addGoal(name: String, targetAmount: Double?, deadline: Long? = null) {
        viewModelScope.launch {
            if (name.isNotBlank() && targetAmount != null && targetAmount > 0) {
                val goal = Goal(
                    name = name,
                    targetAmount = targetAmount,
                    deadline = deadline
                )
                goalRepository.insert(goal)
            }
        }
    }

    fun getGoalById(id: Long): StateFlow<Goal?> = flow<Goal?> {
        emit(goalRepository.getGoalById(id))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun archiveGoal(goal: Goal) {
        viewModelScope.launch {
            goalRepository.update(goal.copy(isAchieved = true))
        }
    }
}
