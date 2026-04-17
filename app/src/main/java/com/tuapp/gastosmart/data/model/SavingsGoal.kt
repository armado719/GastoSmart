package com.tuapp.gastosmart.data.model

data class SavingsGoal(
    val id: String = "",
    val name: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val targetDateMillis: Long = 0L,
    val colorHex: String = "#00D4AA",
    val userId: String = ""
)
