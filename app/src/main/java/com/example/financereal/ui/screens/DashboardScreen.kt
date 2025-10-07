package com.example.financereal.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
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
import com.example.financereal.ui.viewmodel.TransactionViewModel
import com.example.financereal.ui.theme.LanguageManager
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Thailand timezone (GMT+7)
private val thailandZone = ZoneId.of("Asia/Bangkok")

// Format date for Thailand timezone
private fun formatDateForThailand(date: Date): String {
    val instant = date.toInstant()
    val thailandTime = instant.atZone(thailandZone)
    val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")
    return thailandTime.format(formatter)
}

// Format month/year for Thailand timezone
private fun formatMonthYearForThailand(date: Date): String {
    val instant = date.toInstant()
    val thailandTime = instant.atZone(thailandZone)
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    return thailandTime.format(formatter)
}

// Helper function to format date and time
private fun formatDateTime(date: Date): String {
    val formatter = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
    return formatter.format(date)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, transactionViewModel: TransactionViewModel) {
    val transactions by transactionViewModel.transactions.collectAsState()
    val isLoading by transactionViewModel.isLoading.collectAsState()
    val savingGoal by transactionViewModel.savingGoal.collectAsState()
    
    var selectedTab by remember { mutableStateOf(0) }
    var selectedDate by remember { mutableStateOf(Date()) }
    var currentMonth by remember { mutableStateOf(Date()) }
    
    // Memoize calculations to avoid recomputation
    val financialSummary = remember(transactions) {
        val now = Date()
        val currentAndPastTransactions = transactions.filter { it.date <= now }
        val totalIncome = currentAndPastTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = currentAndPastTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val balance = totalIncome - totalExpense
        Triple(totalIncome, totalExpense, balance)
    }
    
    val currencyFormat = remember { 
        NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply {
            currency = java.util.Currency.getInstance("THB")
        }
    }
    
    // Get transactions for selected date (for Calendar tab) - memoized
    val selectedDateTransactions = remember(selectedDate, transactions) {
        transactionViewModel.getTransactionsForDate(selectedDate)
    }
    
    val upcomingRecurringTransactions = remember(selectedDate, transactions) {
        transactionViewModel.getUpcomingRecurringTransactions()
            .filter { transaction ->
                val transactionCalendar = Calendar.getInstance().apply { time = transaction.nextRecurringDate!! }
                val selectedCalendar = Calendar.getInstance().apply { time = selectedDate }
                
                transactionCalendar.get(Calendar.YEAR) == selectedCalendar.get(Calendar.YEAR) &&
                transactionCalendar.get(Calendar.MONTH) == selectedCalendar.get(Calendar.MONTH) &&
                transactionCalendar.get(Calendar.DAY_OF_MONTH) == selectedCalendar.get(Calendar.DAY_OF_MONTH)
            }
    }
    
    val allTransactionsForDate = remember(selectedDateTransactions, upcomingRecurringTransactions) {
        selectedDateTransactions + upcomingRecurringTransactions
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectedTab == 0) LanguageManager.getLocalizedString("dashboard") else LanguageManager.getLocalizedString("calendar")) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    if (selectedTab == 1) {
                        // Calendar tab - pass selected date
                        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                        val dateString = dateFormat.format(selectedDate)
                        navController.navigate("add_transaction/$dateString")
                    } else {
                        // Dashboard tab - use today's date
                        navController.navigate("add_transaction")
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = LanguageManager.getLocalizedString("add_transaction"))
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = LanguageManager.getLocalizedString("dashboard")) },
                    label = { Text(LanguageManager.getLocalizedString("dashboard")) },
                    selected = true,
                    onClick = { }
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
                    selected = false,
                    onClick = { navController.navigate("reports") }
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
        ) {
            // Tab Row
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(LanguageManager.getLocalizedString("dashboard")) },
                    icon = { Icon(Icons.Default.List, contentDescription = LanguageManager.getLocalizedString("dashboard")) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(LanguageManager.getLocalizedString("calendar")) },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = LanguageManager.getLocalizedString("calendar")) }
                )
            }
            
            // Tab Content
            when (selectedTab) {
                0 -> DashboardContent(
                    transactions = transactions,
                    isLoading = isLoading,
                    totalIncome = financialSummary.first,
                    totalExpense = financialSummary.second,
                    balance = financialSummary.third,
                    currencyFormat = currencyFormat,
                    navController = navController,
                    savingGoal = savingGoal?.amount,
                    savingGoalPeriod = savingGoal?.period?.name
                )
                1 -> CalendarContent(
                    selectedDate = selectedDate,
                    allTransactionsForDate = allTransactionsForDate,
                    isLoading = isLoading,
                    onDeleteTransaction = { transactionViewModel.deleteTransaction(it) },
                    currentMonth = currentMonth,
                    onMonthChange = { currentMonth = it },
                    onDateSelected = { selectedDate = it },
                    transactions = transactions,
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    onTransactionClick: (String) -> Unit = {}
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply {
        currency = java.util.Currency.getInstance("THB")
    }
    val now = Date()
    val isUpcoming = transaction.date > now
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTransactionClick(transaction.id) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = transaction.description,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (isUpcoming) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = LanguageManager.getLocalizedString("upcoming"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = transaction.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Show date and time
                Text(
                    text = formatDateTime(transaction.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Show upcoming date if it's different from transaction date
                if (transaction.isRecurring && transaction.nextRecurringDate != null && transaction.nextRecurringDate != transaction.date) {
                    Text(
                        text = "Next: ${formatDateTime(transaction.nextRecurringDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                if (transaction.isRecurring) {
                    Text(
                        text = "🔄 ${transaction.recurringPeriod?.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = "${if (transaction.type == TransactionType.INCOME) "+" else "-"}${currencyFormat.format(transaction.amount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (transaction.type == TransactionType.INCOME) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun DashboardContent(
    transactions: List<Transaction>,
    isLoading: Boolean,
    totalIncome: Double,
    totalExpense: Double,
    balance: Double,
    currencyFormat: NumberFormat,
    navController: NavController,
    savingGoal: Double? = null,
    savingGoalPeriod: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (balance >= 0) 
                    MaterialTheme.colorScheme.primaryContainer 
                else 
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = LanguageManager.getLocalizedString("balance"),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = currencyFormat.format(balance),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // Income and Expense Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("income"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = currencyFormat.format(totalIncome),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("expenses"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = currencyFormat.format(totalExpense),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        
        // Saving Goal Card
        if (savingGoal != null && savingGoal > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("saving_goal"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = currencyFormat.format(savingGoal),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = savingGoalPeriod?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    
                    // Progress bar
                    val progress = if (savingGoal > 0) (balance / savingGoal * 100).coerceAtMost(100.0) else 0.0
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = (progress / 100).toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                        color = if (progress >= 100) Color.Green else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${progress.toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (progress >= 100) Color.Green else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
        
        // Recent Transactions
        Text(
            text = LanguageManager.getLocalizedString("recent_transactions"),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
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
                    Text(LanguageManager.getLocalizedString("no_transactions_yet"))
                    Text(
                        text = LanguageManager.getLocalizedString("tap_add_transaction"),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                transactions.take(5).forEach { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        onTransactionClick = { transactionId ->
                            navController.navigate("transaction_detail/$transactionId")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarContent(
    selectedDate: Date,
    allTransactionsForDate: List<Transaction>,
    isLoading: Boolean,
    onDeleteTransaction: (String) -> Unit,
    currentMonth: Date,
    onMonthChange: (Date) -> Unit,
    onDateSelected: (Date) -> Unit,
    transactions: List<Transaction>,
    navController: NavController
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Calendar View
        CalendarView(
            selectedDate = selectedDate,
            currentMonth = currentMonth,
            onMonthChange = onMonthChange,
            onDateSelected = onDateSelected,
            transactions = transactions
        )
        
        // Selected Date Display
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = try {
                        formatDateForThailand(selectedDate)
                    } catch (e: Exception) {
                        LanguageManager.getLocalizedString("invalid_date")
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${allTransactionsForDate.size} transactions",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        
        // Transactions for Selected Date
        Text(
            text = LanguageManager.getLocalizedString("transactions_for_this_date"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (allTransactionsForDate.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(LanguageManager.getLocalizedString("no_transactions_for_date"))
                    Text(
                        text = LanguageManager.getLocalizedString("tap_add_transaction_calendar"),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allTransactionsForDate.forEach { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        onTransactionClick = { transactionId -> 
                            navController.navigate("transaction_detail/$transactionId")
                        }
                    )
                }
            }
        }
    }
    
    // Confirmation Dialog
    if (showDeleteDialog && transactionToDelete != null) {
        AlertDialog(
            onDismissRequest = { 
                showDeleteDialog = false
                transactionToDelete = null
            },
            title = { Text("Delete Transaction") },
            text = { 
                Text("Are you sure you want to delete this transaction?\n\n" +
                     "${transactionToDelete?.description}\n" +
                     "${transactionToDelete?.category}\n" +
                     "${if (transactionToDelete?.type == TransactionType.INCOME) "+" else "-"}฿${String.format("%.2f", transactionToDelete?.amount ?: 0.0)}")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        transactionToDelete?.let { transaction ->
                            onDeleteTransaction(transaction.id)
                        }
                        showDeleteDialog = false
                        transactionToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        transactionToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CalendarView(
    selectedDate: Date,
    currentMonth: Date,
    onMonthChange: (Date) -> Unit,
    onDateSelected: (Date) -> Unit,
    transactions: List<Transaction>
) {
    var showMonthYearPicker by remember { mutableStateOf(false) }
    val calendar = Calendar.getInstance()
    calendar.time = currentMonth
    
    // Get first day of month and number of days
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    // Create a safe list of days
    val daysList = mutableListOf<String>()
    
    // Add empty cells for days before the first day of the month
    val emptyDays = (firstDayOfWeek - 1).coerceAtLeast(0)
    repeat(emptyDays) {
        daysList.add("")
    }
    
    // Add days of the month
    repeat(daysInMonth) { day ->
        daysList.add((day + 1).toString())
    }
    
    // Helper function to get transactions for a specific date
    fun getTransactionsForDate(day: Int): List<Transaction> {
        val targetCalendar = Calendar.getInstance()
        targetCalendar.time = currentMonth
        targetCalendar.set(Calendar.DAY_OF_MONTH, day)
        
        val targetYear = targetCalendar.get(Calendar.YEAR)
        val targetMonth = targetCalendar.get(Calendar.MONTH)
        val targetDay = targetCalendar.get(Calendar.DAY_OF_MONTH)
        
        return transactions.filter { transaction ->
            val transactionCalendar = Calendar.getInstance()
            transactionCalendar.time = transaction.date
            
            // Check if transaction date matches
            val dateMatches = transactionCalendar.get(Calendar.YEAR) == targetYear &&
                    transactionCalendar.get(Calendar.MONTH) == targetMonth &&
                    transactionCalendar.get(Calendar.DAY_OF_MONTH) == targetDay
            
            // Check if nextRecurringDate matches (for upcoming recurring transactions)
            val recurringMatches = if (transaction.isRecurring && transaction.nextRecurringDate != null) {
                val recurringCalendar = Calendar.getInstance()
                recurringCalendar.time = transaction.nextRecurringDate
                
                recurringCalendar.get(Calendar.YEAR) == targetYear &&
                recurringCalendar.get(Calendar.MONTH) == targetMonth &&
                recurringCalendar.get(Calendar.DAY_OF_MONTH) == targetDay
            } else {
                false
            }
            
            dateMatches || recurringMatches
        }
    }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Month/Year Header with Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val newMonth = Calendar.getInstance().apply {
                            time = currentMonth
                            add(Calendar.MONTH, -1)
                        }.time
                        onMonthChange(newMonth)
                    }
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Previous Month"
                    )
                }
                
                Text(
                    text = formatMonthYearForThailand(currentMonth),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { 
                        showMonthYearPicker = true 
                    }
                )
                
                IconButton(
                    onClick = {
                        val newMonth = Calendar.getInstance().apply {
                            time = currentMonth
                            add(Calendar.MONTH, 1)
                        }.time
                        onMonthChange(newMonth)
                    }
                ) {
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = "Next Month"
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Day headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Calendar grid
            val weeks = daysList.chunked(7)
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(7) { dayIndex ->
                        val day = if (dayIndex < week.size) week[dayIndex] else ""
                        val dayNumber = day.toIntOrNull()
                        
                        val isSelected = dayNumber != null && try {
                            val selectedCalendar = Calendar.getInstance()
                            selectedCalendar.time = selectedDate
                            val currentCalendar = Calendar.getInstance()
                            currentCalendar.time = currentMonth
                            
                            selectedCalendar.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR) &&
                            selectedCalendar.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH) &&
                            selectedCalendar.get(Calendar.DAY_OF_MONTH) == dayNumber
                        } catch (e: Exception) {
                            false
                        }
                        
                        val dayTransactions = if (dayNumber != null) getTransactionsForDate(dayNumber) else emptyList()
                        val now = Date()
                        val currentAndPastTransactions = dayTransactions.filter { it.date <= now }
                        val upcomingTransactions = dayTransactions.filter { it.date > now }
                        val hasIncome = currentAndPastTransactions.any { it.type == TransactionType.INCOME }
                        val hasExpense = currentAndPastTransactions.any { it.type == TransactionType.EXPENSE }
                        val hasUpcoming = upcomingTransactions.isNotEmpty()
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day.isNotEmpty()) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected)
                                            MaterialTheme.colorScheme.onPrimary
                                        else
                                            MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .background(
                                                if (isSelected)
                                                    MaterialTheme.colorScheme.primary
                                                else
                                                    Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .padding(8.dp)
                                    )
                                    
                                    // Transaction dots
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (hasIncome) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(
                                                        Color.Green,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                        if (hasExpense) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(
                                                        Color.Red,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                        if (hasUpcoming) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(
                                                        Color.Blue,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                                
                                // Make the entire day clickable
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable {
                                            if (dayNumber != null) {
                                                val newDate = Calendar.getInstance().apply {
                                                    time = currentMonth
                                                    set(Calendar.DAY_OF_MONTH, dayNumber)
                                                }.time
                                                onDateSelected(newDate)
                                            }
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Month/Year Picker Dialog
    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            currentMonth = currentMonth,
            onMonthSelected = { selectedMonth ->
                onMonthChange(selectedMonth)
                showMonthYearPicker = false
            },
            onDismiss = { showMonthYearPicker = false }
        )
    }
}

@Composable
fun MonthYearPickerDialog(
    currentMonth: Date,
    onMonthSelected: (Date) -> Unit,
    onDismiss: () -> Unit
) {
    val calendar = Calendar.getInstance()
    calendar.time = currentMonth
    val currentYear = calendar.get(Calendar.YEAR)
    val currentMonthIndex = calendar.get(Calendar.MONTH)
    
    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    
    val years = (currentYear - 5..currentYear + 5).toList()
    
    var selectedYear by remember { mutableStateOf(currentYear) }
    var selectedMonth by remember { mutableStateOf(currentMonthIndex) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Month & Year") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Year Picker
                Text(
                    text = "Year",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier.height(120.dp)
                ) {
                    items(years) { year ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedYear = year },
                            colors = CardDefaults.cardColors(
                                containerColor = if (year == selectedYear) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                text = year.toString(),
                                modifier = Modifier.padding(12.dp),
                                color = if (year == selectedYear) 
                                    MaterialTheme.colorScheme.onPrimaryContainer 
                                else 
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                // Month Picker
                Text(
                    text = "Month",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier.height(200.dp)
                ) {
                    items(months.size) { index ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMonth = index },
                            colors = CardDefaults.cardColors(
                                containerColor = if (index == selectedMonth) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                text = months[index],
                                modifier = Modifier.padding(12.dp),
                                color = if (index == selectedMonth) 
                                    MaterialTheme.colorScheme.onPrimaryContainer 
                                else 
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val newDate = Calendar.getInstance().apply {
                        set(Calendar.YEAR, selectedYear)
                        set(Calendar.MONTH, selectedMonth)
                        set(Calendar.DAY_OF_MONTH, 1)
                    }.time
                    onMonthSelected(newDate)
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
