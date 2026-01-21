package com.dhruv.savediscipline.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dhruv.savediscipline.SaveMoreApp
import com.dhruv.savediscipline.data.model.Transaction
import com.dhruv.savediscipline.data.model.TransactionType
import com.dhruv.savediscipline.ui.navigation.Screen
import com.dhruv.savediscipline.ui.theme.*
import com.dhruv.savediscipline.ui.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController
) {
    val app = LocalContext.current.applicationContext as SaveMoreApp
    val viewModel: DashboardViewModel = viewModel(factory = app.viewModelFactory)
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            DashboardTopBar(
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onInsightsClick = { navController.navigate(Screen.Insights.route) }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.AddTransaction.route) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Log Entry", fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    NetBalanceHeader(balance = uiState.netBalance)
                }

                item {
                    BalanceOverviewCard(income = uiState.totalIncome, expense = uiState.totalExpense)
                }

                item {
                    SectionHeader(
                        title = "Active Goals",
                        icon = Icons.Default.Flag,
                        onSeeAll = { navController.navigate(Screen.Goals.route) }
                    )
                }

                if (uiState.activeGoals.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = "No active goals yet.",
                            subMessage = "Setting a goal is the first step to discipline.",
                            icon = Icons.Default.AddCircleOutline
                        )
                    }
                } else {
                    items(uiState.activeGoals.take(3), key = { it.id }) { goal ->
                        EnhancedGoalCard(
                            name = goal.name,
                            progress = if (goal.targetAmount > 0) (goal.savedAmount / goal.targetAmount).toFloat() else 0f,
                            currentAmount = goal.savedAmount,
                            targetAmount = goal.targetAmount,
                            onClick = { navController.navigate(Screen.GoalDetail.createRoute(goal.id)) }
                        )
                    }
                }

                item {
                    SectionHeader(
                        title = "Recent Activity",
                        icon = Icons.Default.History,
                        onSeeAll = { /* Future: Activity Screen */ }
                    )
                }

                if (uiState.recentTransactions.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = "Your ledger is clean.",
                            subMessage = "Start tracking to see your patterns.",
                            icon = Icons.Default.Description
                        )
                    }
                } else {
                    items(uiState.recentTransactions, key = { it.id }) { transaction ->
                        EnhancedTransactionItem(transaction)
                    }
                }
                
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopBar(onSettingsClick: () -> Unit, onInsightsClick: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                "SaveMore",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            )
        },
        navigationIcon = {
            IconButton(onClick = onInsightsClick) {
                Icon(Icons.Default.Insights, contentDescription = "Insights")
            }
        },
        actions = {
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent
        )
    )
}

@Composable
fun NetBalanceHeader(balance: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "NET BALANCE",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.8f)
        )
        Text(
            text = String.format(Locale.US, "₹%,.0f", balance),
            style = MaterialTheme.typography.displayLarge,
            color = Color.White
        )
    }
}

@Composable
fun BalanceOverviewCard(income: Double, expense: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BalanceItem(
                label = "INCOME",
                amount = income,
                color = IncomeGreen,
                icon = Icons.Default.ArrowDownward,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.LightGray.copy(alpha = 0.3f)))
            BalanceItem(
                label = "SPENDING",
                amount = expense,
                color = ExpenseRed,
                icon = Icons.Default.ArrowUpward,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun BalanceItem(label: String, amount: Double, color: Color, icon: ImageVector, modifier: Modifier) {
    val formattedAmount = String.format(Locale.US, "₹%,.0f", amount)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, letterSpacing = 1.sp)
        }
        Text(
            text = formattedAmount,
            style = MaterialTheme.typography.titleLarge,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onSeeAll) {
            Text("See All", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun EnhancedGoalCard(name: String, progress: Float, currentAmount: Double, targetAmount: Double, onClick: () -> Unit) {
    val savedText = String.format(Locale.US, "₹%,.0f saved", currentAmount)
    val targetText = String.format(Locale.US, "of ₹%,.0f", targetAmount)
    
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (progress >= 1f) BorderStroke(2.dp, IncomeGreen.copy(alpha = 0.5f)) else null,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (progress >= 1f) {
                    Text("DONE 🎉", style = MaterialTheme.typography.labelLarge, color = IncomeGreen, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = progress.coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = if (progress >= 1f) IncomeGreen else MaterialTheme.colorScheme.primary,
                trackColor = Color.LightGray.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = savedText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = targetText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EnhancedTransactionItem(transaction: Transaction) {
    val sdf = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateSdf = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    val typePrefix = if (transaction.type == TransactionType.INCOME) "+" else "-"
    val formattedAmount = String.format(Locale.US, "%s ₹%,.0f", typePrefix, transaction.amount)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (transaction.type == TransactionType.INCOME) IncomeGreen.copy(alpha = 0.1f) else ExpenseRed.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            val icon = getCategoryIcon(transaction.category)
            Icon(
                icon,
                contentDescription = null,
                tint = if (transaction.type == TransactionType.INCOME) IncomeGreen else ExpenseRed,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(transaction.category, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text("${dateSdf.format(Date(transaction.timestamp))} • ${sdf.format(Date(transaction.timestamp))}", 
                style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formattedAmount,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (transaction.type == TransactionType.INCOME) IncomeGreen else ExpenseRed
            )
            if (!transaction.note.isNullOrBlank()) {
                Text(transaction.note, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "food" -> Icons.Default.Restaurant
        "transport" -> Icons.Default.DirectionsCar
        "shopping" -> Icons.Default.ShoppingBag
        "bills" -> Icons.Default.ReceiptLong
        "health" -> Icons.Default.MedicalServices
        "salary" -> Icons.Default.Payments
        "gift" -> Icons.Default.CardGiftcard
        "investment" -> Icons.Default.TrendingUp
        else -> Icons.Default.Category
    }
}

@Composable
fun EmptyStateCard(message: String, subMessage: String, icon: ImageVector) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text(subMessage, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}
