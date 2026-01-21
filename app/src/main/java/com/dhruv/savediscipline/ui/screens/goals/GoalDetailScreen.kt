package com.dhruv.savediscipline.ui.screens.goals

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dhruv.savediscipline.SaveMoreApp
import com.dhruv.savediscipline.data.model.Goal
import com.dhruv.savediscipline.ui.components.RadialProgressRing
import com.dhruv.savediscipline.ui.theme.IncomeGreen
import com.dhruv.savediscipline.ui.viewmodel.ViewModelFactory
import java.util.Locale

data class Milestone(val label: String, val percentage: Int, val isAchieved: Boolean, val message: String)

fun getMilestones(currentProgress: Float): List<Milestone> {
    val p = (currentProgress * 100).toInt()
    return listOf(
        Milestone("Initiated", 10, p >= 10, "First step taken!"),
        Milestone("Momentum Started", 25, p >= 25, "Gaining speed!"),
        Milestone("Halfway There", 50, p >= 50, "You're on a roll!"),
        Milestone("Final Push", 75, p >= 75, "So close now!"),
        Milestone("Goal Achieved", 100, p >= 100, "Incredible discipline!")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    navController: NavController,
    goalId: Long,
) {
    val app = LocalContext.current.applicationContext as SaveMoreApp
    val viewModel: GoalViewModel = viewModel(factory = app.viewModelFactory)
    val goal by viewModel.getGoalById(goalId).collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(goal?.name ?: "Goal Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Future: Share Achievement */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        goal?.let { g ->
            val progress = if (g.targetAmount > 0) (g.savedAmount / g.targetAmount).toFloat() else 0f
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    RadialProgressRing(
                        progress = progress,
                        size = 220.dp,
                        strokeWidth = 20.dp,
                        subtitle = "Overall Progress"
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "₹${String.format(Locale.US, "%,.0f", g.savedAmount)}",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "of ₹${String.format(Locale.US, "%,.0f", g.targetAmount)} target",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray
                            )
                        }
                    }
                }

                item {
                    MomentumIntelligenceCard(progress)
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Milestones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
                    }
                }

                items(getMilestones(progress)) { milestone ->
                    EnhancedMilestoneItem(milestone)
                }

                if (progress >= 1f && !g.isAchieved) {
                    item {
                        Button(
                            onClick = { 
                                viewModel.archiveGoal(g)
                                navController.popBackStack()
                            },
                            modifier = Modifier.fillMaxWidth().height(64.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen)
                        ) {
                            Text("Archive Completed Goal", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(48.dp)) }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun MomentumIntelligenceCard(progress: Float) {
    val message = when {
        progress >= 1f -> "Goal achieved! Your discipline is remarkable. 🏆"
        progress > 0.85f -> "You're in the final stretch. Keep the focus! ⚡"
        progress > 0.5f -> "Past the halfway mark. Momentum is building! 🔥"
        progress > 0.25f -> "Great start! You're establishing a solid rhythm. 🌱"
        else -> "Every small entry brings you closer to your dream. ✨"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("💡", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Momentum Insights", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun EnhancedMilestoneItem(milestone: Milestone) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (milestone.isAchieved) IncomeGreen.copy(alpha = 0.1f) else Color.LightGray.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = if (milestone.isAchieved) IncomeGreen else Color.LightGray,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                milestone.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (milestone.isAchieved) FontWeight.Bold else FontWeight.Normal,
                color = if (milestone.isAchieved) MaterialTheme.colorScheme.onSurface else Color.Gray
            )
            if (milestone.isAchieved) {
                Text(milestone.message, style = MaterialTheme.typography.labelSmall, color = IncomeGreen)
            }
        }
        Text(
            "${milestone.percentage}%",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (milestone.isAchieved) IncomeGreen else Color.Gray
        )
    }
}
