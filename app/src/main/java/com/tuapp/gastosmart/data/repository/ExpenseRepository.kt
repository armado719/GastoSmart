package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.Expense
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val firestoreManager: FirestoreManager = FirestoreManager()) {

    fun getExpenses(userId: String): Flow<List<Expense>> =
        firestoreManager.getExpenses(userId)

    fun addExpense(expense: Expense, onResult: (Boolean) -> Unit) {
        firestoreManager.addExpense(expense, onResult)
    }

    fun deleteExpense(expenseId: String, onResult: (Boolean) -> Unit) {
        firestoreManager.deleteExpense(expenseId, onResult)
    }
}
