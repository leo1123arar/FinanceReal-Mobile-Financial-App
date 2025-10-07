package com.example.financereal.data

data class Category(
    val id: String = "",
    val name: String = "",
    val icon: String = "",
    val color: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val userId: String = ""
)
