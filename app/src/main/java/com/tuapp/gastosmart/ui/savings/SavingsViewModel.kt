package com.tuapp.gastosmart.ui.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.SavingsGoal
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.SavingsGoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class SavingsUiState(
    val goals: List<SavingsGoal> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class SavingsViewModel(
    private val repo: SavingsGoalRepository = SavingsGoalRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavingsUiState())
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    private val userId: String get() = authRepo.getCurrentUser()?.uid ?: ""

    val goalColors = listOf(
        "#00D4AA", "#4FC3F7", "#FFB74D", "#CE93D8",
        "#FF6B6B", "#4ECDC4", "#FFE66D", "#6C63FF"
    )

    init {
        viewModelScope.launch {
            repo.getAll(userId).collect { goals ->
                _uiState.value = _uiState.value.copy(goals = goals, isLoading = false)
            }
        }
    }

    fun addGoal(name: String, targetAmount: Double, targetDateMillis: Long, colorHex: String) {
        if (name.isBlank() || targetAmount <= 0) return
        repo.add(
            SavingsGoal(
                name = name,
                targetAmount = targetAmount,
                currentAmount = 0.0,
                targetDateMillis = targetDateMillis,
                colorHex = colorHex,
                userId = userId
            )
        ) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo guardar la meta")
        }
    }

    fun deposit(goal: SavingsGoal, amount: Double) {
        if (amount <= 0) return
        val updated = goal.copy(currentAmount = (goal.currentAmount + amount).coerceAtMost(goal.targetAmount))
        repo.update(updated) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo actualizar")
        }
    }

    fun deleteGoal(id: String) {
        repo.delete(id) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar")
        }
    }

    fun daysRemaining(targetDateMillis: Long): Int {
        val diff = targetDateMillis - System.currentTimeMillis()
        return (diff / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
