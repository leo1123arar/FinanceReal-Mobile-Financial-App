package com.example.financereal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.financereal.data.Transaction
import com.example.financereal.data.TransactionType
import com.example.financereal.data.SavingGoalPeriod
import com.example.financereal.ui.viewmodel.TransactionViewModel
import com.example.financereal.ui.theme.LanguageManager
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(navController: NavController, transactionViewModel: TransactionViewModel) {
    val transactions by transactionViewModel.transactions.collectAsState()
    val isLoading by transactionViewModel.isLoading.collectAsState()
    val savingGoal by transactionViewModel.savingGoal.collectAsState()
    val isLoadingSavingGoal by transactionViewModel.isLoadingSavingGoal.collectAsState()
    val spendingBudget by transactionViewModel.spendingBudget.collectAsState()
    val isLoadingSpendingBudget by transactionViewModel.isLoadingSpendingBudget.collectAsState()
    
    var selectedPeriod by remember { mutableStateOf("Monthly") }
    var tempSavingGoal by remember { mutableStateOf(0.0) }
    var tempSavingGoalPeriod by remember { mutableStateOf("Monthly") }
    var tempSpendingBudget by remember { mutableStateOf(0.0) }
    var tempSpendingBudgetPeriod by remember { mutableStateOf("MONTHLY") }
    
    val currencyFormat = remember { 
        NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply {
            currency = java.util.Currency.getInstance("THB")
        }
    }
    
    // Load saving goal when component mounts
    LaunchedEffect(Unit) {
        transactionViewModel.loadSavingGoal()
        transactionViewModel.loadSpendingBudget()
    }
    
    // Update temp values when saving goal loads
    LaunchedEffect(savingGoal) {
        savingGoal?.let { goal ->
            tempSavingGoal = goal.amount
            tempSavingGoalPeriod = goal.period.name.lowercase().replaceFirstChar { it.uppercase() }
        }
    }
    
    // Update temp values when spending budget loads
    LaunchedEffect(spendingBudget) {
        spendingBudget?.let { budgetData ->
            tempSpendingBudget = budgetData.first
            tempSpendingBudgetPeriod = budgetData.second
        }
    }
    
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LanguageManager.getLocalizedString("reports")) }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = LanguageManager.getLocalizedString("dashboard")) },
                    label = { Text(LanguageManager.getLocalizedString("dashboard")) },
                    selected = false,
                    onClick = { navController.navigate("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = LanguageManager.getLocalizedString("transactions")) },
                    label = { Text(LanguageManager.getLocalizedString("transactions")) },
                    selected = false,
                    onClick = { navController.navigate("transactions") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = LanguageManager.getLocalizedString("reports")) },
                    label = { Text(LanguageManager.getLocalizedString("reports")) },
                    selected = true,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = LanguageManager.getLocalizedString("settings")) },
                    label = { Text(LanguageManager.getLocalizedString("settings")) },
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Saving Goal Section
                SavingGoalSection(
                    savingGoal = tempSavingGoal,
                    savingGoalPeriod = tempSavingGoalPeriod,
                    onSavingGoalChange = { tempSavingGoal = it },
                    onSavingGoalPeriodChange = { tempSavingGoalPeriod = it },
                    onSaveGoal = {
                        val period = when (tempSavingGoalPeriod) {
                            "Daily" -> SavingGoalPeriod.DAILY
                            "Weekly" -> SavingGoalPeriod.WEEKLY
                            "Monthly" -> SavingGoalPeriod.MONTHLY
                            "Yearly" -> SavingGoalPeriod.YEARLY
                            else -> SavingGoalPeriod.MONTHLY
                        }
                        transactionViewModel.saveSavingGoal(tempSavingGoal, period)
                    },
                    isLoading = isLoadingSavingGoal
                )
                
                // Spending Budget Section
                SpendingBudgetSection(
                    spendingBudget = Pair(tempSpendingBudget, tempSpendingBudgetPeriod),
                    onSpendingBudgetChange = { amount ->
                        tempSpendingBudget = amount
                    },
                    onSpendingBudgetPeriodChange = { period ->
                        tempSpendingBudgetPeriod = period
                    },
                    onSaveBudget = {
                        transactionViewModel.saveSpendingBudget(tempSpendingBudget, tempSpendingBudgetPeriod)
                    },
                    isLoading = isLoadingSpendingBudget
                )
                
                // Period Selection
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = LanguageManager.getLocalizedString("report_period"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                onClick = { selectedPeriod = "Monthly" },
                                label = { Text(LanguageManager.getLocalizedString("monthly")) },
                                selected = selectedPeriod == "Monthly"
                            )
                            FilterChip(
                                onClick = { selectedPeriod = "Yearly" },
                                label = { Text(LanguageManager.getLocalizedString("yearly")) },
                                selected = selectedPeriod == "Yearly"
                            )
                        }
                    }
                }
                
                // Transaction Graphs
                TransactionGraphsSection(
                    transactions = transactions,
                    period = selectedPeriod,
                    savingGoal = savingGoal?.amount ?: 0.0,
                    savingGoalPeriod = savingGoal?.period?.name ?: "MONTHLY",
                    spendingBudget = Pair(tempSpendingBudget, tempSpendingBudgetPeriod),
                    currencyFormat = currencyFormat
                )
                
                // Financial Analysis & Advice
                FinancialAdviceSection(
                    transactions = transactions,
                    savingGoal = savingGoal?.amount ?: 0.0,
                    savingGoalPeriod = savingGoal?.period?.name ?: "MONTHLY",
                    spendingBudget = Pair(tempSpendingBudget, tempSpendingBudgetPeriod),
                    transactionViewModel = transactionViewModel,
                    period = if (selectedPeriod == "Yearly") "Yearly" else "Monthly"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingGoalSection(
    savingGoal: Double,
    savingGoalPeriod: String,
    onSavingGoalChange: (Double) -> Unit,
    onSavingGoalPeriodChange: (String) -> Unit,
    onSaveGoal: () -> Unit,
    isLoading: Boolean
) {
    var isExpanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header - clickable to expand/collapse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageManager.getLocalizedString("saving_goal"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand"
                )
            }
            
            // Content - only show when expanded
            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Goal Period Selection
                Text(
                    text = LanguageManager.getLocalizedString("goal_period"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        onClick = { onSavingGoalPeriodChange("Daily") },
                        label = { Text(LanguageManager.getLocalizedString("daily")) },
                        selected = savingGoalPeriod == "Daily"
                    )
                    FilterChip(
                        onClick = { onSavingGoalPeriodChange("Weekly") },
                        label = { Text(LanguageManager.getLocalizedString("weekly")) },
                        selected = savingGoalPeriod == "Weekly"
                    )
                    FilterChip(
                        onClick = { onSavingGoalPeriodChange("Monthly") },
                        label = { Text(LanguageManager.getLocalizedString("monthly")) },
                        selected = savingGoalPeriod == "Monthly"
                    )
                    FilterChip(
                        onClick = { onSavingGoalPeriodChange("Yearly") },
                        label = { Text(LanguageManager.getLocalizedString("yearly")) },
                        selected = savingGoalPeriod == "Yearly"
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Goal Amount
                OutlinedTextField(
                    value = if (savingGoal > 0) savingGoal.toString() else "",
                    onValueChange = { 
                        val value = it.toDoubleOrNull() ?: 0.0
                        onSavingGoalChange(value)
                    },
                     label = { Text("${LanguageManager.getLocalizedString(savingGoalPeriod.lowercase())} ${LanguageManager.getLocalizedString("saving_goal")}") },
                     prefix = { Text("฿") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Save Button
                Button(
                    onClick = onSaveGoal,
                    enabled = savingGoal > 0 && !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Add, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(LanguageManager.getLocalizedString("save_goal"))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendingBudgetSection(
    spendingBudget: Pair<Double, String>?,
    onSpendingBudgetChange: (Double) -> Unit,
    onSpendingBudgetPeriodChange: (String) -> Unit,
    onSaveBudget: () -> Unit,
    isLoading: Boolean
) {
    var isExpanded by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header - clickable to expand/collapse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageManager.getLocalizedString("spending_budget"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand"
                )
            }
            
            // Content - only show when expanded
            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Budget Period Selection
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = when (spendingBudget?.second) {
                            "WEEKLY" -> LanguageManager.getLocalizedString("budget_period_weekly")
                            "MONTHLY" -> LanguageManager.getLocalizedString("budget_period_monthly")
                            "QUARTERLY" -> LanguageManager.getLocalizedString("budget_period_quarterly")
                            "YEARLY" -> LanguageManager.getLocalizedString("budget_period_yearly")
                            else -> LanguageManager.getLocalizedString("budget_period_monthly")
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(LanguageManager.getLocalizedString("budget_period")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(LanguageManager.getLocalizedString("budget_period_weekly")) },
                            onClick = {
                                onSpendingBudgetPeriodChange("WEEKLY")
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(LanguageManager.getLocalizedString("budget_period_monthly")) },
                            onClick = {
                                onSpendingBudgetPeriodChange("MONTHLY")
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(LanguageManager.getLocalizedString("budget_period_quarterly")) },
                            onClick = {
                                onSpendingBudgetPeriodChange("QUARTERLY")
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(LanguageManager.getLocalizedString("budget_period_yearly")) },
                            onClick = {
                                onSpendingBudgetPeriodChange("YEARLY")
                                expanded = false
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Budget Amount
                OutlinedTextField(
                    value = if ((spendingBudget?.first ?: 0.0) > 0) (spendingBudget?.first ?: 0.0).toString() else "",
                    onValueChange = { 
                        val value = it.toDoubleOrNull() ?: 0.0
                        onSpendingBudgetChange(value)
                    },
                    label = { Text(LanguageManager.getLocalizedString("set_spending_budget")) },
                    prefix = { Text("฿") },
                    placeholder = { Text("0 to disable budget tracking") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Save Button
                Button(
                    onClick = onSaveBudget,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Add, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(LanguageManager.getLocalizedString("save_budget"))
                }
            }
        }
    }
}

@Composable
fun TransactionGraphsSection(
    transactions: List<Transaction>,
    period: String,
    savingGoal: Double,
    savingGoalPeriod: String,
    spendingBudget: Pair<Double, String>,
    currencyFormat: NumberFormat
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${LanguageManager.getLocalizedString(period.lowercase())} ${LanguageManager.getLocalizedString("transaction_analysis")}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (period == "Monthly") {
                MonthlyColumnChart(transactions, savingGoal, savingGoalPeriod, spendingBudget, currencyFormat)
            } else {
                YearlyColumnChart(transactions, savingGoal, savingGoalPeriod, spendingBudget, currencyFormat)
            }
        }
    }
}

@Composable
fun MonthlyColumnChart(
    transactions: List<Transaction>, 
    savingGoal: Double, 
    savingGoalPeriod: String,
    spendingBudget: Pair<Double, String>,
    currencyFormat: NumberFormat
) {
    var showBudgetDetailsDialog by remember { mutableStateOf(false) }
    var showGoalDetailsDialog by remember { mutableStateOf(false) }
    var showIncomeChangeDialog by remember { mutableStateOf(false) }
    var showExpenseChangeDialog by remember { mutableStateOf(false) }
    var showNetChangeDialog by remember { mutableStateOf(false) }
    
    val calendar = Calendar.getInstance()
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)
    
    // Get transactions for current month
    val monthlyTransactions = transactions.filter { transaction ->
        val transactionCalendar = Calendar.getInstance()
        transactionCalendar.time = transaction.date
        transactionCalendar.get(Calendar.MONTH) == currentMonth && 
        transactionCalendar.get(Calendar.YEAR) == currentYear
    }
    
    val totalIncome = monthlyTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = monthlyTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val netAmount = totalIncome - totalExpense
    
    // Calculate monthly saving goal based on period
    val monthlySavingGoal = when (savingGoalPeriod) {
        "DAILY" -> savingGoal * 30
        "WEEKLY" -> savingGoal * 4
        "MONTHLY" -> savingGoal
        "YEARLY" -> savingGoal / 12
        else -> savingGoal
    }
    
    // Calculate monthly spending budget based on period
    val monthlySpendingBudget = when (spendingBudget.second) {
        "WEEKLY" -> spendingBudget.first * 4 // Weekly budget * 4 weeks per month
        "MONTHLY" -> spendingBudget.first
        "QUARTERLY" -> spendingBudget.first / 3 // Quarterly budget / 3 months per quarter
        "YEARLY" -> spendingBudget.first / 12
        else -> spendingBudget.first
    }
    
    // Calculate spending budget utilization
    val budgetUtilization = if (monthlySpendingBudget > 0) (totalExpense / monthlySpendingBudget * 100).coerceAtMost(100.0) else 0.0
    val budgetRemaining = if (monthlySpendingBudget > 0) (monthlySpendingBudget - totalExpense).coerceAtLeast(0.0) else 0.0
    val budgetOverspent = if (monthlySpendingBudget > 0 && totalExpense > monthlySpendingBudget) totalExpense - monthlySpendingBudget else 0.0
    
    // Calculate goal difference percentage
    val goalDifference = if (monthlySavingGoal > 0) ((netAmount - monthlySavingGoal) / monthlySavingGoal * 100).toInt() else 0
    
    // Get previous month for comparison
    val prevMonthCalendar = Calendar.getInstance().apply {
        set(Calendar.MONTH, currentMonth - 1)
        set(Calendar.YEAR, currentYear)
    }
    
    val prevMonthTransactions = transactions.filter { transaction ->
        val transactionCalendar = Calendar.getInstance()
        transactionCalendar.time = transaction.date
        transactionCalendar.get(Calendar.MONTH) == prevMonthCalendar.get(Calendar.MONTH) && 
        transactionCalendar.get(Calendar.YEAR) == prevMonthCalendar.get(Calendar.YEAR)
    }
    
    val prevMonthIncome = prevMonthTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val prevMonthExpense = prevMonthTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val prevMonthNet = prevMonthIncome - prevMonthExpense
    
    // Calculate percentage changes
    val incomeChange = if (prevMonthIncome > 0) ((totalIncome - prevMonthIncome) / prevMonthIncome * 100) else 0.0
    val expenseChange = if (prevMonthExpense > 0) ((totalExpense - prevMonthExpense) / prevMonthExpense * 100) else 0.0
    val netChange = if (prevMonthNet != 0.0) ((netAmount - prevMonthNet) / prevMonthNet * 100) else 0.0
    
    Column {
        Text(
            text = LanguageManager.getLocalizedString("current_month_vs_previous_month"),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = LanguageManager.getLocalizedString("tap_percentages_for_details"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        // Column Chart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            // Income Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height((totalIncome / maxOf(totalIncome, totalExpense, monthlySavingGoal) * 200).dp)
                        .background(
                            Color.Green.copy(alpha = 0.7f),
                            RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = LanguageManager.getLocalizedString("income"),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = currencyFormat.format(totalIncome),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${if (incomeChange >= 0) "+" else ""}${incomeChange.toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (incomeChange >= 0) Color.Green else Color.Red,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showIncomeChangeDialog = true }
                )
            }
            
            // Expense Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height((totalExpense / maxOf(totalIncome, totalExpense, monthlySavingGoal) * 200).dp)
                        .background(
                            Color.Red.copy(alpha = 0.7f),
                            RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = LanguageManager.getLocalizedString("expenses"),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = currencyFormat.format(totalExpense),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${if (expenseChange >= 0) "+" else ""}${expenseChange.toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (expenseChange >= 0) Color.Red else Color.Green,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showExpenseChangeDialog = true }
                )
            }
            
            // Net Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height((abs(netAmount) / maxOf(totalIncome, totalExpense, monthlySavingGoal) * 200).dp)
                        .background(
                            if (netAmount >= 0) Color.Blue.copy(alpha = 0.7f) else Color(0xFFFF9800).copy(alpha = 0.7f),
                            RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = LanguageManager.getLocalizedString("net"),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = currencyFormat.format(netAmount),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${if (netChange >= 0) "+" else ""}${netChange.toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (netChange >= 0) Color.Green else Color.Red,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showNetChangeDialog = true }
                )
            }
            
            // Goal Column (if set)
            if (savingGoal > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height((monthlySavingGoal / maxOf(totalIncome, totalExpense, monthlySavingGoal) * 200).dp)
                            .background(
                                Color(0xFF9C27B0).copy(alpha = 0.7f),
                                RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = LanguageManager.getLocalizedString("goal"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currencyFormat.format(monthlySavingGoal),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "${if (goalDifference >= 0) "+" else ""}${goalDifference}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (goalDifference >= 0) Color.Green else Color.Red,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { 
                            // Show goal details dialog
                            showGoalDetailsDialog = true
                        }
                    )
                }
            }
            
            // Spending Budget Column (if set)
            if (spendingBudget.first > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height((monthlySpendingBudget / maxOf(totalIncome, totalExpense, monthlySavingGoal, monthlySpendingBudget) * 200).dp)
                            .background(
                                Color(0xFF607D8B).copy(alpha = 0.7f),
                                RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = LanguageManager.getLocalizedString("budget"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currencyFormat.format(monthlySpendingBudget),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "${budgetUtilization.toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (budgetUtilization >= 100) Color.Red else Color(0xFF607D8B),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { 
                            // Show budget details dialog
                            showBudgetDetailsDialog = true
                        }
                    )
                }
            }
        }
    }
    
    // Budget Details Dialog
    if (showBudgetDetailsDialog) {
        AlertDialog(
            onDismissRequest = { showBudgetDetailsDialog = false },
            title = { Text("Spending Budget Details") },
            text = {
                Column {
                    Text("Budget: ${currencyFormat.format(monthlySpendingBudget)}")
                    Text("Spent: ${currencyFormat.format(totalExpense)}")
                    Text("Remaining: ${currencyFormat.format(budgetRemaining)}")
                    if (budgetOverspent > 0) {
                        Text("Overspent: ${currencyFormat.format(budgetOverspent)}", color = Color.Red)
                        Text("Overspent by: ${(budgetOverspent / monthlySpendingBudget * 100).toInt()}%", color = Color.Red)
                    }
                    Text("Utilization: ${budgetUtilization.toInt()}%")
                    if (budgetUtilization >= 100) {
                        Text("⚠️ You've exceeded your budget!", color = Color.Red, fontWeight = FontWeight.Bold)
                    } else {
                        Text("✅ You're within your budget", color = Color.Green, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBudgetDetailsDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Goal Details Dialog
    if (showGoalDetailsDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDetailsDialog = false },
            title = { Text("Goal Details") },
            text = {
                Column {
                    Text("Goal: ${currencyFormat.format(monthlySavingGoal)}")
                    Text("Net Amount: ${currencyFormat.format(netAmount)}")
                    Text("Difference: ${if (goalDifference >= 0) "+" else ""}${goalDifference}%")
                    if (netAmount >= monthlySavingGoal) {
                        Text("✅ Goal Achieved!", color = Color.Green)
                    } else {
                        val remaining = monthlySavingGoal - netAmount
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color(0xFFFF9800))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGoalDetailsDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Income Change Dialog
    if (showIncomeChangeDialog) {
        AlertDialog(
            onDismissRequest = { showIncomeChangeDialog = false },
            title = { Text("Income Change Details") },
            text = {
                Column {
                    Text("Current Month Income: ${currencyFormat.format(totalIncome)}")
                    Text("Previous Month Income: ${currencyFormat.format(prevMonthIncome)}")
                    Text("Difference: ${currencyFormat.format(totalIncome - prevMonthIncome)}")
                    Text("Change: ${if (incomeChange >= 0) "+" else ""}${incomeChange.toInt()}%")
                    if (incomeChange > 0) {
                        Text("📈 Income increased compared to last month", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else if (incomeChange < 0) {
                        Text("📉 Income decreased compared to last month", color = Color.Red, fontWeight = FontWeight.Bold)
                    } else {
                        Text("➡️ Income remained the same", color = Color(0xFFFF9800), fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIncomeChangeDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Expense Change Dialog
    if (showExpenseChangeDialog) {
        AlertDialog(
            onDismissRequest = { showExpenseChangeDialog = false },
            title = { Text("Expense Change Details") },
            text = {
                Column {
                    Text("Current Month Expense: ${currencyFormat.format(totalExpense)}")
                    Text("Previous Month Expense: ${currencyFormat.format(prevMonthExpense)}")
                    Text("Difference: ${currencyFormat.format(totalExpense - prevMonthExpense)}")
                    Text("Change: ${if (expenseChange >= 0) "+" else ""}${expenseChange.toInt()}%")
                    if (expenseChange > 0) {
                        Text("📈 Expenses increased compared to last month", color = Color.Red, fontWeight = FontWeight.Bold)
                    } else if (expenseChange < 0) {
                        Text("📉 Expenses decreased compared to last month", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else {
                        Text("➡️ Expenses remained the same", color = Color(0xFFFF9800), fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExpenseChangeDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Net Change Dialog
    if (showNetChangeDialog) {
        AlertDialog(
            onDismissRequest = { showNetChangeDialog = false },
            title = { Text("Net Change Details") },
            text = {
                Column {
                    Text("Current Month Net: ${currencyFormat.format(netAmount)}")
                    Text("Previous Month Net: ${currencyFormat.format(prevMonthNet)}")
                    Text("Difference: ${currencyFormat.format(netAmount - prevMonthNet)}")
                    Text("Change: ${if (netChange >= 0) "+" else ""}${netChange.toInt()}%")
                    if (netChange > 0) {
                        Text("📈 Net savings increased compared to last month", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else if (netChange < 0) {
                        Text("📉 Net savings decreased compared to last month", color = Color.Red, fontWeight = FontWeight.Bold)
                    } else {
                        Text("➡️ Net savings remained the same", color = Color(0xFFFF9800), fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNetChangeDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun YearlyColumnChart(
    transactions: List<Transaction>, 
    savingGoal: Double, 
    savingGoalPeriod: String,
    spendingBudget: Pair<Double, String>,
    currencyFormat: NumberFormat
) {
    var selectedQuarter by remember { mutableStateOf<Int?>(null) }
    var selectedMonth by remember { mutableStateOf<Int?>(null) }
    
    // Dialog states for percentage details
    var showYearlyProgressDialog by remember { mutableStateOf(false) }
    var showYearlySavingProgressDialog by remember { mutableStateOf(false) }
    var showBudgetUsageDialog by remember { mutableStateOf(false) }
    var showQuarterProgressDialog by remember { mutableStateOf<Int?>(null) }
    var showQuarterBudgetDialog by remember { mutableStateOf<Int?>(null) }
    var showMonthProgressDialog by remember { mutableStateOf<Int?>(null) }
    var showMonthBudgetDialog by remember { mutableStateOf<Int?>(null) }
    val calendar = Calendar.getInstance()
    val currentYear = calendar.get(Calendar.YEAR)
    
    // Get transactions for current year
    val yearlyTransactions = transactions.filter { transaction ->
        try {
            val transactionCalendar = Calendar.getInstance()
            transactionCalendar.time = transaction.date
            transactionCalendar.get(Calendar.YEAR) == currentYear
        } catch (e: Exception) {
            false
        }
    }
    
    // Group by quarters
    val quarterlyData = (0..3).map { quarter ->
        val quarterMonths = when (quarter) {
            0 -> listOf(0, 1, 2) // Q1: Jan, Feb, Mar
            1 -> listOf(3, 4, 5) // Q2: Apr, May, Jun
            2 -> listOf(6, 7, 8) // Q3: Jul, Aug, Sep
            3 -> listOf(9, 10, 11) // Q4: Oct, Nov, Dec
            else -> emptyList()
        }
        
        val quarterTransactions = yearlyTransactions.filter { transaction ->
            try {
                val transactionCalendar = Calendar.getInstance()
                transactionCalendar.time = transaction.date
                transactionCalendar.get(Calendar.MONTH) in quarterMonths
            } catch (e: Exception) {
                false
            }
        }
        
        val income = quarterTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = quarterTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val net = income - expense
        
        Triple(income, expense, net)
    }
    
    // Calculate quarterly saving goal based on period
    val quarterlySavingGoal = when (savingGoalPeriod) {
        "DAILY" -> savingGoal * 90 // ~3 months
        "WEEKLY" -> savingGoal * 12 // ~3 months
        "MONTHLY" -> savingGoal * 3
        "YEARLY" -> savingGoal / 4
        else -> savingGoal * 3
    }
    
    // Calculate quarterly spending budget based on period
    val quarterlySpendingBudget = when (spendingBudget.second) {
        "WEEKLY" -> spendingBudget.first * 12 // Weekly budget * 12 weeks per quarter
        "MONTHLY" -> spendingBudget.first * 3 // Monthly budget * 3 months per quarter
        "QUARTERLY" -> spendingBudget.first // Quarterly budget as is
        "YEARLY" -> spendingBudget.first / 4 // Divide yearly budget into 4 quarters
        else -> spendingBudget.first * 3
    }
    
    val quarterNames = arrayOf("Q1 (Jan-Mar)", "Q2 (Apr-Jun)", "Q3 (Jul-Sep)", "Q4 (Oct-Dec)")
    val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    
    // Calculate monthly data for detailed quarterly view - memoized
    val monthlyData = remember(yearlyTransactions) {
        (0..11).map { month ->
            val monthTransactions = yearlyTransactions.filter { transaction ->
                try {
                    val transactionCalendar = Calendar.getInstance()
                    transactionCalendar.time = transaction.date
                    transactionCalendar.get(Calendar.MONTH) == month
                } catch (e: Exception) {
                    false
                }
            }
            val income = monthTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val expense = monthTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            val net = income - expense
            Triple(income, expense, net)
        }
    }
    
    // Calculate monthly saving goal based on period
    val monthlySavingGoal = when (savingGoalPeriod) {
        "DAILY" -> savingGoal * 30
        "WEEKLY" -> savingGoal * 4
        "MONTHLY" -> savingGoal
        "YEARLY" -> savingGoal / 12
        else -> savingGoal
    }
    
    // Calculate yearly saving goal based on period
    val yearlySavingGoal = when (savingGoalPeriod) {
        "DAILY" -> savingGoal * 365
        "WEEKLY" -> savingGoal * 52
        "MONTHLY" -> savingGoal * 12
        "YEARLY" -> savingGoal
        else -> savingGoal * 12
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = LanguageManager.getLocalizedString("quarterly_overview"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        Spacer(modifier = Modifier.height(8.dp))
        
        // Combined quarterly chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = LanguageManager.getLocalizedString("all_quarters_combined"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = LanguageManager.getLocalizedString("tap_percentages_for_breakdown"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Circular Chart (Bigger)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.size(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val totalIncome = quarterlyData.sumOf { it.first }
                            val totalExpense = quarterlyData.sumOf { it.second }
                            val total = totalIncome + totalExpense
                            
                            if (total > 0) {
                                val incomeAngle = (totalIncome / total * 360f).toFloat()
                                val expenseAngle = (totalExpense / total * 360f).toFloat()
                                
                                val center = Offset(size.width / 2, size.height / 2)
                                val radius = minOf(size.width, size.height) / 2 - 15.dp.toPx()
                                
                                // Income slice
                                drawArc(
                                    color = Color.Green.copy(alpha = 0.8f),
                                    startAngle = -90f,
                                    sweepAngle = incomeAngle,
                                    useCenter = true,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(radius * 2, radius * 2)
                                )
                                
                                // Expense slice
                                drawArc(
                                    color = Color.Red.copy(alpha = 0.8f),
                                    startAngle = -90f + incomeAngle,
                                    sweepAngle = expenseAngle,
                                    useCenter = true,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(radius * 2, radius * 2)
                                )
                            }
                        }
                        
                        // Center text
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = LanguageManager.getLocalizedString("total"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currencyFormat.format(quarterlyData.sumOf { it.third }),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Blue
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Legend and Progress Bars (Under the graph)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color.Green.copy(alpha = 0.8f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${LanguageManager.getLocalizedString("income")}: ${currencyFormat.format(quarterlyData.sumOf { it.first })}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color.Red.copy(alpha = 0.8f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${LanguageManager.getLocalizedString("expenses")}: ${currencyFormat.format(quarterlyData.sumOf { it.second })}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color(0xFF9C27B0).copy(alpha = 0.8f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${LanguageManager.getLocalizedString("goal")}: ${currencyFormat.format(yearlySavingGoal)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Yearly saving progress: ${if (yearlySavingGoal > 0) {
                                val yearlyNet = quarterlyData.sumOf { it.third }
                                val yearlyDifference = ((yearlyNet - yearlySavingGoal) / yearlySavingGoal * 100).toInt()
                                "${if (yearlyDifference >= 0) "+" else ""}${yearlyDifference}%"
                            } else "0%"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9C27B0),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    
                    // Yearly Saving Progress Bar
                    if (yearlySavingGoal > 0) {
                        val yearlyNet = quarterlyData.sumOf { it.third }
                        val yearlyDifference = ((yearlyNet - yearlySavingGoal) / yearlySavingGoal * 100).toInt()
                        val yearlyProgress = (yearlyNet / yearlySavingGoal * 100).coerceAtLeast(0.0)
                        val barWidth = if (yearlyDifference < 0) 0.0 else yearlyProgress
                        
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .background(
                                        Color.Gray.copy(alpha = 0.3f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { showYearlySavingProgressDialog = true }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth((barWidth / 100.0).toFloat())
                                        .background(
                                            Color(0xFF9C27B0),
                                            RoundedCornerShape(10.dp)
                                        )
                                )
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (yearlyDifference < 0) "${yearlyDifference}%" else "${yearlyProgress.toInt()}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color(0xFF607D8B).copy(alpha = 0.8f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${LanguageManager.getLocalizedString("budget")}: ${currencyFormat.format(quarterlySpendingBudget)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    // Budget Usage Bar
                    if (quarterlySpendingBudget > 0) {
                        val totalExpense = quarterlyData.sumOf { it.second }
                        val budgetProgress = (totalExpense / quarterlySpendingBudget * 100).coerceAtLeast(0.0)
                        val budgetUtilization = (totalExpense / quarterlySpendingBudget * 100).toInt()
                        
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = LanguageManager.getLocalizedString("budget_usage"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF607D8B),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .background(
                                        Color.Gray.copy(alpha = 0.3f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { showBudgetUsageDialog = true }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth((budgetProgress / 100.0).toFloat())
                                        .background(
                                            if (budgetUtilization >= 100) Color.Red else Color(0xFF607D8B),
                                            RoundedCornerShape(8.dp)
                                        )
                                )
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${budgetUtilization}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = LanguageManager.getLocalizedString("click_quarter_for_details"),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = LanguageManager.getLocalizedString("tap_percentages_quarters"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        // Quarterly breakdown cards
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quarterlyData.forEachIndexed { index, (income, expense, net) ->
                val quarterName = quarterNames[index]
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { 
                            selectedQuarter = if (selectedQuarter == index) null else index 
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedQuarter == index) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = quarterName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = currencyFormat.format(net),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.Blue,
                                    fontWeight = FontWeight.Bold
                                )
                                if (savingGoal > 0) {
                                    val goalDifference = if (quarterlySavingGoal > 0) ((net - quarterlySavingGoal) / quarterlySavingGoal * 100).toInt() else 0
                                    
                                    // Saving Goal Progress Bar
                                    val goalProgress = (net / quarterlySavingGoal * 100).coerceAtLeast(0.0)
                                    
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = LanguageManager.getLocalizedString("saving_goal_progress"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF9C27B0),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(16.dp)
                                                .background(
                                                    Color.Gray.copy(alpha = 0.3f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth((goalProgress / 100.0).toFloat())
                                                    .background(
                                                        Color(0xFF9C27B0),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                            )
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${goalProgress.toInt()}%",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        if (selectedQuarter == index) {
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Quarterly circular chart (Bigger)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier.size(140.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        val total = income + expense
                                        
                                        if (total > 0) {
                                            val incomeAngle = (income / total * 360f).toFloat()
                                            val expenseAngle = (expense / total * 360f).toFloat()
                                            
                                            val center = Offset(size.width / 2, size.height / 2)
                                            val radius = minOf(size.width, size.height) / 2 - 12.dp.toPx()
                                            
                                            // Income slice
                                            drawArc(
                                                color = Color.Green.copy(alpha = 0.8f),
                                                startAngle = -90f,
                                                sweepAngle = incomeAngle,
                                                useCenter = true,
                                                topLeft = Offset(center.x - radius, center.y - radius),
                                                size = Size(radius * 2, radius * 2)
                                            )
                                            
                                            // Expense slice
                                            drawArc(
                                                color = Color.Red.copy(alpha = 0.8f),
                                                startAngle = -90f + incomeAngle,
                                                sweepAngle = expenseAngle,
                                                useCenter = true,
                                                topLeft = Offset(center.x - radius, center.y - radius),
                                                size = Size(radius * 2, radius * 2)
                                            )
                                        }
                                    }
                                    
                                    // Center text
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = LanguageManager.getLocalizedString("net"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = currencyFormat.format(net),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Blue
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Quarterly summary (Under the graph)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(Color.Green.copy(alpha = 0.8f), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${LanguageManager.getLocalizedString("income")}: ${currencyFormat.format(income)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(Color.Red.copy(alpha = 0.8f), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${LanguageManager.getLocalizedString("expenses")}: ${currencyFormat.format(expense)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                
                                if (savingGoal > 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(Color(0xFF9C27B0).copy(alpha = 0.8f), CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${LanguageManager.getLocalizedString("goal")}: ${currencyFormat.format(quarterlySavingGoal)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Progress: ${if (quarterlySavingGoal > 0) {
                                                val goalDifference = ((net - quarterlySavingGoal) / quarterlySavingGoal * 100).toInt()
                                                "${if (goalDifference >= 0) "+" else ""}${goalDifference}%"
                                            } else "0%"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (quarterlySavingGoal > 0) {
                                                val goalDifference = ((net - quarterlySavingGoal) / quarterlySavingGoal * 100).toInt()
                                                if (goalDifference >= 0) Color.Green else Color.Red
                                            } else Color(0xFFFF9800),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable { showQuarterProgressDialog = index }
                                        )
                                    }
                                    
                                    // Saving Goal Progress Bar
                                    val goalProgress = (net / quarterlySavingGoal * 100).coerceAtLeast(0.0)
                                    val goalDifference = if (quarterlySavingGoal > 0) ((net - quarterlySavingGoal) / quarterlySavingGoal * 100).toInt() else 0
                                    
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = LanguageManager.getLocalizedString("saving_goal_progress"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF9C27B0),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(16.dp)
                                                .background(
                                                    Color.Gray.copy(alpha = 0.3f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth((goalProgress / 100.0).toFloat())
                                                    .background(
                                                        Color(0xFF9C27B0),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                            )
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${goalProgress.toInt()}%",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                
                                // Budget information
                                if (spendingBudget.first > 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(Color(0xFF607D8B).copy(alpha = 0.8f), CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${LanguageManager.getLocalizedString("budget")}: ${currencyFormat.format(quarterlySpendingBudget)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    
                                    // Budget Progress Bar
                                    val budgetProgress = (expense / quarterlySpendingBudget * 100).coerceAtLeast(0.0)
                                    val budgetUtilization = if (quarterlySpendingBudget > 0) ((expense / quarterlySpendingBudget * 100).toInt()) else 0
                                    
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = LanguageManager.getLocalizedString("budget_usage"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF607D8B),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(16.dp)
                                                .background(
                                                    Color.Gray.copy(alpha = 0.3f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth((budgetProgress / 100.0).toFloat())
                                                    .background(
                                                        if (budgetUtilization >= 100) Color.Red else Color(0xFF607D8B),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                            )
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${budgetUtilization}%",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Monthly breakdown
                            Text(
                                text = LanguageManager.getLocalizedString("monthly_breakdown"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Get months for this quarter
                            val quarterMonths = when (index) {
                                0 -> listOf(0, 1, 2) // Q1: Jan, Feb, Mar
                                1 -> listOf(3, 4, 5) // Q2: Apr, May, Jun
                                2 -> listOf(6, 7, 8) // Q3: Jul, Aug, Sep
                                3 -> listOf(9, 10, 11) // Q4: Oct, Nov, Dec
                                else -> emptyList()
                            }
                            
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                quarterMonths.forEach { monthIndex ->
                                    val (monthIncome, monthExpense, monthNet) = monthlyData[monthIndex]
                                    val monthName = monthNames[monthIndex]
                                    
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { 
                                                selectedMonth = if (selectedMonth == monthIndex) null else monthIndex 
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selectedMonth == monthIndex) 
                                                MaterialTheme.colorScheme.secondaryContainer 
                                            else 
                                                MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = monthName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = currencyFormat.format(monthNet),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (monthNet >= 0) Color.Green else Color.Red,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            
                                            if (selectedMonth == monthIndex) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceEvenly
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = LanguageManager.getLocalizedString("income"),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.Green,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = currencyFormat.format(monthIncome),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.Green
                                                        )
                                                    }
                                                    
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = LanguageManager.getLocalizedString("expenses"),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.Red,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = currencyFormat.format(monthExpense),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.Red
                                                        )
                                                    }
                                                    
                                                    if (savingGoal > 0) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                        Text(
                                                            text = LanguageManager.getLocalizedString("goal"),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color(0xFF9C27B0),
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                            Text(
                                                                text = currencyFormat.format(monthlySavingGoal),
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = Color(0xFF9C27B0)
                                                            )
                                                            val monthGoalDifference = if (monthlySavingGoal > 0) ((monthNet - monthlySavingGoal) / monthlySavingGoal * 100).toInt() else 0
                                                            Text(
                                                                text = "${if (monthGoalDifference >= 0) "+" else ""}${monthGoalDifference}%",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = if (monthGoalDifference >= 0) Color.Green else Color.Red,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.clickable { showMonthProgressDialog = monthIndex }
                                                            )
                                                        }
                                                    }
                                                    
                                                    // Monthly budget information
                                                    if (spendingBudget.first > 0) {
                                                        val monthlySpendingBudget = when (spendingBudget.second) {
                                                            "WEEKLY" -> spendingBudget.first * 4 // Weekly budget * 4 weeks per month
                                                            "MONTHLY" -> spendingBudget.first
                                                            "QUARTERLY" -> spendingBudget.first / 3 // Quarterly budget / 3 months per quarter
                                                            "YEARLY" -> spendingBudget.first / 12
                                                            else -> spendingBudget.first
                                                        }
                                                        
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                        Text(
                                                            text = LanguageManager.getLocalizedString("budget"),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color(0xFF607D8B),
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                            Text(
                                                                text = currencyFormat.format(monthlySpendingBudget),
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = Color(0xFF607D8B)
                                                            )
                                                            val monthlyBudgetUtilization = if (monthlySpendingBudget > 0) ((monthExpense / monthlySpendingBudget * 100).toInt()) else 0
                                                            Text(
                                                                text = "${monthlyBudgetUtilization}%",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = if (monthlyBudgetUtilization >= 100) Color.Red else Color(0xFF607D8B),
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.clickable { showMonthBudgetDialog = monthIndex }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Yearly Progress Dialog
    if (showYearlyProgressDialog) {
        AlertDialog(
            onDismissRequest = { showYearlyProgressDialog = false },
            title = { Text("Yearly Saving Progress Details") },
            text = {
                Column {
                    val yearlyNet = quarterlyData.sumOf { it.third }
                    val yearlyDifference = if (yearlySavingGoal > 0) ((yearlyNet - yearlySavingGoal) / yearlySavingGoal * 100).toInt() else 0
                    
                    Text("Yearly Goal: ${currencyFormat.format(yearlySavingGoal)}")
                    Text("Actual Net: ${currencyFormat.format(yearlyNet)}")
                    Text("Progress: ${if (yearlyDifference >= 0) "+" else ""}${yearlyDifference}%")
                    if (yearlyNet >= yearlySavingGoal) {
                        Text("✅ Yearly goal achieved!", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else {
                        val remaining = yearlySavingGoal - yearlyNet
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color(0xFFFF9800))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showYearlyProgressDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Budget Usage Dialog
    if (showBudgetUsageDialog) {
        AlertDialog(
            onDismissRequest = { showBudgetUsageDialog = false },
            title = { Text("Yearly Budget Usage Details") },
            text = {
                Column {
                    val totalExpense = quarterlyData.sumOf { it.second }
                    val budgetUsage = if (quarterlySpendingBudget > 0) ((totalExpense / quarterlySpendingBudget * 100).toInt()) else 0
                    
                    Text("Yearly Budget: ${currencyFormat.format(quarterlySpendingBudget)}")
                    Text("Total Spent: ${currencyFormat.format(totalExpense)}")
                    Text("Usage: ${budgetUsage}%")
                    if (budgetUsage >= 100) {
                        val overspent = totalExpense - quarterlySpendingBudget
                        Text("Overspent: ${currencyFormat.format(overspent)}", color = Color.Red, fontWeight = FontWeight.Bold)
                    } else {
                        val remaining = quarterlySpendingBudget - totalExpense
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color.Green, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBudgetUsageDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Yearly Saving Progress Dialog
    if (showYearlySavingProgressDialog) {
        AlertDialog(
            onDismissRequest = { showYearlySavingProgressDialog = false },
            title = { Text("Yearly Saving Progress Details") },
            text = {
                Column {
                    val yearlyNet = quarterlyData.sumOf { it.third }
                    val yearlyDifference = if (yearlySavingGoal > 0) ((yearlyNet - yearlySavingGoal) / yearlySavingGoal * 100).toInt() else 0
                    
                    Text("Yearly Goal: ${currencyFormat.format(yearlySavingGoal)}")
                    Text("Actual Net: ${currencyFormat.format(yearlyNet)}")
                    Text("Progress: ${if (yearlyDifference >= 0) "+" else ""}${yearlyDifference}%")
                    if (yearlyNet >= yearlySavingGoal) {
                        Text("✅ Yearly goal achieved!", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else {
                        val remaining = yearlySavingGoal - yearlyNet
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color(0xFFFF9800))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showYearlySavingProgressDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Quarter Progress Dialog
    showQuarterProgressDialog?.let { quarterIndex ->
        val (income, expense, net) = quarterlyData[quarterIndex]
        val goalDifference = if (quarterlySavingGoal > 0) ((net - quarterlySavingGoal) / quarterlySavingGoal * 100).toInt() else 0
        
        AlertDialog(
            onDismissRequest = { showQuarterProgressDialog = null },
            title = { Text("${quarterNames[quarterIndex]} Progress Details") },
            text = {
                Column {
                    Text("Quarterly Goal: ${currencyFormat.format(quarterlySavingGoal)}")
                    Text("Actual Net: ${currencyFormat.format(net)}")
                    Text("Progress: ${if (goalDifference >= 0) "+" else ""}${goalDifference}%")
                    if (net >= quarterlySavingGoal) {
                        Text("✅ Quarter goal achieved!", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else {
                        val remaining = quarterlySavingGoal - net
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color(0xFFFF9800))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuarterProgressDialog = null }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Quarter Budget Dialog
    showQuarterBudgetDialog?.let { quarterIndex ->
        val (income, expense, net) = quarterlyData[quarterIndex]
        val budgetUtilization = if (quarterlySpendingBudget > 0) ((expense / quarterlySpendingBudget * 100).toInt()) else 0
        
        AlertDialog(
            onDismissRequest = { showQuarterBudgetDialog = null },
            title = { Text("${quarterNames[quarterIndex]} Budget Details") },
            text = {
                Column {
                    Text("Quarterly Budget: ${currencyFormat.format(quarterlySpendingBudget)}")
                    Text("Spent: ${currencyFormat.format(expense)}")
                    Text("Usage: ${budgetUtilization}%")
                    if (budgetUtilization >= 100) {
                        val overspent = expense - quarterlySpendingBudget
                        Text("Overspent: ${currencyFormat.format(overspent)}", color = Color.Red, fontWeight = FontWeight.Bold)
                    } else {
                        val remaining = quarterlySpendingBudget - expense
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color.Green, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuarterBudgetDialog = null }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Month Progress Dialog
    showMonthProgressDialog?.let { monthIndex ->
        val (monthIncome, monthExpense, monthNet) = monthlyData[monthIndex]
        val monthGoalDifference = if (monthlySavingGoal > 0) ((monthNet - monthlySavingGoal) / monthlySavingGoal * 100).toInt() else 0
        
        AlertDialog(
            onDismissRequest = { showMonthProgressDialog = null },
            title = { Text("${monthNames[monthIndex]} Progress Details") },
            text = {
                Column {
                    Text("Monthly Goal: ${currencyFormat.format(monthlySavingGoal)}")
                    Text("Actual Net: ${currencyFormat.format(monthNet)}")
                    Text("Progress: ${if (monthGoalDifference >= 0) "+" else ""}${monthGoalDifference}%")
                    if (monthNet >= monthlySavingGoal) {
                        Text("✅ Monthly goal achieved!", color = Color.Green, fontWeight = FontWeight.Bold)
                    } else {
                        val remaining = monthlySavingGoal - monthNet
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color(0xFFFF9800))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMonthProgressDialog = null }) {
                    Text("OK")
                }
            }
        )
    }
    
    // Month Budget Dialog
    showMonthBudgetDialog?.let { monthIndex ->
        val (monthIncome, monthExpense, monthNet) = monthlyData[monthIndex]
        val monthlySpendingBudget = when (spendingBudget.second) {
            "WEEKLY" -> spendingBudget.first * 4
            "MONTHLY" -> spendingBudget.first
            "QUARTERLY" -> spendingBudget.first / 3
            "YEARLY" -> spendingBudget.first / 12
            else -> spendingBudget.first
        }
        val monthlyBudgetUtilization = if (monthlySpendingBudget > 0) ((monthExpense / monthlySpendingBudget * 100).toInt()) else 0
        
        AlertDialog(
            onDismissRequest = { showMonthBudgetDialog = null },
            title = { Text("${monthNames[monthIndex]} Budget Details") },
            text = {
                Column {
                    Text("Monthly Budget: ${currencyFormat.format(monthlySpendingBudget)}")
                    Text("Spent: ${currencyFormat.format(monthExpense)}")
                    Text("Usage: ${monthlyBudgetUtilization}%")
                    if (monthlyBudgetUtilization >= 100) {
                        val overspent = monthExpense - monthlySpendingBudget
                        Text("Overspent: ${currencyFormat.format(overspent)}", color = Color.Red, fontWeight = FontWeight.Bold)
                    } else {
                        val remaining = monthlySpendingBudget - monthExpense
                        Text("Remaining: ${currencyFormat.format(remaining)}", color = Color.Green, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMonthBudgetDialog = null }) {
                    Text("OK")
                }
            }
        )
    }
    }
}

@Composable
fun FinancialAdviceSection(
    transactions: List<Transaction>,
    savingGoal: Double,
    savingGoalPeriod: String,
    spendingBudget: Pair<Double, String>? = null,
    transactionViewModel: TransactionViewModel? = null,
    period: String = "Monthly"
) {
    val calendar = Calendar.getInstance()
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)
    
    // Get transactions based on period
    val periodTransactions = when (period) {
        "Yearly" -> {
            // Get current year transactions
            transactions.filter { transaction ->
                val transactionCalendar = Calendar.getInstance()
                transactionCalendar.time = transaction.date
                transactionCalendar.get(Calendar.YEAR) == currentYear
            }
        }
        else -> {
            // Get current month transactions (default)
            transactions.filter { transaction ->
                val transactionCalendar = Calendar.getInstance()
                transactionCalendar.time = transaction.date
                transactionCalendar.get(Calendar.MONTH) == currentMonth && 
                transactionCalendar.get(Calendar.YEAR) == currentYear
            }
        }
    }
    
    val totalExpense = periodTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val totalIncome = periodTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    
    // Generate advice
    val advice = generateFinancialAdvice(
        transactions = periodTransactions,
        savingGoal = savingGoal,
        savingGoalPeriod = savingGoalPeriod,
        totalIncome = totalIncome,
        totalExpense = totalExpense,
        spendingBudget = spendingBudget,
        transactionViewModel = transactionViewModel,
        period = period
    )
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = LanguageManager.getLocalizedString("financial_advice"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            advice.forEach { adviceItem ->
                AdviceCard(adviceItem)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun AdviceCard(advice: AdviceItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (advice.type) {
                AdviceType.WARNING -> MaterialTheme.colorScheme.errorContainer
                AdviceType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
                AdviceType.INFO -> MaterialTheme.colorScheme.secondaryContainer
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (advice.type) {
                    AdviceType.WARNING -> Icons.Default.Warning
                    AdviceType.SUCCESS -> Icons.Default.CheckCircle
                    AdviceType.INFO -> Icons.Default.Info
                },
                contentDescription = null,
                tint = when (advice.type) {
                    AdviceType.WARNING -> MaterialTheme.colorScheme.error
                    AdviceType.SUCCESS -> MaterialTheme.colorScheme.primary
                    AdviceType.INFO -> MaterialTheme.colorScheme.secondary
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = advice.message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

data class AdviceItem(
    val message: String,
    val type: AdviceType
)

enum class AdviceType {
    WARNING, SUCCESS, INFO
}

fun generateFinancialAdvice(
    transactions: List<Transaction>,
    savingGoal: Double,
    savingGoalPeriod: String,
    totalIncome: Double,
    totalExpense: Double,
    spendingBudget: Pair<Double, String>? = null,
    transactionViewModel: TransactionViewModel? = null,
    period: String = "Monthly"
): List<AdviceItem> {
    val advice = mutableListOf<AdviceItem>()
    
    // Saving goal advice
    if (savingGoal <= 0) {
        advice.add(
            AdviceItem(
                message = LanguageManager.getLocalizedString("advice_set_saving_goal"),
                type = AdviceType.INFO
            )
        )
    } else {
        val periodSavingGoal = when (period) {
            "Yearly" -> {
                when (savingGoalPeriod) {
                    "DAILY" -> savingGoal * 365
                    "WEEKLY" -> savingGoal * 52
                    "MONTHLY" -> savingGoal * 12
                    "YEARLY" -> savingGoal
                    else -> savingGoal * 12
                }
            }
            else -> {
                when (savingGoalPeriod) {
                    "DAILY" -> savingGoal * 30
                    "WEEKLY" -> savingGoal * 4
                    "MONTHLY" -> savingGoal
                    "YEARLY" -> savingGoal / 12
                    else -> savingGoal
                }
            }
        }
        
        val currentSavings = totalIncome - totalExpense
        
        if (currentSavings < periodSavingGoal) {
            val shortfall = periodSavingGoal - currentSavings
            advice.add(
                AdviceItem(
                     message = LanguageManager.getLocalizedString("advice_short_of_goal")
                        .replace("{amount}", NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply { currency = java.util.Currency.getInstance("THB") }.format(shortfall))
                        .replace("{period}", LanguageManager.getLocalizedString(savingGoalPeriod.lowercase())),
                    type = AdviceType.WARNING
                )
            )
        } else {
            advice.add(
                AdviceItem(
                    message = LanguageManager.getLocalizedString("advice_meeting_goal")
                        .replace("{period}", LanguageManager.getLocalizedString(savingGoalPeriod.lowercase())),
                    type = AdviceType.SUCCESS
                )
            )
        }
    }
    
    // Budget condition analysis
    if (spendingBudget != null && spendingBudget.first > 0 && transactionViewModel != null) {
        val budgetStatus = transactionViewModel.getBudgetConditionStatus()
        
        if (budgetStatus == "BAD") {
            // Calculate how much over budget based on period
            
            val periodSpendingBudget = when (period) {
                "Yearly" -> {
                    when (spendingBudget.second) {
                        "WEEKLY" -> spendingBudget.first * 52
                        "MONTHLY" -> spendingBudget.first * 12
                        "QUARTERLY" -> spendingBudget.first * 4
                        "YEARLY" -> spendingBudget.first
                        else -> spendingBudget.first * 12
                    }
                }
                else -> {
                    when (spendingBudget.second) {
                        "WEEKLY" -> spendingBudget.first * 4
                        "MONTHLY" -> spendingBudget.first
                        "QUARTERLY" -> spendingBudget.first / 3
                        "YEARLY" -> spendingBudget.first / 12
                        else -> spendingBudget.first
                    }
                }
            }
            
            val overspentAmount = totalExpense - periodSpendingBudget
            val overspentPercentage = (overspentAmount / periodSpendingBudget * 100).toInt()
            
            advice.add(
                AdviceItem(
                    message = LanguageManager.getLocalizedString("advice_exceeded_budget")
                        .replace("{period}", LanguageManager.getLocalizedString(period.lowercase()))
                        .replace("{budget_period}", LanguageManager.getLocalizedString(spendingBudget.second.lowercase()))
                        .replace("{amount}", NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply { currency = java.util.Currency.getInstance("THB") }.format(overspentAmount))
                        .replace("{percentage}", overspentPercentage.toString()),
                    type = AdviceType.WARNING
                )
            )
        }
    }
    
    // Category analysis
    val expenseByCategory = transactions
        .filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.category }
        .mapValues { (_, transactions) -> transactions.sumOf { it.amount } }
    
    // Check for high spending categories
    expenseByCategory.forEach { (category, amount) ->
        when (category.lowercase()) {
            "shopping", "food", "transport" -> {
                if (amount > totalIncome * 0.3) { // More than 30% of income
                    advice.add(
                        AdviceItem(
                             message = LanguageManager.getLocalizedString("advice_high_spending_category")
                                .replace("{amount}", NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply { currency = java.util.Currency.getInstance("THB") }.format(amount))
                                .replace("{category}", category)
                                .replace("{period}", LanguageManager.getLocalizedString(period.lowercase()))
                                .replace("{percentage}", (amount/totalIncome*100).toInt().toString()),
                            type = AdviceType.WARNING
                        )
                    )
                }
            }
        }
    }
    
    // Subscription analysis
    val subscriptionExpenses = expenseByCategory.filterKeys { 
        it.lowercase().contains("subscription") || 
        it.lowercase().contains("netflix") || 
        it.lowercase().contains("spotify") ||
        it.lowercase().contains("premium")
    }.values.sum()
    
    if (subscriptionExpenses > totalIncome * 0.1) { // More than 10% of income
        advice.add(
            AdviceItem(
                 message = LanguageManager.getLocalizedString("advice_high_subscriptions")
                    .replace("{amount}", NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply { currency = java.util.Currency.getInstance("THB") }.format(subscriptionExpenses))
                    .replace("{period}", LanguageManager.getLocalizedString(period.lowercase())),
                type = AdviceType.WARNING
            )
        )
    }
    
    // General positive advice
    if (advice.isEmpty()) {
        advice.add(
            AdviceItem(
                message = LanguageManager.getLocalizedString("advice_healthy_finances")
                    .replace("{period}", LanguageManager.getLocalizedString(period.lowercase())),
                type = AdviceType.SUCCESS
            )
        )
    }
    
    return advice
}