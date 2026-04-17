package com.tuapp.gastosmart.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class HistorialUiState(
    val allExpenses: List<Expense> = emptyList(),
    val filtered: List<Expense> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "Todas",
    val selectedMonth: Int = -1,
    val isLoading: Boolean = true
)

class HistorialViewModel(
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    val categories = listOf("Todas", "Comida", "Transporte", "Ocio", "Salud", "Suscripciones", "Ropa", "Educación", "Hogar", "Otros")

    val monthNames = listOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    )

    private val userId: String
        get() = authRepository.getCurrentUser()?.uid ?: ""

    init {
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            expenseRepository.getExpenses(userId).collect { expenses ->
                val sorted = expenses.sortedByDescending { it.date }
                _uiState.value = _uiState.value.copy(allExpenses = sorted, isLoading = false)
                applyFilters()
            }
        }
    }

    fun onSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    fun onCategorySelected(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        applyFilters()
    }

    fun onMonthSelected(month: Int) {
        _uiState.value = _uiState.value.copy(selectedMonth = if (_uiState.value.selectedMonth == month) -1 else month)
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        val cal = Calendar.getInstance()
        val filtered = state.allExpenses.filter { expense ->
            val matchesSearch = state.searchQuery.isBlank() ||
                expense.description.contains(state.searchQuery, ignoreCase = true) ||
                expense.category.contains(state.searchQuery, ignoreCase = true)

            val matchesCategory = state.selectedCategory == "Todas" ||
                expense.category.equals(state.selectedCategory, ignoreCase = true)

            val matchesMonth = if (state.selectedMonth == -1) true else {
                cal.timeInMillis = expense.date
                cal.get(Calendar.MONTH) == state.selectedMonth
            }

            matchesSearch && matchesCategory && matchesMonth
        }
        _uiState.value = state.copy(filtered = filtered)
    }
}
