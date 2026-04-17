package com.tuapp.gastosmart.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.model.Income
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import com.tuapp.gastosmart.data.repository.IncomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ExpensesUiState(
    val expenses: List<Expense> = emptyList(),
    val incomes: List<Income> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val totalExpenses: Double get() = expenses.sumOf { it.amount }
    val totalIncomes: Double get() = incomes.sumOf { it.amount }
    val balance: Double get() = totalIncomes - totalExpenses
}

class ExpensesViewModel(
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val incomeRepository: IncomeRepository = IncomeRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpensesUiState())
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    val userEmail: String
        get() = authRepository.getCurrentUser()?.email ?: "Usuario"

    private val userId: String
        get() = authRepository.getCurrentUser()?.uid ?: ""

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                expenseRepository.getExpenses(userId),
                incomeRepository.getIncomes(userId)
            ) { expenses, incomes ->
                Pair(expenses, incomes)
            }.collect { (expenses, incomes) ->
                _uiState.value = _uiState.value.copy(expenses = expenses, incomes = incomes)
            }
        }
    }

    fun addExpense(description: String, amount: Double, category: String) {
        if (description.isBlank() || amount <= 0) return
        _uiState.value = _uiState.value.copy(isLoading = true)
        expenseRepository.addExpense(
            Expense(description = description, amount = amount, category = category, userId = userId)
        ) { success ->
            viewModelScope.launch(Dispatchers.Main) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (!success) "No se pudo guardar el gasto" else null
                )
            }
        }
    }

    fun addIncome(description: String, amount: Double, category: String) {
        if (description.isBlank() || amount <= 0) return
        _uiState.value = _uiState.value.copy(isLoading = true)
        incomeRepository.addIncome(
            Income(description = description, amount = amount, category = category, userId = userId)
        ) { success ->
            viewModelScope.launch(Dispatchers.Main) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (!success) "No se pudo guardar el ingreso" else null
                )
            }
        }
    }

    fun deleteExpense(expenseId: String) {
        expenseRepository.deleteExpense(expenseId) { success ->
            viewModelScope.launch(Dispatchers.Main) {
                if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar el gasto")
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
