package com.tuapp.gastosmart.ui.presupuestos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Budget
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.BudgetRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar

data class BudgetProgress(
    val budget: Budget,
    val spent: Double,
    val percentage: Float
)

data class PresupuestosUiState(
    val budgetProgressList: List<BudgetProgress> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class PresupuestosViewModel(
    private val budgetRepository: BudgetRepository = BudgetRepository(),
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PresupuestosUiState())
    val uiState: StateFlow<PresupuestosUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.getCurrentUser()?.uid ?: ""

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                budgetRepository.getBudgets(userId),
                expenseRepository.getExpenses(userId)
            ) { budgets, expenses ->
                val cal = Calendar.getInstance()
                val currentMonth = cal.get(Calendar.MONTH)
                val currentYear = cal.get(Calendar.YEAR)

                val monthExpenses = expenses.filter { expense ->
                    cal.timeInMillis = expense.date
                    cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
                }

                budgets.map { budget ->
                    val spent = monthExpenses
                        .filter { it.category.equals(budget.category, ignoreCase = true) }
                        .sumOf { it.amount }
                    val percentage = if (budget.limitAmount > 0)
                        (spent / budget.limitAmount).toFloat().coerceAtMost(1f)
                    else 0f
                    BudgetProgress(budget, spent, percentage)
                }.sortedByDescending { it.percentage }
            }.collect { list ->
                _uiState.value = _uiState.value.copy(budgetProgressList = list, isLoading = false)
            }
        }
    }

    fun addBudget(category: String, limitAmount: Double) {
        if (category.isBlank() || limitAmount <= 0) return
        budgetRepository.addBudget(
            Budget(category = category, limitAmount = limitAmount, userId = userId)
        ) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo guardar el presupuesto")
        }
    }

    fun deleteBudget(budgetId: String) {
        budgetRepository.deleteBudget(budgetId) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar el presupuesto")
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
