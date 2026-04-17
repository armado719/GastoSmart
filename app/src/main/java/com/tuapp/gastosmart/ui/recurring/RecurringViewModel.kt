package com.tuapp.gastosmart.ui.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.model.RecurringExpense
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import com.tuapp.gastosmart.data.repository.RecurringExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class RecurringUiState(
    val items: List<RecurringExpense> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class RecurringViewModel(
    private val recurringRepo: RecurringExpenseRepository = RecurringExpenseRepository(),
    private val expenseRepo: ExpenseRepository = ExpenseRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecurringUiState())
    val uiState: StateFlow<RecurringUiState> = _uiState.asStateFlow()

    private val userId: String get() = authRepo.getCurrentUser()?.uid ?: ""

    init {
        loadAndAutoApply()
    }

    private fun loadAndAutoApply() {
        viewModelScope.launch {
            recurringRepo.getAll(userId).collect { list ->
                _uiState.value = _uiState.value.copy(items = list, isLoading = false)
                autoApplyDue(list)
            }
        }
    }

    private fun autoApplyDue(list: List<RecurringExpense>) {
        val cal = Calendar.getInstance()
        val today = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH)
        val year = cal.get(Calendar.YEAR)

        list.filter { r ->
            r.isActive &&
            today >= r.dayOfMonth &&
            !(r.lastProcessedMonth == month && r.lastProcessedYear == year)
        }.forEach { r ->
            expenseRepo.addExpense(
                Expense(
                    description = r.description,
                    amount = r.amount,
                    category = r.category,
                    userId = userId
                )
            ) { success ->
                if (success) {
                    recurringRepo.update(
                        r.copy(lastProcessedMonth = month, lastProcessedYear = year)
                    ) {}
                }
            }
        }
    }

    fun addRecurring(description: String, amount: Double, category: String, dayOfMonth: Int) {
        if (description.isBlank() || amount <= 0) return
        recurringRepo.add(
            RecurringExpense(
                description = description,
                amount = amount,
                category = category,
                dayOfMonth = dayOfMonth,
                userId = userId
            )
        ) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo guardar")
        }
    }

    fun toggleActive(r: RecurringExpense) {
        recurringRepo.update(r.copy(isActive = !r.isActive)) {}
    }

    fun delete(id: String) {
        recurringRepo.delete(id) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar")
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
