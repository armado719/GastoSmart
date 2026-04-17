package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.SavingsGoal
import kotlinx.coroutines.flow.Flow

class SavingsGoalRepository(private val fm: FirestoreManager = FirestoreManager()) {
    fun getAll(userId: String): Flow<List<SavingsGoal>> = fm.getSavingsGoals(userId)
    fun add(goal: SavingsGoal, onResult: (Boolean) -> Unit) = fm.addSavingsGoal(goal, onResult)
    fun update(goal: SavingsGoal, onResult: (Boolean) -> Unit) = fm.updateSavingsGoal(goal, onResult)
    fun delete(id: String, onResult: (Boolean) -> Unit) = fm.deleteSavingsGoal(id, onResult)
}
