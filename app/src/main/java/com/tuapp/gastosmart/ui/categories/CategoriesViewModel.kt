package com.tuapp.gastosmart.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.CustomCategory
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.CustomCategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoriesUiState(
    val customCategories: List<CustomCategory> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class CategoriesViewModel(
    private val repo: CustomCategoryRepository = CustomCategoryRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    private val userId: String get() = authRepo.getCurrentUser()?.uid ?: ""

    val defaultCategories = listOf(
        "Comida" to "🍔", "Transporte" to "🚗", "Ocio" to "🎮",
        "Salud" to "💊", "Suscripciones" to "📺", "Ropa" to "👗",
        "Educación" to "📚", "Hogar" to "🏠", "Otros" to "📦"
    )

    val availableColors = listOf(
        "#FF6B6B", "#4ECDC4", "#FFE66D", "#95E1D3",
        "#F38181", "#6C63FF", "#FF9F43", "#AA8ED6",
        "#00D4AA", "#4FC3F7", "#FFB74D", "#CE93D8"
    )

    val availableEmojis = listOf(
        "🏋️", "✈️", "🎵", "🎨", "🐾", "💼", "🔧", "🌿",
        "🎁", "💻", "📱", "🍕", "☕", "🏖️", "💰", "🎯"
    )

    init {
        viewModelScope.launch {
            repo.getAll(userId).collect { cats ->
                _uiState.value = _uiState.value.copy(customCategories = cats, isLoading = false)
            }
        }
    }

    fun addCategory(name: String, emoji: String, colorHex: String) {
        if (name.isBlank()) return
        repo.add(CustomCategory(name = name, emoji = emoji, colorHex = colorHex, userId = userId)) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo guardar")
        }
    }

    fun deleteCategory(id: String) {
        repo.delete(id) { success ->
            if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar")
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
