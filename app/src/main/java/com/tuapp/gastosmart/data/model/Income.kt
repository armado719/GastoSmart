package com.tuapp.gastosmart.data.model

data class Income(
    val id: String = "",
    val description: String = "",
    val amount: Double = 0.0,
    val category: String = "Salario",
    val date: Long = System.currentTimeMillis(),
    val userId: String = ""
)
