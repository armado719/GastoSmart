package com.tuapp.gastosmart.ui.lock

import android.content.Context
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

data class LockUiState(
    val isUnlocked: Boolean = false,
    val hasPinSet: Boolean = false,
    val input: String = "",
    val error: String? = null,
    val isSettingPin: Boolean = false
)

class LockViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LockUiState())
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    private val PREFS = "gastosmart_lock"
    private val KEY_PIN = "pin_hash"

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val hasPin = prefs.getString(KEY_PIN, null) != null
        _uiState.value = _uiState.value.copy(hasPinSet = hasPin, isUnlocked = !hasPin)
    }

    fun onDigit(digit: String) {
        val current = _uiState.value.input
        if (current.length < 6) {
            _uiState.value = _uiState.value.copy(input = current + digit, error = null)
        }
    }

    fun onDelete() {
        val current = _uiState.value.input
        if (current.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(input = current.dropLast(1), error = null)
        }
    }

    fun onUnlock(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val storedHash = prefs.getString(KEY_PIN, null) ?: return
        val inputHash = hash(_uiState.value.input)
        if (inputHash == storedHash) {
            _uiState.value = _uiState.value.copy(isUnlocked = true, input = "", error = null)
        } else {
            _uiState.value = _uiState.value.copy(input = "", error = "PIN incorrecto")
        }
    }

    fun startSettingPin() {
        _uiState.value = _uiState.value.copy(isSettingPin = true, input = "", error = null)
    }

    fun confirmSetPin(context: Context) {
        val pin = _uiState.value.input
        if (pin.length < 4) {
            _uiState.value = _uiState.value.copy(error = "El PIN debe tener al menos 4 dígitos")
            return
        }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PIN, hash(pin)).apply()
        _uiState.value = _uiState.value.copy(hasPinSet = true, isSettingPin = false, input = "", error = null)
    }

    fun removePin(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_PIN).apply()
        _uiState.value = _uiState.value.copy(hasPinSet = false, isUnlocked = true)
    }

    fun onBiometricSuccess() {
        _uiState.value = _uiState.value.copy(isUnlocked = true, error = null)
    }

    private fun hash(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
