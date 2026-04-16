package com.tuapp.gastosmart.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.tuapp.gastosmart.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun getCurrentUser(): FirebaseUser? = authRepository.getCurrentUser()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        _uiState.value = AuthUiState(isLoading = true)
        authRepository.login(email, password) { success, error ->
            viewModelScope.launch(Dispatchers.Main) {
                _uiState.value = AuthUiState(isLoading = false, errorMessage = if (!success) error else null)
                if (success) onSuccess()
            }
        }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        _uiState.value = AuthUiState(isLoading = true)
        authRepository.register(email, password) { success, error ->
            viewModelScope.launch(Dispatchers.Main) {
                _uiState.value = AuthUiState(isLoading = false, errorMessage = if (!success) error else null)
                if (success) onSuccess()
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
