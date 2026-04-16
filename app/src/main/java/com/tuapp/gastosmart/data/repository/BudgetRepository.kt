package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.Budget
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val firestoreManager: FirestoreManager = FirestoreManager()) {

    fun getBudgets(userId: String): Flow<List<Budget>> =
        firestoreManager.getBudgets(userId)

    fun addBudget(budget: Budget, onResult: (Boolean) -> Unit) {
        firestoreManager.addBudget(budget, onResult)
    }

    fun deleteBudget(budgetId: String, onResult: (Boolean) -> Unit) {
        firestoreManager.deleteBudget(budgetId, onResult)
    }
}
