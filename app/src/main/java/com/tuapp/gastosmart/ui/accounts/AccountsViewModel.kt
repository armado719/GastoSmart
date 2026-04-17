package com.tuapp.gastosmart.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Account
import com.tuapp.gastosmart.data.repository.AccountRepository
import com.tuapp.gastosmart.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AccountsUiState(
    val accounts: List<Account> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class AccountsViewModel(
    private val repo: AccountRepository = AccountRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountsUiState())
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    private val userId: String get() = authRepo.getCurrentUser()?.uid ?: ""

    val accountTypes = listOf("Efectivo", "Débito", "Crédito", "Ahorro", "Inversión")

    val accountColors = listOf(
        "#00D4AA", "#4FC3F7", "#FF6B6B", "#FFB74D",
        "#CE93D8", "#4ECDC4", "#FFE66D", "#6C63FF"
    )

    init {
        viewModelScope.launch {
            repo.getAll(userId).collect { accounts ->
                _uiState.value = _uiState.value.copy(accounts = accounts, isLoading = false)
            }
        }
    }

    fun addAccount(name: String, type: String, colorHex: String) {
        if (name.isBlank()) return
        repo.add(Account(name = name, type = type, colorHex = colorHex, userId = userId)) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo guardar la cuenta")
        }
    }

    fun deleteAccount(id: String) {
        repo.delete(id) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar")
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(errorMessage = null) }
}
