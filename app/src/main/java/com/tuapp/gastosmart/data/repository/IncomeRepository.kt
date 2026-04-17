package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.Income
import kotlinx.coroutines.flow.Flow

class IncomeRepository(private val firestoreManager: FirestoreManager = FirestoreManager()) {

    fun getIncomes(userId: String): Flow<List<Income>> =
        firestoreManager.getIncomes(userId)

    fun addIncome(income: Income, onResult: (Boolean) -> Unit) {
        firestoreManager.addIncome(income, onResult)
    }
}
