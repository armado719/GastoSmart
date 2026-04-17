package com.tuapp.gastosmart.ui.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val NavyCardLight = Color(0xFF1A2F50)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

@Composable
fun LockScreen(onUnlocked: () -> Unit, vm: LockViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { vm.init(context) }
    LaunchedEffect(state.isUnlocked) { if (state.isUnlocked) onUnlocked() }

    Box(
        modifier = Modifier.fillMaxSize().background(NavyBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                if (state.isSettingPin) "Crear PIN" else "GastoSmart",
                fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AccentTeal
            )
            Text(
                if (state.isSettingPin) "Elige un PIN de 4-6 dígitos"
                else "Ingresa tu PIN",
                fontSize = 14.sp, color = TextSecondary
            )

            // PIN dots
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val totalDots = if (state.isSettingPin) 6 else (
                    if (state.hasPinSet) 6 else 4
                )
                repeat(6) { i ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(
                                if (i < state.input.length) AccentTeal
                                else NavyCardLight
                            )
                    )
                }
            }

            // Error
            state.error?.let {
                Text(it, fontSize = 13.sp, color = Color(0xFFFF6B6B))
            }

            // Keypad
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("bio", "0", "del")
                ).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "del" -> KeypadButton(content = {
                                    Icon(Icons.Default.Backspace, null, tint = TextPrimary, modifier = Modifier.size(22.dp))
                                }) { vm.onDelete() }
                                "bio" -> KeypadButton(content = {
                                    Icon(Icons.Default.Fingerprint, null, tint = AccentTeal, modifier = Modifier.size(26.dp))
                                }) { launchBiometric(context, vm) }
                                else -> KeypadButton(content = {
                                    Text(key, fontSize = 22.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                }) {
                                    vm.onDigit(key)
                                    if (!state.isSettingPin && state.input.length + 1 >= 4) {
                                        vm.onUnlock(context)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Action button
            if (state.isSettingPin) {
                Button(
                    onClick = { vm.confirmSetPin(context) },
                    enabled = state.input.length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirmar PIN", fontWeight = FontWeight.Bold)
                }
            } else if (!state.hasPinSet) {
                TextButton(onClick = { vm.startSettingPin() }) {
                    Text("Configurar PIN de seguridad", color = AccentTeal)
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(content: @Composable () -> Unit, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(75.dp),
        shape = CircleShape,
        color = Color(0xFF112240),
        tonalElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

private fun launchBiometric(context: android.content.Context, vm: LockViewModel) {
    val activity = context as? FragmentActivity ?: return
    val executor = ContextCompat.getMainExecutor(context)
    val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            vm.onBiometricSuccess()
        }
    })
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Desbloquear GastoSmart")
        .setSubtitle("Usa tu huella dactilar")
        .setNegativeButtonText("Usar PIN")
        .build()
    prompt.authenticate(info)
}
