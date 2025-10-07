package com.example.financereal.repository

import com.example.financereal.data.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*
import java.time.ZoneId
import java.time.ZonedDateTime

class FinanceRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    // Thailand timezone (GMT+7)
    private val thailandZone = ZoneId.of("Asia/Bangkok")
    
    private val currentUserId: String?
        get() = auth.currentUser?.uid
    
    // Convert Date to Thailand timezone
    private fun convertToThailandTime(date: Date): Date {
        val instant = date.toInstant()
        val thailandTime = instant.atZone(thailandZone)
        return Date.from(thailandTime.toInstant())
    }
    
    // Convert Thailand timezone Date to UTC for Firestore storage
    private fun convertToUTCForStorage(date: Date): Date {
        val instant = date.toInstant()
        val thailandTime = instant.atZone(thailandZone)
        val utcTime = thailandTime.withZoneSameInstant(ZoneId.of("UTC"))
        return Date.from(utcTime.toInstant())
    }
    
    // Transaction operations
    suspend fun addTransaction(transaction: Transaction): Result<String> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("User not authenticated"))
            println("DEBUG: FinanceRepository - Adding transaction for user: $userId")
            println("DEBUG: FinanceRepository - Transaction details: ${transaction.description} - ${transaction.amount}")
            
            // Convert transaction date to Thailand timezone for storage
            val transactionWithUserAndTimezone = transaction.copy(
                userId = userId,
                date = convertToUTCForStorage(transaction.date),
                nextRecurringDate = transaction.nextRecurringDate?.let { convertToUTCForStorage(it) }
            )
            
            val docRef = firestore.collection("transactions").add(transactionWithUserAndTimezone).await()
            println("DEBUG: FinanceRepository - Transaction saved with ID: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            println("DEBUG: FinanceRepository - Error adding transaction: ${e.message}")
            Result.failure(e)
        }
    }
    
    suspend fun getTransactions(): Result<List<Transaction>> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("User not authenticated"))
            println("DEBUG: FinanceRepository - Loading transactions for user: $userId")
            println("DEBUG: FinanceRepository - Current user authenticated: ${auth.currentUser != null}")
            println("DEBUG: FinanceRepository - Current user email: ${auth.currentUser?.email}")
            
            val snapshot = firestore.collection("transactions")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            println("DEBUG: FinanceRepository - Found ${snapshot.documents.size} documents in Firestore")
            
            // Debug: Print all document IDs and userIds
            snapshot.documents.forEachIndexed { index, doc ->
                val data = doc.data
                val docUserId = data?.get("userId") as? String
                val description = data?.get("description") as? String
                val attachmentUri = data?.get("attachmentUri") as? String
                println("DEBUG: FinanceRepository - Document $index: ID=${doc.id}, userId=$docUserId, description=$description, attachmentUri=$attachmentUri")
            }
            
            val transactions = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val transaction = Transaction(
                        id = doc.id,
                        amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,
                        description = data["description"] as? String ?: "",
                        category = data["category"] as? String ?: "",
                        type = TransactionType.valueOf(data["type"] as? String ?: "EXPENSE"),
                        date = convertToThailandTime((data["date"] as? com.google.firebase.Timestamp)?.toDate() ?: Date()),
                        userId = data["userId"] as? String ?: "",
                        isRecurring = data["isRecurring"] as? Boolean ?: false,
                        recurringPeriod = (data["recurringPeriod"] as? String)?.let { 
                            try { RecurringPeriod.valueOf(it) } catch (e: Exception) { null }
                        },
                        nextRecurringDate = (data["nextRecurringDate"] as? com.google.firebase.Timestamp)?.toDate()?.let { convertToThailandTime(it) },
                        attachmentUri = data["attachmentUri"] as? String
                    )
                    println("DEBUG: FinanceRepository - Loaded transaction: ${transaction.description} - ${transaction.amount} - userId: ${transaction.userId} - attachmentUri: ${transaction.attachmentUri}")
                    transaction
                } catch (e: Exception) {
                    println("DEBUG: FinanceRepository - Error parsing transaction: ${e.message}")
                    null
                }
            }
            
            println("DEBUG: FinanceRepository - Successfully loaded ${transactions.size} transactions")
            Result.success(transactions)
        } catch (e: Exception) {
            println("DEBUG: FinanceRepository - Error loading transactions: ${e.message}")
            println("DEBUG: FinanceRepository - Error stack trace: ${e.stackTraceToString()}")
            Result.failure(e)
        }
    }
    
    suspend fun updateTransaction(transaction: Transaction): Result<Unit> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("User not authenticated"))
            val transactionWithUser = transaction.copy(userId = userId)
            firestore.collection("transactions").document(transaction.id)
                .set(transactionWithUser)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteTransaction(transactionId: String): Result<Unit> {
        return try {
            firestore.collection("transactions").document(transactionId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Debug method to query transactions by any User ID
    suspend fun getTransactionsByUserId(userId: String): Result<List<Transaction>> {
        return try {
            println("DEBUG: FinanceRepository - Manual query for user: $userId")
            
            val snapshot = firestore.collection("transactions")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            println("DEBUG: FinanceRepository - Manual query found ${snapshot.documents.size} documents")
            
            // Debug: Print all document IDs and userIds
            snapshot.documents.forEachIndexed { index, doc ->
                val data = doc.data
                val docUserId = data?.get("userId") as? String
                val description = data?.get("description") as? String
                println("DEBUG: FinanceRepository - Manual Document $index: ID=${doc.id}, userId=$docUserId, description=$description")
            }
            
            val transactions = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val transaction = Transaction(
                        id = doc.id,
                        amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,
                        description = data["description"] as? String ?: "",
                        category = data["category"] as? String ?: "",
                        type = TransactionType.valueOf(data["type"] as? String ?: "EXPENSE"),
                        date = convertToThailandTime((data["date"] as? com.google.firebase.Timestamp)?.toDate() ?: Date()),
                        userId = data["userId"] as? String ?: "",
                        isRecurring = data["isRecurring"] as? Boolean ?: false,
                        recurringPeriod = (data["recurringPeriod"] as? String)?.let { 
                            try { RecurringPeriod.valueOf(it) } catch (e: Exception) { null }
                        },
                        nextRecurringDate = (data["nextRecurringDate"] as? com.google.firebase.Timestamp)?.toDate()?.let { convertToThailandTime(it) }
                    )
                    println("DEBUG: FinanceRepository - Manual loaded transaction: ${transaction.description} - ${transaction.amount} - userId: ${transaction.userId}")
                    transaction
                } catch (e: Exception) {
                    println("DEBUG: FinanceRepository - Manual error parsing transaction: ${e.message}")
                    null
                }
            }
            
            println("DEBUG: FinanceRepository - Manual query successfully loaded ${transactions.size} transactions")
            Result.success(transactions)
        } catch (e: Exception) {
            println("DEBUG: FinanceRepository - Manual query error: ${e.message}")
            println("DEBUG: FinanceRepository - Manual query stack trace: ${e.stackTraceToString()}")
            Result.failure(e)
        }
    }
    
    // Category operations
    suspend fun addCategory(category: Category): Result<String> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("User not authenticated"))
            val categoryWithUser = category.copy(userId = userId)
            val docRef = firestore.collection("categories").add(categoryWithUser).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCategories(): Result<List<Category>> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("User not authenticated"))
            val snapshot = firestore.collection("categories")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val categories = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    Category(
                        id = doc.id,
                        name = data["name"] as? String ?: "",
                        icon = data["icon"] as? String ?: "",
                        color = data["color"] as? String ?: "",
                        type = TransactionType.valueOf(data["type"] as? String ?: "EXPENSE"),
                        userId = data["userId"] as? String ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Budget operations
    suspend fun addBudget(budget: Budget): Result<String> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("User not authenticated"))
            val budgetWithUser = budget.copy(userId = userId)
            val docRef = firestore.collection("budgets").add(budgetWithUser).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getBudgets(): Result<List<Budget>> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("User not authenticated"))
            val snapshot = firestore.collection("budgets")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val budgets = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    Budget(
                        id = doc.id,
                        categoryId = data["categoryId"] as? String ?: "",
                        amount = (data["amount"] as? Number)?.toDouble() ?: 0.0,
                        spent = (data["spent"] as? Number)?.toDouble() ?: 0.0,
                        period = BudgetPeriod.valueOf(data["period"] as? String ?: "MONTHLY"),
                        userId = data["userId"] as? String ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }
            Result.success(budgets)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // User operations
    suspend fun createUser(user: User): Result<String> {
        return try {
            firestore.collection("users").document(user.id).set(user).await()
            Result.success(user.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUser(userId: String): Result<User?> {
        return try {
            val doc = firestore.collection("users").document(userId).get().await()
            if (doc.exists()) {
                val data = doc.data
                val user = User(
                    id = doc.id,
                    email = data?.get("email") as? String ?: "",
                    name = data?.get("name") as? String ?: "",
                     currency = data?.get("currency") as? String ?: "THB",
                    createdAt = (data?.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis()
                )
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getSavingGoal(): Result<SavingGoal?> {
        return try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                return Result.success(null)
            }
            
            val docRef = firestore.collection("savingGoals").document(user.uid)
            val document = docRef.get().await()
            
            if (document.exists()) {
                val data = document.data
                val savingGoal = SavingGoal(
                    id = document.id,
                    userId = data?.get("userId") as? String ?: "",
                    amount = (data?.get("amount") as? Number)?.toDouble() ?: 0.0,
                    period = SavingGoalPeriod.valueOf(data?.get("period") as? String ?: "MONTHLY"),
                    createdAt = Date((data?.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis()),
                    isActive = data?.get("isActive") as? Boolean ?: true
                )
                Result.success(savingGoal)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun saveSavingGoal(savingGoal: SavingGoal): Result<Unit> {
        return try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                return Result.failure(Exception("User not authenticated"))
            }
            
            val data = hashMapOf(
                "userId" to savingGoal.userId,
                "amount" to savingGoal.amount,
                "period" to savingGoal.period.name,
                "createdAt" to savingGoal.createdAt.time,
                "isActive" to savingGoal.isActive
            )
            
            firestore.collection("savingGoals").document(user.uid).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getSpendingBudget(): Result<Pair<Double, String>> {
        return try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                return Result.failure(Exception("User not authenticated"))
            }
            
            val document = firestore.collection("spendingBudgets").document(user.uid).get().await()
            
            if (document.exists()) {
                val amount = document.getDouble("amount") ?: 0.0
                val period = document.getString("period") ?: "MONTHLY"
                Result.success(Pair(amount, period))
            } else {
                Result.success(Pair(0.0, "MONTHLY"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun saveSpendingBudget(amount: Double, period: String): Result<Unit> {
        return try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                println("DEBUG: FinanceRepository - User not authenticated for spending budget")
                return Result.failure(Exception("User not authenticated"))
            }
            
            println("DEBUG: FinanceRepository - Saving spending budget for user: ${user.uid}")
            println("DEBUG: FinanceRepository - Budget amount: $amount, period: $period")
            
            val data = hashMapOf(
                "userId" to user.uid,
                "amount" to amount,
                "period" to period,
                "createdAt" to System.currentTimeMillis(),
                "isActive" to true
            )
            
            println("DEBUG: FinanceRepository - Budget data to save: $data")
            
            firestore.collection("spendingBudgets").document(user.uid).set(data).await()
            println("DEBUG: FinanceRepository - Spending budget saved successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            println("DEBUG: FinanceRepository - Error saving spending budget: ${e.message}")
            println("DEBUG: FinanceRepository - Error stack trace: ${e.stackTraceToString()}")
            Result.failure(e)
        }
    }
}
