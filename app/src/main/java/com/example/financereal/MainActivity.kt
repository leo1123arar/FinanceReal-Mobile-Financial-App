package com.example.financereal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financereal.ui.screens.*
import com.example.financereal.ui.theme.FinanceRealTheme
import com.example.financereal.ui.theme.ThemeManager
import com.example.financereal.ui.theme.LanguageManager
import com.example.financereal.ui.viewmodel.AuthViewModel
import com.example.financereal.ui.viewmodel.TransactionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize managers with saved preferences
        ThemeManager.initialize(this)
        LanguageManager.initialize(this)
        
        setContent {
            FinanceRealTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FinanceApp()
                }
            }
        }
    }
}

@Composable
fun FinanceApp() {
    val navController = rememberNavController()
    val authViewModel = remember { AuthViewModel() }
    val transactionViewModel = remember { TransactionViewModel() }
    val user by authViewModel.user.collectAsState()

        // Debug logging and user state management
        LaunchedEffect(user) {
            println("DEBUG: MainActivity - User state changed: ${user?.uid ?: "null"}")
            println("DEBUG: MainActivity - User email: ${user?.email ?: "null"}")
            if (user != null) {
                println("DEBUG: MainActivity - User authenticated, reloading transactions")
                transactionViewModel.loadTransactions()
                // Load saving goal and budget on app start
                transactionViewModel.loadSavingGoal()
                transactionViewModel.loadSpendingBudget()
            } else {
                println("DEBUG: MainActivity - No user authenticated, clearing data")
                transactionViewModel.clearAllData()
            }
        }

    NavHost(
        navController = navController,
        startDestination = if (user != null) "dashboard" else "login"
    ) {
        composable("login") {
            LoginScreen(navController = navController, authViewModel = authViewModel)
        }
        composable("dashboard") {
            DashboardScreen(navController = navController, transactionViewModel = transactionViewModel)
        }
        composable("transactions") {
            TransactionsScreen(navController = navController, transactionViewModel = transactionViewModel)
        }
        composable("add_transaction") {
            AddTransactionScreen(navController = navController, transactionViewModel = transactionViewModel, categoryViewModel = null, initialDate = null)
        }
        composable("add_transaction/{selectedDate}") { backStackEntry ->
            val selectedDateString = backStackEntry.arguments?.getString("selectedDate") ?: ""
            val selectedDate = try {
                if (selectedDateString.isNotEmpty()) {
                    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(selectedDateString)
                } else null
            } catch (e: Exception) {
                null
            }
            AddTransactionScreen(navController = navController, transactionViewModel = transactionViewModel, categoryViewModel = null, initialDate = selectedDate)
        }
        composable("reports") {
            ReportScreen(navController = navController, transactionViewModel = transactionViewModel)
        }
        composable("settings") {
            SettingsScreen(navController = navController, authViewModel = authViewModel)
        }
        composable("transaction_detail/{transactionId}") { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
            val transaction = transactionViewModel.transactions.value.find { it.id == transactionId }
            if (transaction != null) {
                TransactionDetailScreen(
                    navController = navController, 
                    transaction = transaction,
                    onDeleteTransaction = { transactionViewModel.deleteTransaction(it) }
                )
            }
        }
        composable("edit_transaction/{transactionId}") { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
            EditTransactionScreen(
                navController = navController,
                transactionViewModel = transactionViewModel,
                categoryViewModel = null,
                transactionId = transactionId
            )
        }
    }
}
