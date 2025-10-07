package com.example.financereal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financereal.data.*
import com.example.financereal.repository.FinanceRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class TransactionViewModel : ViewModel() {
    private val repository = FinanceRepository()
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _savingGoal = MutableStateFlow<SavingGoal?>(null)
    val savingGoal: StateFlow<SavingGoal?> = _savingGoal.asStateFlow()
    
    private val _isLoadingSavingGoal = MutableStateFlow(false)
    val isLoadingSavingGoal: StateFlow<Boolean> = _isLoadingSavingGoal.asStateFlow()
    
    private val _spendingBudget = MutableStateFlow<Pair<Double, String>?>(null)
    val spendingBudget: StateFlow<Pair<Double, String>?> = _spendingBudget.asStateFlow()
    
    private val _isLoadingSpendingBudget = MutableStateFlow(false)
    val isLoadingSpendingBudget: StateFlow<Boolean> = _isLoadingSpendingBudget.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        // Don't load transactions automatically - wait for user authentication
    }
    
    fun loadTransactions() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            // Always read directly from Firestore - no local storage fallback
            repository.getTransactions()
                .onSuccess { transactions ->
                    _transactions.value = transactions
                }
                .onFailure { exception ->
                    _transactions.value = emptyList()
                    
                    if (exception.message?.contains("not authenticated") == true) {
                        _error.value = "Please log in to view your transactions"
                    } else {
                        _error.value = "Unable to load transactions. Please check your internet connection."
                    }
                }
            
            _isLoading.value = false
        }
    }
    
    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            println("DEBUG: TransactionViewModel - Adding transaction directly to Firestore: ${transaction.description}")
            
            // Save directly to Firestore
            repository.addTransaction(transaction)
                .onSuccess { transactionId ->
                    println("DEBUG: TransactionViewModel - Transaction saved to Firestore with ID: $transactionId")
                    
                    // Reload all transactions from Firestore to show updated data
                    loadTransactions()
                    
                    // If it's a recurring transaction, generate future occurrences
                    if (transaction.isRecurring && transaction.recurringPeriod != null) {
                        generateFutureRecurringTransactions(transaction)
                    }
                }
                .onFailure { exception ->
                    println("DEBUG: TransactionViewModel - Failed to save transaction to Firestore: ${exception.message}")
                    _error.value = "Failed to save transaction: ${exception.message}"
                }
            
            _isLoading.value = false
        }
    }
    
    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.updateTransaction(transaction)
                .onSuccess {
                    loadTransactions()
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun deleteTransaction(transactionId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.deleteTransaction(transactionId)
                .onSuccess {
                    loadTransactions()
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun clearAllData() {
        println("DEBUG: TransactionViewModel - Clearing all data")
        _transactions.value = emptyList()
        _error.value = null
    }
    
    // Debug method to manually query transactions by User ID
    fun loadTransactionsByUserId(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            println("DEBUG: TransactionViewModel - Manual query for user: $userId")
            
            repository.getTransactionsByUserId(userId)
                .onSuccess { transactions ->
                    println("DEBUG: TransactionViewModel - Manual query loaded ${transactions.size} transactions")
                    _transactions.value = transactions
                }
                .onFailure { exception ->
                    println("DEBUG: TransactionViewModel - Manual query failed: ${exception.message}")
                    _transactions.value = emptyList()
                    _error.value = "Manual query failed: ${exception.message}"
                }
            
            _isLoading.value = false
        }
    }
    
    fun getUpcomingRecurringTransactions(): List<Transaction> {
        val now = Date()
        return _transactions.value.filter { transaction ->
            transaction.isRecurring && 
            transaction.nextRecurringDate?.after(now) == true
        }
    }
    
    fun getTransactionsForDate(date: Date): List<Transaction> {
        return try {
            val calendar = Calendar.getInstance()
            calendar.time = date
            
            val targetYear = calendar.get(Calendar.YEAR)
            val targetMonth = calendar.get(Calendar.MONTH)
            val targetDay = calendar.get(Calendar.DAY_OF_MONTH)
            
            println("DEBUG: Getting transactions for date: $targetYear-$targetMonth-$targetDay")
            
            _transactions.value.filter { transaction ->
                try {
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
                    
                    val matches = dateMatches || recurringMatches
                    
                    if (matches) {
                        println("DEBUG: Found matching transaction: ${transaction.description} (recurring: ${recurringMatches})")
                    }
                    
                    matches
                } catch (e: Exception) {
                    println("DEBUG: Error processing transaction date: ${e.message}")
                    false
                }
            }
        } catch (e: Exception) {
            println("DEBUG: Error in getTransactionsForDate: ${e.message}")
            emptyList()
        }
    }
    
    private fun generateFutureRecurringTransactions(originalTransaction: Transaction) {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()
                calendar.time = originalTransaction.date
                
                // Generate only 1 week ahead of data to prevent crashes
                val maxOccurrences = when (originalTransaction.recurringPeriod) {
                    RecurringPeriod.DAILY -> 7 // Next 7 days
                    RecurringPeriod.WEEKLY -> 1 // Next 1 week
                    RecurringPeriod.MONTHLY -> 1 // Next 1 month
                    RecurringPeriod.YEARLY -> 1 // Next 1 year
                    null -> 0
                }
                
                repeat(maxOccurrences) { _ ->
                    // Calculate next occurrence date
                    when (originalTransaction.recurringPeriod) {
                        RecurringPeriod.DAILY -> calendar.add(Calendar.DAY_OF_MONTH, 1)
                        RecurringPeriod.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                        RecurringPeriod.MONTHLY -> calendar.add(Calendar.MONTH, 1)
                        RecurringPeriod.YEARLY -> calendar.add(Calendar.YEAR, 1)
                        null -> return@repeat
                    }
                    
                    val nextTransaction = originalTransaction.copy(
                        id = "", // Let Firestore generate new ID
                        date = calendar.time,
                        nextRecurringDate = calendar.time
                    )
                    
                    println("DEBUG: Adding future transaction: ${nextTransaction.description} for ${nextTransaction.date}")
                    
                    // Add the future transaction
                    repository.addTransaction(nextTransaction)
                        .onSuccess { transactionId ->
                            println("DEBUG: Future transaction saved with ID: $transactionId")
                        }
                        .onFailure { exception ->
                            println("DEBUG: Failed to save future transaction: ${exception.message}")
                        }
                }
            } catch (e: Exception) {
                println("DEBUG: Error generating future transactions: ${e.message}")
            }
        }
    }
    
    fun loadSavingGoal() {
        viewModelScope.launch {
            _isLoadingSavingGoal.value = true
            try {
                repository.getSavingGoal()
                    .onSuccess { savingGoal ->
                        _savingGoal.value = savingGoal
                    }
                    .onFailure { exception ->
                        println("DEBUG: Failed to load saving goal: ${exception.message}")
                    }
            } catch (e: Exception) {
                println("DEBUG: Error loading saving goal: ${e.message}")
            } finally {
                _isLoadingSavingGoal.value = false
            }
        }
    }
    
    fun saveSavingGoal(amount: Double, period: SavingGoalPeriod) {
        viewModelScope.launch {
            try {
                val savingGoal = SavingGoal(
                    amount = amount,
                    period = period,
                    userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                )
                
                repository.saveSavingGoal(savingGoal)
                    .onSuccess {
                        _savingGoal.value = savingGoal
                        println("DEBUG: Saving goal saved successfully")
                    }
                    .onFailure { exception ->
                        println("DEBUG: Failed to save saving goal: ${exception.message}")
                    }
            } catch (e: Exception) {
                println("DEBUG: Error saving saving goal: ${e.message}")
            }
        }
    }
    
    fun loadSpendingBudget() {
        viewModelScope.launch {
            _isLoadingSpendingBudget.value = true
            try {
                repository.getSpendingBudget()
                    .onSuccess { budgetData ->
                        _spendingBudget.value = budgetData
                    }
                    .onFailure { exception ->
                        println("DEBUG: Failed to load spending budget: ${exception.message}")
                    }
            } catch (e: Exception) {
                println("DEBUG: Error loading spending budget: ${e.message}")
            } finally {
                _isLoadingSpendingBudget.value = false
            }
        }
    }
    
    fun saveSpendingBudget(amount: Double, period: String) {
        viewModelScope.launch {
            try {
                repository.saveSpendingBudget(amount, period)
                    .onSuccess {
                        _spendingBudget.value = Pair(amount, period)
                        println("DEBUG: Spending budget saved successfully")
                    }
                    .onFailure { exception ->
                        println("DEBUG: Failed to save spending budget: ${exception.message}")
                    }
            } catch (e: Exception) {
                println("DEBUG: Error saving spending budget: ${e.message}")
            }
        }
    }
    
    fun getBudgetConditionStatus(): String {
        val budget = _spendingBudget.value
        if (budget == null || budget.first <= 0) return "NO_BUDGET"
        
        // Calculate budget based on period for current month
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)
        
        // Get current month transactions for more accurate budget comparison
        val monthlyTransactions = _transactions.value.filter { transaction ->
            val transactionCalendar = Calendar.getInstance()
            transactionCalendar.time = transaction.date
            transactionCalendar.get(Calendar.MONTH) == currentMonth && 
            transactionCalendar.get(Calendar.YEAR) == currentYear
        }
        
        val monthlyExpense = monthlyTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        
        // Calculate monthly spending budget based on period
        val monthlySpendingBudget = when (budget.second) {
            "WEEKLY" -> budget.first * 4 // Weekly budget * 4 weeks per month
            "MONTHLY" -> budget.first
            "QUARTERLY" -> budget.first / 3 // Quarterly budget / 3 months per quarter
            "YEARLY" -> budget.first / 12 // Yearly budget / 12 months
            else -> budget.first
        }
        
        // Compare actual spending with budget
        return if (monthlyExpense <= monthlySpendingBudget) "GOOD" else "BAD"
    }
}
