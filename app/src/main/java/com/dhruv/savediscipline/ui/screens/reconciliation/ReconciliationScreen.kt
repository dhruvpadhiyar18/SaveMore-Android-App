package com.dhruv.savediscipline.ui.screens.reconciliation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dhruv.savediscipline.SaveMoreApp
import com.dhruv.savediscipline.ui.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReconciliationScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as SaveMoreApp
    val viewModel: ReconciliationViewModel = viewModel(factory = app.viewModelFactory)

    var actualBalance by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Adjust Balance") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "What is your actual cash balance?",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = actualBalance,
                onValueChange = { actualBalance = it },
                label = { Text("Actual Balance") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val balance = actualBalance.toDoubleOrNull()
                    if (balance != null) {
                        viewModel.reconcileBalance(balance)
                        navController.popBackStack()
                    }
                }
            ) {
                Text("Reconcile")
            }
        }
    }
}
