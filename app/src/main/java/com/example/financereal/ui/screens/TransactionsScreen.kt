package com.example.financereal.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.financereal.data.Transaction
import com.example.financereal.data.TransactionType
import com.example.financereal.ui.viewmodel.TransactionViewModel
import com.example.financereal.ui.theme.LanguageManager
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

enum class FilterType {
    CATEGORY, DATE
}

// Helper function to format date and time
private fun formatDateTime(date: Date): String {
    val formatter = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
    return formatter.format(date)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(navController: NavController, transactionViewModel: TransactionViewModel) {
    val transactions by transactionViewModel.transactions.collectAsState()
    val isLoading by transactionViewModel.isLoading.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }
    var selectedTransactions by remember { mutableStateOf(setOf<String>()) }
    var isSelectionMode by remember { mutableStateOf(false) }
    var showBulkDeleteDialog by remember { mutableStateOf(false) }
    
    // Filter states
    var selectedFilterType by remember { mutableStateOf<FilterType?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var selectedMonth by remember { mutableStateOf<Int?>(null) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }
    var showFilterDialog by remember { mutableStateOf(false) }
    
    // Get unique categories from transactions
    val availableCategories = remember(transactions) {
        transactions.map { it.category }.distinct().sorted()
    }
    
    // Filter transactions based on selected filters
    val filteredTransactions = remember(transactions, selectedFilterType, selectedCategory, selectedYear, selectedMonth, selectedDay) {
        when (selectedFilterType) {
            FilterType.CATEGORY -> {
                transactions.filter { it.category == selectedCategory }
            }
            FilterType.DATE -> {
                transactions.filter { transaction ->
                    val calendar = Calendar.getInstance()
                    calendar.time = transaction.date
                    val transactionYear = calendar.get(Calendar.YEAR)
                    val transactionMonth = calendar.get(Calendar.MONTH)
                    val transactionDay = calendar.get(Calendar.DAY_OF_MONTH)
                    
                    val yearMatch = selectedYear?.let { transactionYear == it } ?: true
                    val monthMatch = selectedMonth?.let { transactionMonth == it } ?: true
                    val dayMatch = selectedDay?.let { transactionDay == it } ?: true
                    
                    yearMatch && monthMatch && dayMatch
                }
            }
            null -> transactions
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (isSelectionMode) {
                            "${LanguageManager.getLocalizedString("selected_transactions")} ${selectedTransactions.size}"
                        } else {
                            when (selectedFilterType) {
                                FilterType.CATEGORY -> "${LanguageManager.getLocalizedString("category")}: ${LanguageManager.getLocalizedString(selectedCategory?.lowercase() ?: "")}"
                                FilterType.DATE -> {
                                    val dateText = buildString {
                                        selectedYear?.let { append("$it") }
                                        selectedMonth?.let { append("/${it + 1}") }
                                        selectedDay?.let { append("/$it") }
                                    }
                                    "${LanguageManager.getLocalizedString("date")}: $dateText"
                                }
                                null -> LanguageManager.getLocalizedString("all_transactions")
                            }
                        }
                    )
                },
                actions = {
                    if (isSelectionMode) {
                        TextButton(
                            onClick = {
                                isSelectionMode = false
                                selectedTransactions = emptySet()
                            }
                        ) {
                            Text(LanguageManager.getLocalizedString("cancel"))
                        }
                    } else {
                        IconButton(
                            onClick = { showFilterDialog = true }
                        ) {
                            Icon(Icons.Default.Search, contentDescription = LanguageManager.getLocalizedString("filter_transactions"))
                        }
                        IconButton(
                            onClick = { isSelectionMode = true }
                        ) {
                            Icon(Icons.Default.List, contentDescription = LanguageManager.getLocalizedString("select"))
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isSelectionMode && selectedTransactions.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showBulkDeleteDialog = true }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = LanguageManager.getLocalizedString("delete_selected_transactions"))
                }
            } else {
                FloatingActionButton(
                    onClick = { navController.navigate("add_transaction") }
                ) {
                    Icon(Icons.Default.Add, contentDescription = LanguageManager.getLocalizedString("add_transaction"))
                }
            }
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
                    selected = true,
                    onClick = { }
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
                .padding(16.dp)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (filteredTransactions.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (selectedFilterType != null) {
                                LanguageManager.getLocalizedString("no_transactions_match_filter")
                            } else {
                                LanguageManager.getLocalizedString("no_transactions_yet")
                            }
                        )
                        Text(
                            text = if (selectedFilterType != null) {
                                LanguageManager.getLocalizedString("try_changing_filter")
                            } else {
                                LanguageManager.getLocalizedString("tap_add_transaction")
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredTransactions) { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            onDelete = { 
                                transactionToDelete = transaction
                                showDeleteDialog = true
                            },
                            isSelectionMode = isSelectionMode,
                            isSelected = selectedTransactions.contains(transaction.id),
                            onSelectionChange = { isSelected ->
                                if (isSelected) {
                                    selectedTransactions = selectedTransactions + transaction.id
                                } else {
                                    selectedTransactions = selectedTransactions - transaction.id
                                }
                            },
                            onTransactionClick = { transactionId ->
                                navController.navigate("transaction_detail/$transactionId")
                            }
                        )
                    }
                }
            }
        }
    }
    
    // Simple Filter Dialog
    if (showFilterDialog) {
        SimpleFilterDialog(
            availableCategories = availableCategories,
            selectedFilterType = selectedFilterType,
            selectedCategory = selectedCategory,
            selectedYear = selectedYear,
            selectedMonth = selectedMonth,
            selectedDay = selectedDay,
            onFilterTypeSelected = { selectedFilterType = it },
            onCategorySelected = { selectedCategory = it },
            onYearSelected = { selectedYear = it },
            onMonthSelected = { selectedMonth = it },
            onDaySelected = { selectedDay = it },
            onClearFilter = {
                selectedFilterType = null
                selectedCategory = null
                selectedYear = null
                selectedMonth = null
                selectedDay = null
            },
            onDismiss = { showFilterDialog = false }
        )
    }
    
    // Confirmation Dialog
    if (showDeleteDialog && transactionToDelete != null) {
        AlertDialog(
            onDismissRequest = { 
                showDeleteDialog = false
                transactionToDelete = null
            },
            title = { Text(LanguageManager.getLocalizedString("delete_transaction")) },
            text = { 
                Text("${LanguageManager.getLocalizedString("are_you_sure_delete")}\n\n" +
                     "${transactionToDelete?.description}\n" +
                     "${transactionToDelete?.category}\n" +
                     "${if (transactionToDelete?.type == TransactionType.INCOME) "+" else "-"}฿${String.format("%.2f", transactionToDelete?.amount ?: 0.0)}")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        transactionToDelete?.let { transaction ->
                            transactionViewModel.deleteTransaction(transaction.id)
                        }
                        showDeleteDialog = false
                        transactionToDelete = null
                    }
                ) {
                    Text(LanguageManager.getLocalizedString("delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        transactionToDelete = null
                    }
                ) {
                    Text(LanguageManager.getLocalizedString("cancel"))
                }
            }
        )
    }
    
    // Bulk Delete Dialog
    if (showBulkDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteDialog = false },
            title = { Text(LanguageManager.getLocalizedString("delete_selected_transactions")) },
            text = { 
                Text("${LanguageManager.getLocalizedString("are_you_sure_delete_selected")} ${selectedTransactions.size} ${LanguageManager.getLocalizedString("selected_transactions")}?\n\n${LanguageManager.getLocalizedString("this_action_cannot_be_undone")}")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedTransactions.forEach { transactionId ->
                            transactionViewModel.deleteTransaction(transactionId)
                        }
                        selectedTransactions = emptySet()
                        isSelectionMode = false
                        showBulkDeleteDialog = false
                    }
                ) {
                    Text(LanguageManager.getLocalizedString("delete_all"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showBulkDeleteDialog = false }
                ) {
                    Text(LanguageManager.getLocalizedString("cancel"))
                }
            }
        )
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    onDelete: () -> Unit,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onSelectionChange: (Boolean) -> Unit = {},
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
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = onSelectionChange
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.titleMedium
                )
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
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                if (isUpcoming) {
                    Text(
                        text = "Upcoming",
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
                    Spacer(modifier = Modifier.height(4.dp))
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${if (transaction.type == TransactionType.INCOME) "+" else "-"}${currencyFormat.format(transaction.amount)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (transaction.type == TransactionType.INCOME) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.error
                    )
                    
                    if (!isSelectionMode) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = LanguageManager.getLocalizedString("delete_transaction"),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleFilterDialog(
    availableCategories: List<String>,
    selectedFilterType: FilterType?,
    selectedCategory: String?,
    selectedYear: Int?,
    selectedMonth: Int?,
    selectedDay: Int?,
    onFilterTypeSelected: (FilterType?) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onYearSelected: (Int?) -> Unit,
    onMonthSelected: (Int?) -> Unit,
    onDaySelected: (Int?) -> Unit,
    onClearFilter: () -> Unit,
    onDismiss: () -> Unit
) {
    val years = (2020..2030).toList()
    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val days = (1..31).toList()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LanguageManager.getLocalizedString("filter_transactions")) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Filter Type Selection
                Text(
                    text = LanguageManager.getLocalizedString("filter_by"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        onClick = { onFilterTypeSelected(FilterType.CATEGORY) },
                        label = { Text(LanguageManager.getLocalizedString("category")) },
                        selected = selectedFilterType == FilterType.CATEGORY
                    )
                    FilterChip(
                        onClick = { onFilterTypeSelected(FilterType.DATE) },
                        label = { Text(LanguageManager.getLocalizedString("date")) },
                        selected = selectedFilterType == FilterType.DATE
                    )
                    FilterChip(
                        onClick = { onFilterTypeSelected(null) },
                        label = { Text(LanguageManager.getLocalizedString("all")) },
                        selected = selectedFilterType == null
                    )
                }
                
                // Category Selection
                if (selectedFilterType == FilterType.CATEGORY) {
                    Text(
                        text = LanguageManager.getLocalizedString("select_category"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    LazyColumn(
                        modifier = Modifier.height(150.dp)
                    ) {
                        items(availableCategories) { category ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCategorySelected(category) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (category == selectedCategory)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = category,
                                    modifier = Modifier.padding(12.dp),
                                    color = if (category == selectedCategory)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                
                // Date Selection
                if (selectedFilterType == FilterType.DATE) {
                    Text(
                        text = LanguageManager.getLocalizedString("select_date"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Year
                        Column(modifier = Modifier.weight(1f)) {
                            Text(LanguageManager.getLocalizedString("year"), style = MaterialTheme.typography.bodySmall)
                            LazyColumn(modifier = Modifier.height(100.dp)) {
                                items(years) { year ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onYearSelected(year) },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (year == selectedYear)
                                                MaterialTheme.colorScheme.primaryContainer
                                            else
                                                MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Text(
                                            text = year.toString(),
                                            modifier = Modifier.padding(8.dp),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                        
                        // Month
                        Column(modifier = Modifier.weight(1f)) {
                            Text(LanguageManager.getLocalizedString("month"), style = MaterialTheme.typography.bodySmall)
                            LazyColumn(modifier = Modifier.height(100.dp)) {
                                items(months.size) { index ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onMonthSelected(index) },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (index == selectedMonth)
                                                MaterialTheme.colorScheme.primaryContainer
                                            else
                                                MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Text(
                                            text = months[index],
                                            modifier = Modifier.padding(8.dp),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                        
                        // Day
                        Column(modifier = Modifier.weight(1f)) {
                            Text(LanguageManager.getLocalizedString("day"), style = MaterialTheme.typography.bodySmall)
                            LazyColumn(modifier = Modifier.height(100.dp)) {
                                items(days) { day ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onDaySelected(day) },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (day == selectedDay)
                                                MaterialTheme.colorScheme.primaryContainer
                                            else
                                                MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Text(
                                            text = day.toString(),
                                            modifier = Modifier.padding(8.dp),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }
            ) {
                Text(LanguageManager.getLocalizedString("apply"))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onClearFilter()
                    onDismiss()
                }
            ) {
                Text(LanguageManager.getLocalizedString("clear_all"))
            }
        }
    )
}
