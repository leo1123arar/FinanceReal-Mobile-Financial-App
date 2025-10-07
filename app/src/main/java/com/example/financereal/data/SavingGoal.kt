package com.example.financereal.data

import java.util.*

data class SavingGoal(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val amount: Double,
    val period: SavingGoalPeriod,
    val createdAt: Date = Date(),
    val isActive: Boolean = true
)

enum class SavingGoalPeriod {
    DAILY, WEEKLY, MONTHLY, YEARLY
}
