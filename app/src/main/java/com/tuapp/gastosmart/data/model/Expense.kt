package com.tuapp.gastosmart.data.model

data class Expense(
    val id: String = "",
    val description: String = "",
    val amount: Double = 0.0,
    val category: String = "Otros",
    val date: Long = System.currentTimeMillis(),
    val userId: String = ""
)
