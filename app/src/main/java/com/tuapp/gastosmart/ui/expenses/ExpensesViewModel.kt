package com.tuapp.gastosmart.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExpensesUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ExpensesViewModel(
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpensesUiState())
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    val userEmail: String
        get() = authRepository.getCurrentUser()?.email ?: "Usuario"

    private val userId: String
        get() = authRepository.getCurrentUser()?.uid ?: ""

    init {
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            expenseRepository.getExpenses(userId).collect { expenses ->
                _uiState.value = _uiState.value.copy(expenses = expenses)
            }
        }
    }

    fun addExpense(description: String, amount: Double, category: String) {
        if (description.isBlank() || amount <= 0) return
        _uiState.value = _uiState.value.copy(isLoading = true)
        expenseRepository.addExpense(
            Expense(
                description = description,
                amount = amount,
                category = category,
                userId = userId
            )
        ) { success ->
            viewModelScope.launch(Dispatchers.Main) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (!success) "No se pudo guardar el gasto" else null
                )
            }
        }
    }

    fun deleteExpense(expenseId: String) {
        expenseRepository.deleteExpense(expenseId) { success ->
            viewModelScope.launch(Dispatchers.Main) {
                if (!success) {
                    _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar el gasto")
                }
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
