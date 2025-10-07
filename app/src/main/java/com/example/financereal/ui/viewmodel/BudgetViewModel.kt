package com.example.financereal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financereal.data.Budget
import com.example.financereal.data.BudgetPeriod
import com.example.financereal.data.Category
import com.example.financereal.data.Transaction
import com.example.financereal.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class BudgetViewModel : ViewModel() {
    private val repository = FinanceRepository()
    
    private val _budgets = MutableStateFlow<List<Budget>>(emptyList())
    val budgets: StateFlow<List<Budget>> = _budgets.asStateFlow()
    
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        loadBudgets()
        loadCategories()
        loadTransactions()
    }
    
    fun loadBudgets() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.getBudgets()
                .onSuccess { budgets ->
                    _budgets.value = budgets
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories()
                .onSuccess { categories ->
                    _categories.value = categories
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
        }
    }
    
    fun loadTransactions() {
        viewModelScope.launch {
            repository.getTransactions()
                .onSuccess { transactions ->
                    _transactions.value = transactions
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
        }
    }
    
    fun addBudget(budget: Budget) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.addBudget(budget)
                .onSuccess {
                    loadBudgets() // Reload budgets
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun calculateSpentAmount(categoryId: String, period: BudgetPeriod): Double {
        val now = Date()
        val transactions = _transactions.value.filter { transaction ->
            transaction.category == categoryId && isWithinPeriod(transaction.date, now, period)
        }
        return transactions.sumOf { it.amount }
    }
    
    private fun isWithinPeriod(transactionDate: Date, currentDate: Date, period: BudgetPeriod): Boolean {
        val calendar = Calendar.getInstance()
        calendar.time = currentDate
        
        when (period) {
            BudgetPeriod.WEEKLY -> {
                calendar.add(Calendar.WEEK_OF_YEAR, -1)
            }
            BudgetPeriod.MONTHLY -> {
                calendar.add(Calendar.MONTH, -1)
            }
            BudgetPeriod.YEARLY -> {
                calendar.add(Calendar.YEAR, -1)
            }
        }
        
        return transactionDate.after(calendar.time) || transactionDate.equals(calendar.time)
    }
    
    fun getBudgetProgress(budget: Budget): Float {
        val spent = calculateSpentAmount(budget.categoryId, budget.period)
        return if (budget.amount > 0) (spent / budget.amount).toFloat() else 0f
    }
    
    fun clearError() {
        _error.value = null
    }
}
