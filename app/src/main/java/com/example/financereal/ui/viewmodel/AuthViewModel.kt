package com.example.financereal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financereal.data.User
import com.example.financereal.repository.FinanceRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val repository = FinanceRepository()
    
    private val _user = MutableStateFlow<FirebaseUser?>(null)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        _user.value = auth.currentUser
        
        // Listen for auth state changes
        auth.addAuthStateListener { firebaseAuth ->
            _user.value = firebaseAuth.currentUser
        }
    }
    
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                _user.value = result.user
                
                // Create user profile if it doesn't exist
                result.user?.let { firebaseUser ->
                    repository.getUser(firebaseUser.uid).onSuccess { user ->
                        if (user == null) {
                            val newUser = User(
                                id = firebaseUser.uid,
                                email = firebaseUser.email ?: "",
                                name = firebaseUser.displayName ?: "User"
                            )
                            repository.createUser(newUser)
                        }
                    }
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
            
            _isLoading.value = false
        }
    }
    
    fun signUp(email: String, password: String, name: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                
                // Update Firebase user's display name
                result.user?.let { firebaseUser ->
                    val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()
                    firebaseUser.updateProfile(profileUpdates).await()
                    
                    // Create user profile in Firestore
                    val newUser = User(
                        id = firebaseUser.uid,
                        email = firebaseUser.email ?: "",
                        name = name
                    )
                    repository.createUser(newUser)
                    
                    // Update the user state
                    _user.value = firebaseUser
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
            
            _isLoading.value = false
        }
    }
    
    fun signInAnonymously() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val result = auth.signInAnonymously().await()
                _user.value = result.user
                
                // Create user profile for anonymous user
                result.user?.let { firebaseUser ->
                    val newUser = User(
                        id = firebaseUser.uid,
                        email = "anonymous@demo.com",
                        name = "Demo User"
                    )
                    repository.createUser(newUser)
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
            
            _isLoading.value = false
        }
    }
    
    fun signOut() {
        auth.signOut()
        _user.value = null
    }
    
    fun clearError() {
        _error.value = null
    }
}
