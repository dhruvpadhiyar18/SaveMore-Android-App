package com.dhruv.savediscipline.ui.screens.transactions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dhruv.savediscipline.SaveMoreApp
import com.dhruv.savediscipline.data.model.TransactionType
import com.dhruv.savediscipline.ui.components.TypeButton
import com.dhruv.savediscipline.ui.theme.ExpenseRed
import com.dhruv.savediscipline.ui.theme.IncomeGreen
import com.dhruv.savediscipline.ui.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    navController: NavController
) {
    val app = LocalContext.current.applicationContext as SaveMoreApp
    val viewModel: TransactionViewModel = viewModel(factory = app.viewModelFactory)

    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategory by remember { mutableStateOf("Food") }
    var customCategory by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("Cash") }

    val expenseCategories = listOf("Food", "Transport", "Shopping", "Bills", "Health", "Entertainment", "Friends", "Family", "Education", "General", "Other")
    val incomeCategories = listOf("Salary", "Gift", "Refund", "Investment", "Business", "Freelance", "General", "Other")

    val categories = if (selectedType == TransactionType.EXPENSE) expenseCategories else incomeCategories

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Log entry", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Type Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(6.dp)
            ) {
                TypeButton(
                    text = "Spending",
                    isSelected = selectedType == TransactionType.EXPENSE,
                    color = ExpenseRed,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedType = TransactionType.EXPENSE }
                )
                TypeButton(
                    text = "Income",
                    isSelected = selectedType == TransactionType.INCOME,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedType = TransactionType.INCOME }
                )
            }

            // Amount Input
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "How much?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Text(
                        "₹",
                        style = MaterialTheme.typography.displayMedium,
                        color = if (selectedType == TransactionType.INCOME) IncomeGreen else ExpenseRed
                    )
                    BasicTextField(
                        value = amount,
                        onValueChange = { newValue ->
                            if (newValue.all { c -> c.isDigit() || c == '.' }) amount = newValue
                        },
                        modifier = Modifier.width(IntrinsicSize.Min).padding(horizontal = 8.dp),
                        textStyle = MaterialTheme.typography.displayLarge.copy(
                            color = if (selectedType == TransactionType.INCOME) IncomeGreen else ExpenseRed,
                            fontWeight = FontWeight.Black
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        cursorBrush = SolidColor(if (selectedType == TransactionType.INCOME) IncomeGreen else ExpenseRed)
                    )
                }
            }

            // Category Selection
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    categories.forEach { category ->
                        CategoryChip(
                            name = category,
                            isSelected = selectedCategory == category,
                            icon = getCategoryIcon(category),
                            onClick = { selectedCategory = category }
                        )
                    }
                }
                AnimatedVisibility(visible = selectedCategory == "Other") {
                    OutlinedTextField(
                        value = customCategory,
                        onValueChange = { customCategory = it },
                        label = { Text("Enter Custom Category") },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            // Note Input
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Add a note...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null) }
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    val finalCategory = if (selectedCategory == "Other") customCategory else selectedCategory
                    if (amt > 0 && finalCategory.isNotBlank()) {
                        viewModel.addTransaction(selectedType, amt, finalCategory, paymentMode, note)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedType == TransactionType.INCOME) IncomeGreen else ExpenseRed
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("Save Transaction", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}


@Composable
fun CategoryChip(name: String, isSelected: Boolean, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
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
        "entertainment" -> Icons.Default.TheaterComedy
        "education" -> Icons.Default.School
        "friends" -> Icons.Default.People
        "family" -> Icons.Default.FamilyRestroom
        "salary" -> Icons.Default.Payments
        "gift" -> Icons.Default.CardGiftcard
        "investment" -> Icons.Default.TrendingUp
        "business" -> Icons.Default.BusinessCenter
        "freelance" -> Icons.Default.Work
        "other" -> Icons.Default.MoreHoriz
        else -> Icons.Default.Category
    }
}
