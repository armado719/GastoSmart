package com.tuapp.gastosmart.data.model

data class RecurringExpense(
    val id: String = "",
    val description: String = "",
    val amount: Double = 0.0,
    val category: String = "Suscripciones",
    val dayOfMonth: Int = 1,
    val isActive: Boolean = true,
    val lastProcessedMonth: Int = -1,
    val lastProcessedYear: Int = -1,
    val userId: String = ""
)
