package com.example.financereal.data

import java.util.Date

data class Transaction(
    val id: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val category: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val date: Date = Date(),
    val userId: String = "",
    val isRecurring: Boolean = false,
    val recurringPeriod: RecurringPeriod? = null,
    val nextRecurringDate: Date? = null,
    val attachmentUri: String? = null
)

enum class TransactionType {
    INCOME,
    EXPENSE
}
