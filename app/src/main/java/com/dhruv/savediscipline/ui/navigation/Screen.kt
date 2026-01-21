package com.dhruv.savediscipline.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object AddTransaction : Screen("add_transaction")
    object Goals : Screen("goals")
    object AddGoal : Screen("add_goal")
    object GoalDetail : Screen("goal_detail/{goalId}") {
        fun createRoute(goalId: Long) = "goal_detail/$goalId"
    }
    object Settings : Screen("settings")
    object Insights : Screen("insights")
    object Reconciliation : Screen("reconciliation")
}
