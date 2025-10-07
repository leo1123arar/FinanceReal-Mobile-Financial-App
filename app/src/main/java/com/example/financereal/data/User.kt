package com.example.financereal.data

data class User(
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val currency: String = "THB",
    val createdAt: Long = System.currentTimeMillis()
)
