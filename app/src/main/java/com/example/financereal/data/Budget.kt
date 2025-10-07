package com.example.financereal.data

data class Budget(
    val id: String = "",
    val categoryId: String = "",
    val amount: Double = 0.0,
    val spent: Double = 0.0,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val userId: String = ""
)

enum class BudgetPeriod {
    WEEKLY,
    MONTHLY,
    YEARLY
}
