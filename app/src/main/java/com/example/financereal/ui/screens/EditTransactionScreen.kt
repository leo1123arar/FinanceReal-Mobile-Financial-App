package com.example.financereal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.example.financereal.data.*
import com.example.financereal.ui.viewmodel.CategoryViewModel
import com.example.financereal.ui.viewmodel.TransactionViewModel
import com.example.financereal.ui.theme.LanguageManager
import com.example.financereal.utils.ImageStorageManager
import com.example.financereal.utils.ImageStorageResult
import java.text.SimpleDateFormat
import java.util.*
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.rememberAsyncImagePainter
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionScreen(
    navController: NavController,
    transactionViewModel: TransactionViewModel,
    categoryViewModel: CategoryViewModel?,
    transactionId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val transactions by transactionViewModel.transactions.collectAsState(initial = emptyList())
    val transaction = transactions.find { it.id == transactionId }
    val categories by categoryViewModel?.categories?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(getDefaultCategories()) }
    
    // Initialize form fields with transaction data
    var amount by remember { mutableStateOf(transaction?.amount?.toString() ?: "") }
    var description by remember { mutableStateOf(transaction?.description ?: "") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedType by remember { mutableStateOf(transaction?.type ?: TransactionType.EXPENSE) }
    var selectedDate by remember { mutableStateOf(transaction?.date ?: Date()) }
    var isRecurring by remember { mutableStateOf(transaction?.isRecurring ?: false) }
    var recurringPeriod by remember { mutableStateOf(transaction?.recurringPeriod ?: RecurringPeriod.MONTHLY) }
    var attachmentUri by remember { mutableStateOf<Uri?>(transaction?.attachmentUri?.let { Uri.parse(it) }) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    
    // Update form fields when transaction data loads
    LaunchedEffect(transaction, categories) {
        transaction?.let { t ->
            amount = t.amount.toString()
            description = t.description
            selectedCategory = categories.find { it.name == t.category }
            selectedType = t.type
            selectedDate = t.date
            isRecurring = t.isRecurring
            recurringPeriod = t.recurringPeriod ?: RecurringPeriod.MONTHLY
            attachmentUri = t.attachmentUri?.let { Uri.parse(it) }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LanguageManager.getLocalizedString("edit_transaction")) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = LanguageManager.getLocalizedString("back"))
                    }
                }
            )
        },
        bottomBar = {
            // Fixed Save Button at Bottom
            Button(
                onClick = {
                    if (amount.isNotBlank() && description.isNotBlank() && selectedCategory != null) {
                        isLoading = true
                        
                        // Use coroutine scope for suspend function
                        scope.launch {
                            try {
                                // Store image locally if new image is selected
                                var imagePath: String? = attachmentUri?.toString()
                                if (attachmentUri != null && attachmentUri.toString().startsWith("content://")) {
                                    // New image selected (content URI), store it locally
                                    println("DEBUG: 🔄 EditTransaction - New image selected, storing locally: $attachmentUri")
                                    val result = ImageStorageManager.storeImage(context, attachmentUri!!)
                                    imagePath = result.getImagePath()
                                    
                                    when (result) {
                                        is ImageStorageResult.LocalSuccess -> {
                                            println("DEBUG: ✅ EditTransaction - Image stored locally: ${result.localPath}")
                                        }
                                        is ImageStorageResult.Failure -> {
                                            println("DEBUG: ❌ EditTransaction - Failed to store image: ${result.error}")
                                        }
                                    }
                                } else if (attachmentUri != null) {
                                    // Existing image path, keep it as is
                                    println("DEBUG: 🔄 EditTransaction - Keeping existing image path: $attachmentUri")
                                } else {
                                    println("DEBUG: 🔄 EditTransaction - No image attachment")
                                }
                                
                                val updatedTransaction = transaction?.copy(
                                    amount = amount.toDoubleOrNull() ?: 0.0,
                                    description = description,
                                    category = selectedCategory?.name ?: "",
                                    type = selectedType,
                                    date = selectedDate,
                                    isRecurring = isRecurring,
                                    recurringPeriod = recurringPeriod,
                                    attachmentUri = imagePath
                                )
                                
                                if (updatedTransaction != null) {
                                    transactionViewModel.updateTransaction(updatedTransaction)
                                    navController.popBackStack()
                                }
                            } catch (e: Exception) {
                                println("DEBUG: Error updating transaction: ${e.message}")
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                enabled = !isLoading && amount.isNotBlank() && description.isNotBlank() && selectedCategory != null
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                } else {
                    Text(LanguageManager.getLocalizedString("update_transaction"))
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount Input
            OutlinedTextField(
                value = amount,
                onValueChange = { newValue ->
                    // Only allow numbers and decimal point
                    if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                        amount = newValue
                    }
                },
                label = { Text(LanguageManager.getLocalizedString("amount")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            
            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(LanguageManager.getLocalizedString("description")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // Date Selection
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("transaction_date"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedDate),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        IconButton(
                            onClick = { showDatePicker = true }
                        ) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = LanguageManager.getLocalizedString("select_transaction_date")
                            )
                        }
                    }
                }
            }
            
            // Transaction Type Selection
            Text(
                text = LanguageManager.getLocalizedString("transaction_type"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = { 
                        selectedType = TransactionType.EXPENSE
                        selectedCategory = null
                    },
                    label = { Text(LanguageManager.getLocalizedString("expenses")) },
                    selected = selectedType == TransactionType.EXPENSE,
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    onClick = { 
                        selectedType = TransactionType.INCOME
                        selectedCategory = null
                        // Reset recurring period if switching to income and it's daily
                        if (recurringPeriod == RecurringPeriod.DAILY) {
                            recurringPeriod = RecurringPeriod.MONTHLY
                        }
                    },
                    label = { Text(LanguageManager.getLocalizedString("income")) },
                    selected = selectedType == TransactionType.INCOME,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Category Selection
            Text(
                text = LanguageManager.getLocalizedString("category"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            val filteredCategories = categories.filter { it.type == selectedType }
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredCategories) { category ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCategory = category },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedCategory?.id == category.id)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = category.icon,
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(end = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Recurring Transaction Toggle
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("recurring"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Switch(
                        checked = isRecurring,
                        onCheckedChange = { isRecurring = it }
                    )
                }
            }
            
            // Recurring Period Selection (only show if recurring is enabled)
            if (isRecurring) {
                Text(
                    text = LanguageManager.getLocalizedString("recurring_period"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                val periods = when (selectedType) {
                    TransactionType.INCOME -> listOf(
                        RecurringPeriod.WEEKLY,
                        RecurringPeriod.MONTHLY,
                        RecurringPeriod.YEARLY
                    )
                    else -> RecurringPeriod.values().toList()
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    periods.forEach { period ->
                        FilterChip(
                            onClick = { recurringPeriod = period },
                            label = { Text(getPeriodDisplayName(period)) },
                            selected = recurringPeriod == period,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            
            // Attachment Section
            AttachmentSection(
                attachmentUri = attachmentUri,
                onAttachmentChange = { attachmentUri = it }
            )
            
            Spacer(modifier = Modifier.height(100.dp)) // Space for bottom button
        }
        
        // Date Picker Dialog
        if (showDatePicker) {
            DatePickerDialog(
                selectedDate = selectedDate,
                onDateSelected = { 
                    selectedDate = it
                    showDatePicker = false
                },
                onDismiss = { showDatePicker = false }
            )
        }
    }
}

private fun getPeriodDisplayName(period: RecurringPeriod): String {
    return when (period) {
        RecurringPeriod.DAILY -> LanguageManager.getLocalizedString("daily")
        RecurringPeriod.WEEKLY -> LanguageManager.getLocalizedString("weekly")
        RecurringPeriod.MONTHLY -> LanguageManager.getLocalizedString("monthly")
        RecurringPeriod.YEARLY -> LanguageManager.getLocalizedString("yearly")
    }
}

private fun getDefaultCategories(): List<Category> {
    return listOf(
        Category("1", "Food", "", "#4CAF50", TransactionType.EXPENSE),
        Category("2", "Transport", "", "#2196F3", TransactionType.EXPENSE),
        Category("3", "Shopping", "", "#9C27B0", TransactionType.EXPENSE),
        Category("4", "Entertainment", "", "#FF9800", TransactionType.EXPENSE),
        Category("5", "Housing", "", "#795548", TransactionType.EXPENSE),
        Category("6", "Salary", "", "#4CAF50", TransactionType.INCOME),
        Category("7", "Freelance", "", "#2196F3", TransactionType.INCOME),
        Category("8", "Investment", "", "#9C27B0", TransactionType.INCOME)
    )
}
