package com.dhruv.savediscipline.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dhruv.savediscipline.SaveMoreApp
import com.dhruv.savediscipline.data.model.TransactionType
import com.dhruv.savediscipline.ui.components.TypeButton
import com.dhruv.savediscipline.ui.theme.ExpenseRed
import com.dhruv.savediscipline.ui.theme.IncomeGreen
import com.dhruv.savediscipline.ui.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionSheet(
    transactionId: Long,
    onDismiss: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val app = LocalContext.current.applicationContext as SaveMoreApp
    val viewModel: EditTransactionViewModel = viewModel(factory = app.viewModelFactory)

    LaunchedEffect(transactionId) {
        viewModel.loadTransaction(transactionId)
    }

    val dateSdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    if (viewModel.originalTransaction == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Edit Transaction",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Type Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp)
            ) {
                TypeButton(
                    text = "Spending",
                    isSelected = viewModel.type == TransactionType.EXPENSE,
                    color = ExpenseRed,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.type = TransactionType.EXPENSE }
                )
                TypeButton(
                    text = "Income",
                    isSelected = viewModel.type == TransactionType.INCOME,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.type = TransactionType.INCOME }
                )
            }

            // Amount
            OutlinedTextField(
                value = viewModel.amount,
                onValueChange = { viewModel.onAmountChange(it) },
                label = { Text("Amount") },
                prefix = { Text("₹ ") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )

            // Category
            OutlinedTextField(
                value = viewModel.category,
                onValueChange = { viewModel.category = it },
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) }
            )

            // Date (Static display for now, in production use DatePicker)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                onClick = { /* Future: Show DatePicker */ }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = dateSdf.format(Date(viewModel.date)),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Note
            OutlinedTextField(
                value = viewModel.note,
                onValueChange = { viewModel.note = it },
                label = { Text("Note (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null) }
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        viewModel.saveChanges {
                            onSaveSuccess()
                            onDismiss()
                        }
                    },
                    enabled = viewModel.isInputValid(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewModel.type == TransactionType.INCOME) IncomeGreen else ExpenseRed
                    )
                ) {
                    Text("Update", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
