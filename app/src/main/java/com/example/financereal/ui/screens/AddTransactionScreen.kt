package com.example.financereal.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.example.financereal.data.*
import com.example.financereal.ui.viewmodel.CategoryViewModel
import com.example.financereal.ui.viewmodel.TransactionViewModel
import com.example.financereal.utils.ImageStorageManager
import com.example.financereal.utils.ImageStorageResult
import com.example.financereal.ui.theme.LanguageManager
import java.text.SimpleDateFormat
import java.util.*
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File
import coil.compose.rememberAsyncImagePainter
import androidx.compose.material.icons.filled.DateRange
import androidx.core.content.ContextCompat
import android.Manifest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(navController: NavController, transactionViewModel: TransactionViewModel, categoryViewModel: CategoryViewModel?, initialDate: Date? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Use default categories if categoryViewModel is null
    val defaultCategories = remember {
        listOf(
            Category(name = "Food", icon = "🍔", type = TransactionType.EXPENSE),
            Category(name = "Transport", icon = "🚗", type = TransactionType.EXPENSE),
            Category(name = "Housing", icon = "🏠", type = TransactionType.EXPENSE),
            Category(name = "Entertainment", icon = "🎬", type = TransactionType.EXPENSE),
            Category(name = "Shopping", icon = "🛍️", type = TransactionType.EXPENSE),
            Category(name = "Healthcare", icon = "🏥", type = TransactionType.EXPENSE),
            Category(name = "Education", icon = "📚", type = TransactionType.EXPENSE),
            Category(name = "Subscription", icon = "📱", type = TransactionType.EXPENSE),
            Category(name = "Salary", icon = "💰", type = TransactionType.INCOME),
            Category(name = "Freelance", icon = "💼", type = TransactionType.INCOME),
            Category(name = "Investment", icon = "📈", type = TransactionType.INCOME),
            Category(name = "Other Income", icon = "💵", type = TransactionType.INCOME)
        )
    }
    
    val categories = if (categoryViewModel != null) {
        categoryViewModel.categories.collectAsState().value
    } else {
        defaultCategories
    }
    val isLoading by transactionViewModel.isLoading.collectAsState()
    var isUploading by remember { mutableStateOf(false) }
    
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedDate by remember { mutableStateOf(initialDate ?: Date()) }
    var isRecurring by remember { mutableStateOf(false) }
    var recurringPeriod by remember { mutableStateOf(RecurringPeriod.MONTHLY) }
    var attachmentUri by remember { mutableStateOf<Uri?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    // Reset date to today when the screen is disposed (if initialDate was provided)
    DisposableEffect(Unit) {
        onDispose {
            if (initialDate != null) {
                // Reset to today's date when navigating away
                selectedDate = Date()
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LanguageManager.getLocalizedString("add_transaction")) },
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
                        isUploading = true
                        
                        scope.launch {
                            try {
                                val nextRecurringDate = if (isRecurring) {
                                    calculateNextRecurringDate(selectedDate, recurringPeriod)
                                } else null
                                
                                // Store image locally only
                                var imagePath: String? = null
                                if (attachmentUri != null) {
                                    val result = ImageStorageManager.storeImage(context, attachmentUri!!)
                                    imagePath = result.getImagePath()
                                }
                                
                                val transaction = Transaction(
                                    amount = amount.toDoubleOrNull() ?: 0.0,
                                    description = description,
                                    category = selectedCategory!!.name,
                                    type = selectedType,
                                    date = selectedDate,
                                    isRecurring = isRecurring,
                                    recurringPeriod = if (isRecurring) recurringPeriod else null,
                                    nextRecurringDate = nextRecurringDate,
                                    attachmentUri = imagePath
                                )
                                
                                transactionViewModel.addTransaction(transaction)
                                navController.popBackStack()
                            } catch (e: Exception) {
                                isUploading = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                enabled = !isLoading && !isUploading && amount.isNotBlank() && description.isNotBlank() && selectedCategory != null
            ) {
                if (isUploading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(LanguageManager.getLocalizedString("uploading"))
                } else if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(LanguageManager.getLocalizedString("saving"))
                } else {
                    Text(LanguageManager.getLocalizedString("save_transaction"))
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
                            text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selectedDate),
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
                    
                    Text(
                        text = LanguageManager.getLocalizedString("tap_calendar_to_change_date"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                TransactionType.values().forEach { type ->
                    FilterChip(
                        onClick = { 
                            selectedType = type
                            // Reset recurring options when changing type (except for Housing)
                            if (type == TransactionType.EXPENSE && selectedCategory?.name != "Housing") {
                                isRecurring = false
                            }
                            // Reset recurring period if switching to income and current period is DAILY
                            if (type == TransactionType.INCOME && recurringPeriod == RecurringPeriod.DAILY) {
                                recurringPeriod = RecurringPeriod.MONTHLY
                            }
                        },
                        label = { Text(LanguageManager.getLocalizedString(type.name.lowercase())) },
                        selected = selectedType == type,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Recurring Options (for INCOME, Subscription EXPENSE, and Housing EXPENSE)
            if (selectedType == TransactionType.INCOME || 
                (selectedType == TransactionType.EXPENSE && (selectedCategory?.name == "Subscription" || selectedCategory?.name == "Housing"))) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (selectedType == TransactionType.INCOME) LanguageManager.getLocalizedString("recurring_income") else LanguageManager.getLocalizedString("recurring_expense"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(LanguageManager.getLocalizedString("recurring"))
                            Switch(
                                checked = isRecurring,
                                onCheckedChange = { isRecurring = it }
                            )
                        }
                        
                        if (isRecurring) {
                            Text(
                                text = LanguageManager.getLocalizedString("recurring_period"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Filter out DAILY for subscriptions and income
                                val availablePeriods = when {
                                    selectedType == TransactionType.EXPENSE && selectedCategory?.name == "Subscription" -> {
                                        RecurringPeriod.values().filter { it != RecurringPeriod.DAILY }
                                    }
                                    selectedType == TransactionType.INCOME -> {
                                        RecurringPeriod.values().filter { it != RecurringPeriod.DAILY }
                                    }
                                    selectedType == TransactionType.EXPENSE && selectedCategory?.name == "Housing" -> {
                                        // Housing can choose all recurring periods
                                        RecurringPeriod.values().toList()
                                    }
                                    else -> {
                                        RecurringPeriod.values().toList()
                                    }
                                }
                                
                                availablePeriods.forEach { period ->
                                    FilterChip(
                                        onClick = { recurringPeriod = period },
                                        label = { Text(LanguageManager.getLocalizedString(period.name.lowercase())) },
                                        selected = recurringPeriod == period,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            
                            Text(
                                text = if (selectedType == TransactionType.INCOME) 
                                    LanguageManager.getLocalizedString("recurring_income_description")
                                else 
                                    LanguageManager.getLocalizedString("recurring_expense_description"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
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
                    Text(
                        text = "${LanguageManager.getLocalizedString("available_categories")} (${filteredCategories.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LazyColumn(
                        modifier = Modifier.height(300.dp), // Increased from 200dp to 300dp
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredCategories) { category ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = selectedCategory == category,
                                        onClick = { 
                                            selectedCategory = category
                                            // Reset recurring options if changing to non-subscription and non-housing expense
                                            if (selectedType == TransactionType.EXPENSE && category.name != "Subscription" && category.name != "Housing") {
                                                isRecurring = false
                                            }
                                            // Reset recurring period if switching to subscription and current period is DAILY
                                            if (selectedType == TransactionType.EXPENSE && category.name == "Subscription" && recurringPeriod == RecurringPeriod.DAILY) {
                                                recurringPeriod = RecurringPeriod.MONTHLY
                                            }
                                        }
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedCategory == category) 
                                        MaterialTheme.colorScheme.primaryContainer 
                                    else 
                                        MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = if (selectedCategory == category) 4.dp else 1.dp
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = category.icon,
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(end = 16.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = category.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = LanguageManager.getLocalizedString(category.type.name.lowercase()),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selectedCategory == category) {
                                        Icon(
                                            imageVector = Icons.Default.List,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    if (filteredCategories.isEmpty()) {
                        Text(
                            text = "${LanguageManager.getLocalizedString("no_categories_available")} ${LanguageManager.getLocalizedString(selectedType.name.lowercase())}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            
            // Attachment Section
            AttachmentSection(
                attachmentUri = attachmentUri,
                onAttachmentChange = { attachmentUri = it }
            )
            
            // Add bottom padding to ensure content doesn't get hidden behind the fixed button
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
    
    // Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            selectedDate = selectedDate,
            onDateSelected = { date ->
                selectedDate = date
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
fun AttachmentSection(
    attachmentUri: Uri?,
    onAttachmentChange: (Uri?) -> Unit
) {
    val context = LocalContext.current
    
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }
    
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            // Camera photo was taken successfully, set the attachment
            onAttachmentChange(tempPhotoUri)
        }
    }
    
    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, launch camera
            try {
                // Create a temporary file for the camera photo
                val photoFile = File(context.cacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")
                val photoUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                tempPhotoUri = photoUri
                cameraLauncher.launch(photoUri)
            } catch (e: Exception) {
                // Handle camera launch error
            }
        }
    }
    
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        onAttachmentChange(uri)
    }
    
    var showImageSourceDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = LanguageManager.getLocalizedString("attachment_optional"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            if (attachmentUri != null) {
                // Show selected image
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Image(
                            painter = rememberAsyncImagePainter(attachmentUri),
                            contentDescription = LanguageManager.getLocalizedString("transaction_image"),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = LanguageManager.getLocalizedString("attachment_added"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onAttachmentChange(null) }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = LanguageManager.getLocalizedString("remove_attachment"),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            } else {
                // Show add attachment button
                OutlinedButton(
                    onClick = { showImageSourceDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = LanguageManager.getLocalizedString("add_attachment"),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(LanguageManager.getLocalizedString("add_photo_evidence"))
                }
            }
        }
    }
    
    // Image Source Selection Dialog
    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text(LanguageManager.getLocalizedString("select_image_source")) },
            text = { Text(LanguageManager.getLocalizedString("choose_how_to_add_photo")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showImageSourceDialog = false
                        imagePickerLauncher.launch("image/*")
                    }
                ) {
                    Text(LanguageManager.getLocalizedString("gallery"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showImageSourceDialog = false
                        
                        // Check camera permission first
                        when (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)) {
                            android.content.pm.PackageManager.PERMISSION_GRANTED -> {
                                try {
                                    // Create a temporary file for the camera photo
                                    val photoFile = File(context.cacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")
                                    val photoUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                                    tempPhotoUri = photoUri
                                    cameraLauncher.launch(photoUri)
                                } catch (e: Exception) {
                                    // Handle camera launch error
                                }
                            }
                            else -> {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    }
                ) {
                    Text(LanguageManager.getLocalizedString("camera"))
                }
            }
        )
    }
}

private fun calculateNextRecurringDate(currentDate: Date, period: RecurringPeriod): Date {
    val calendar = Calendar.getInstance()
    calendar.time = currentDate
    
    when (period) {
        RecurringPeriod.DAILY -> calendar.add(Calendar.DAY_OF_MONTH, 1)
        RecurringPeriod.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
        RecurringPeriod.MONTHLY -> calendar.add(Calendar.MONTH, 1)
        RecurringPeriod.YEARLY -> calendar.add(Calendar.YEAR, 1)
    }
    
    return calendar.time
}

@Composable
fun DatePickerDialog(
    selectedDate: Date,
    onDateSelected: (Date) -> Unit,
    onDismiss: () -> Unit
) {
    val calendar = Calendar.getInstance()
    calendar.time = selectedDate
    
    var selectedYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }
    
    val years = (2020..2030).toList()
    val months = listOf(
        LanguageManager.getLocalizedString("january"), LanguageManager.getLocalizedString("february"), LanguageManager.getLocalizedString("march"), LanguageManager.getLocalizedString("april"), LanguageManager.getLocalizedString("may"), LanguageManager.getLocalizedString("june"),
        LanguageManager.getLocalizedString("july"), LanguageManager.getLocalizedString("august"), LanguageManager.getLocalizedString("september"), LanguageManager.getLocalizedString("october"), LanguageManager.getLocalizedString("november"), LanguageManager.getLocalizedString("december")
    )
    val daysInMonth = Calendar.getInstance().apply {
        set(Calendar.YEAR, selectedYear)
        set(Calendar.MONTH, selectedMonth)
    }.getActualMaximum(Calendar.DAY_OF_MONTH)
    val days = (1..daysInMonth).toList()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LanguageManager.getLocalizedString("select_transaction_date")) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Year Picker
                Text(
                    text = LanguageManager.getLocalizedString("year"),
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
                    text = LanguageManager.getLocalizedString("month"),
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
                
                // Day Picker
                Text(
                    text = LanguageManager.getLocalizedString("day"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier.height(120.dp)
                ) {
                    items(days) { day ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedDay = day },
                            colors = CardDefaults.cardColors(
                                containerColor = if (day == selectedDay) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                text = day.toString(),
                                modifier = Modifier.padding(12.dp),
                                color = if (day == selectedDay) 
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
                        set(Calendar.DAY_OF_MONTH, selectedDay)
                    }.time
                    onDateSelected(newDate)
                }
            ) {
                Text(LanguageManager.getLocalizedString("ok"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(LanguageManager.getLocalizedString("cancel"))
            }
        }
    )
}
