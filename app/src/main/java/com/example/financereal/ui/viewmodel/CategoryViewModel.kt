package com.example.financereal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financereal.data.*
import com.example.financereal.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel : ViewModel() {
    private val repository = FinanceRepository()
    
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    // Single source of truth for default categories
    private val defaultCategories = listOf(
        Category(name = "Food", icon = "🍽️", color = "#FF6B6B", type = TransactionType.EXPENSE),
        Category(name = "Transport", icon = "🚗", color = "#4ECDC4", type = TransactionType.EXPENSE),
        Category(name = "Shopping", icon = "🛍️", color = "#45B7D1", type = TransactionType.EXPENSE),
        Category(name = "Entertainment", icon = "🎬", color = "#96CEB4", type = TransactionType.EXPENSE),
        Category(name = "Healthcare", icon = "🏥", color = "#FFEAA7", type = TransactionType.EXPENSE),
        Category(name = "Subscription", icon = "💳", color = "#FF8A80", type = TransactionType.EXPENSE),
        Category(name = "Salary", icon = "💰", color = "#DDA0DD", type = TransactionType.INCOME),
        Category(name = "Freelance", icon = "💼", color = "#98D8C8", type = TransactionType.INCOME),
        Category(name = "Investment", icon = "📈", color = "#F7DC6F", type = TransactionType.INCOME)
    )
    
    init {
        // Always show default categories first
        showDefaultCategories()
        // Try to load from Firebase, but keep defaults if it fails
        loadCategoriesFromFirebase()
        createDefaultCategories()
    }
    
    private fun showDefaultCategories() {
        _categories.value = defaultCategories
    }
    
    private fun createDefaultCategories() {
        viewModelScope.launch {
            // Add default categories if they don't exist
            repository.getCategories().onSuccess { existingCategories ->
                val existingNames = existingCategories.map { it.name }
                val newCategories = defaultCategories.filter { it.name !in existingNames }
                
                newCategories.forEach { category ->
                    repository.addCategory(category)
                }
            }.onFailure { exception ->
                // If user is not authenticated, keep default categories locally
                if (exception.message?.contains("not authenticated") == true) {
                    _categories.value = defaultCategories
                }
            }
        }
    }
    
    private fun loadCategoriesFromFirebase() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.getCategories()
                .onSuccess { categories ->
                    // Only update if we got categories from Firebase
                    if (categories.isNotEmpty()) {
                        _categories.value = categories
                    }
                    // If Firebase returns empty, keep the default categories
                }
                .onFailure { exception ->
                    // If user is not authenticated or any other error, keep default categories
                    // Don't override the default categories that were already set
                    _error.value = exception.message
                }
            
            _isLoading.value = false
        }
    }
    
    fun loadCategories() {
        // Public function that reloads categories
        showDefaultCategories()
        loadCategoriesFromFirebase()
    }
    
    fun addCategory(category: Category) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.addCategory(category)
                .onSuccess {
                    loadCategories() // Reload categories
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
}
