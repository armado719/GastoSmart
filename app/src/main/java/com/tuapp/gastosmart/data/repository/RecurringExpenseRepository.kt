package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.RecurringExpense
import kotlinx.coroutines.flow.Flow

class RecurringExpenseRepository(private val fm: FirestoreManager = FirestoreManager()) {
    fun getAll(userId: String): Flow<List<RecurringExpense>> = fm.getRecurringExpenses(userId)
    fun add(r: RecurringExpense, onResult: (Boolean) -> Unit) = fm.addRecurringExpense(r, onResult)
    fun update(r: RecurringExpense, onResult: (Boolean) -> Unit) = fm.updateRecurringExpense(r, onResult)
    fun delete(id: String, onResult: (Boolean) -> Unit) = fm.deleteRecurringExpense(id, onResult)
}
