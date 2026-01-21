package com.dhruv.savediscipline.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dhruv.savediscipline.ui.screens.dashboard.DashboardScreen
import com.dhruv.savediscipline.ui.screens.goals.AddGoalScreen
import com.dhruv.savediscipline.ui.screens.goals.GoalDetailScreen
import com.dhruv.savediscipline.ui.screens.goals.GoalsScreen
import com.dhruv.savediscipline.ui.screens.insights.InsightsScreen
import com.dhruv.savediscipline.ui.screens.reconciliation.ReconciliationScreen
import com.dhruv.savediscipline.ui.screens.settings.SettingsScreen
import com.dhruv.savediscipline.ui.screens.transactions.AddTransactionScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController)
        }
        composable(Screen.AddTransaction.route) {
            AddTransactionScreen(navController)
        }
        composable(Screen.Goals.route) {
            GoalsScreen(navController)
        }
        composable(Screen.AddGoal.route) {
            AddGoalScreen(navController)
        }
        composable(
            route = Screen.GoalDetail.route,
            arguments = listOf(navArgument("goalId") { type = NavType.LongType })
        ) { backStackEntry ->
            val goalId = backStackEntry.arguments?.getLong("goalId") ?: -1L
            GoalDetailScreen(navController, goalId)
        }
        composable(Screen.Insights.route) {
            InsightsScreen(navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController)
        }
        composable(Screen.Reconciliation.route) {
            ReconciliationScreen(navController)
        }
    }
}
