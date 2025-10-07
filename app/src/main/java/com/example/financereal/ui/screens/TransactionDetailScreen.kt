package com.example.financereal.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.navigation.NavController
import com.example.financereal.data.Transaction
import com.example.financereal.data.TransactionType
import com.example.financereal.ui.theme.LanguageManager
import com.example.financereal.utils.ImageStorageManager
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    navController: NavController,
    transaction: Transaction,
    onDeleteTransaction: (String) -> Unit = {}
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("th", "TH")).apply {
        currency = java.util.Currency.getInstance("THB")
    }
    
    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
    
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showImage by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LanguageManager.getLocalizedString("transaction_details")) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = LanguageManager.getLocalizedString("back"))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { navController.navigate("edit_transaction/${transaction.id}") }
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = LanguageManager.getLocalizedString("edit_transaction"))
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = LanguageManager.getLocalizedString("delete_transaction"))
                    }
                }
            )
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
            // Transaction Header
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = transaction.description,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (transaction.type == TransactionType.INCOME) "+" else "-"}${currencyFormat.format(transaction.amount)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (transaction.type == TransactionType.INCOME) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.error
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = transaction.category,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Transaction Details
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = LanguageManager.getLocalizedString("transaction_details"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    DetailRow(LanguageManager.getLocalizedString("date"), dateFormat.format(transaction.date))
                    
                    if (transaction.isRecurring && transaction.nextRecurringDate != null) {
                        DetailRow(LanguageManager.getLocalizedString("next_occurrence"), dateFormat.format(transaction.nextRecurringDate))
                        DetailRow(LanguageManager.getLocalizedString("recurring_period"), transaction.recurringPeriod?.name ?: "N/A")
                    }
                    
                    DetailRow(LanguageManager.getLocalizedString("type"), LanguageManager.getLocalizedString(transaction.type.name.lowercase()))
                    DetailRow(LanguageManager.getLocalizedString("category"), transaction.category)
                    DetailRow(LanguageManager.getLocalizedString("amount"), currencyFormat.format(transaction.amount))
                }
            }
            
            // Attachment Section - Always show for debugging
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = LanguageManager.getLocalizedString("image"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        // Show image button
                        Button(
                            onClick = { showImage = !showImage },
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = if (showImage) "Hide Image" else "Show Image",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Show image content
                    if (transaction.attachmentUri.isNullOrBlank()) {
                        Text(
                            text = "No images attached",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (showImage) {
                        val imagePath = transaction.attachmentUri
                        val bitmap = ImageStorageManager.loadImage(imagePath)
                        
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = LanguageManager.getLocalizedString("transaction_image"),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text(
                                text = "Image file not found or cannot be loaded",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "Tap 'Show Image' button to display image",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
    
    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(LanguageManager.getLocalizedString("delete_transaction")) },
            text = { 
                Text("${LanguageManager.getLocalizedString("are_you_sure_delete")}\n\n" +
                     "${transaction.description}\n" +
                     "${transaction.category}\n" +
                     "${if (transaction.type == TransactionType.INCOME) "+" else "-"}฿${String.format("%.2f", transaction.amount)}")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTransaction(transaction.id)
                        showDeleteDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text(LanguageManager.getLocalizedString("delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(LanguageManager.getLocalizedString("cancel"))
                }
            }
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
