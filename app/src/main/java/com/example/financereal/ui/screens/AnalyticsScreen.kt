package com.example.financereal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.financereal.data.*
import com.example.financereal.data.Category
import com.example.financereal.ui.viewmodel.TransactionViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(navController: NavController, transactionViewModel: TransactionViewModel) {
    val transactions by transactionViewModel.transactions.collectAsState()
    val isLoading by transactionViewModel.isLoading.collectAsState()
    
    val incomeTransactions = transactions.filter { it.type == TransactionType.INCOME }
    val expenseTransactions = transactions.filter { it.type == TransactionType.EXPENSE }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics") }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = false,
                    onClick = { navController.navigate("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Transactions") },
                    label = { Text("Transactions") },
                    selected = false,
                    onClick = { navController.navigate("transactions") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Categories") },
                    label = { Text("Categories") },
                    selected = false,
                    onClick = { navController.navigate("categories") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = false,
                    onClick = { navController.navigate("settings") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (transactions.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No data available")
                        Text(
                            text = "Add some transactions to see analytics",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Expense Categories Pie Chart
                    if (expenseTransactions.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = "Expense Categories",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    // Simple category breakdown instead of chart
                                    val categoryTotals = expenseTransactions
                                        .groupBy { it.category }
                                        .mapValues { (_, transactions) -> transactions.sumOf { it.amount } }
                                        .toList()
                                        .sortedByDescending { it.second }
                                    
                                    categoryTotals.forEach { (category, amount) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(category)
                                            Text(
                                                NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }
                            }
                        }
                    }
                    
                    // Income Categories
                    if (incomeTransactions.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = "Income Categories",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    val incomeCategoryTotals = incomeTransactions
                                        .groupBy { it.category }
                                        .mapValues { (_, transactions) -> transactions.sumOf { it.amount } }
                                        .toList()
                                        .sortedByDescending { it.second }
                                    
                                    incomeCategoryTotals.forEach { (category, amount) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(category)
                                            Text(
                                                NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }
                            }
                        }
                    }
                    
                    // Monthly Summary
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Monthly Summary",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                val monthlyData = transactions
                                    .groupBy { 
                                        val calendar = Calendar.getInstance()
                                        calendar.time = it.date
                                        "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}"
                                    }
                                    .mapValues { (_, transactions) ->
                                        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                                        val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                                        Triple(income, expense, income - expense)
                                    }
                                    .toList()
                                    .sortedByDescending { it.first }
                                
                                monthlyData.take(6).forEach { (month, data) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(month)
                                        Text(
                                            NumberFormat.getCurrencyInstance(Locale.getDefault()).format(data.third),
                                            fontWeight = FontWeight.Medium,
                                            color = if (data.third >= 0) Color.Green else Color.Red
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
