package com.tuapp.gastosmart.ui.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.gastosmart.data.model.Account

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val NavyCardLight = Color(0xFF1A2F50)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

private val typeIcons = mapOf(
    "Efectivo" to "💵", "Débito" to "💳", "Crédito" to "🏦",
    "Ahorro" to "🐷", "Inversión" to "📈"
)

@Composable
fun AccountsScreen(onBack: () -> Unit, vm: AccountsViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var showSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it); vm.clearError() }
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyBg)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = AccentTeal)
                }
                Column {
                    Text("Mis Cuentas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Efectivo, tarjetas y más", fontSize = 12.sp, color = TextSecondary)
                }
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentTeal)
                }
            } else if (state.accounts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AccountBalance, null, tint = TextSecondary, modifier = Modifier.size(52.dp))
                        Text("Sin cuentas configuradas", color = TextSecondary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Toca + para agregar efectivo, tarjeta, etc.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.accounts, key = { it.id }) { account ->
                        AccountCard(account = account, onDelete = { vm.deleteAccount(account.id) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { showSheet = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = AccentTeal, contentColor = Color(0xFF0A1628)
        ) { Icon(Icons.Default.Add, contentDescription = "Nueva cuenta") }

        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (showSheet) {
        AddAccountSheet(
            types = vm.accountTypes,
            colors = vm.accountColors,
            onDismiss = { showSheet = false },
            onSave = { name, type, color -> vm.addAccount(name, type, color); showSheet = false }
        )
    }
}

@Composable
private fun AccountCard(account: Account, onDelete: () -> Unit) {
    val color = try { Color(android.graphics.Color.parseColor(account.colorHex)) } catch (e: Exception) { AccentTeal }
    val emoji = typeIcons[account.type] ?: "💰"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) { Text(emoji, fontSize = 22.sp) }
                Column {
                    Text(account.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(account.type, fontSize = 12.sp, color = TextSecondary)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAccountSheet(
    types: List<String>, colors: List<String>,
    onDismiss: () -> Unit, onSave: (String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(types[0]) }
    var selectedColor by remember { mutableStateOf(colors[0]) }
    var typeExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = NavyCard) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Nueva Cuenta", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Nombre (ej: BBVA Débito)", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentTeal, unfocusedBorderColor = NavyCardLight,
                    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = AccentTeal)
            )

            ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) {
                OutlinedTextField(
                    value = selectedType, onValueChange = {}, readOnly = true,
                    label = { Text("Tipo de cuenta", color = TextSecondary) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTeal, unfocusedBorderColor = NavyCardLight,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = AccentTeal)
                )
                ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }, containerColor = NavyCard) {
                    types.forEach { t ->
                        DropdownMenuItem(
                            text = { Text("${typeIcons[t] ?: "💰"} $t", color = TextPrimary) },
                            onClick = { selectedType = t; typeExpanded = false }
                        )
                    }
                }
            }

            Text("Color", fontSize = 13.sp, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                colors.forEach { hex ->
                    val c = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { AccentTeal }
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(c)
                            .then(if (hex == selectedColor) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                            .clickable { selectedColor = hex }
                    )
                }
            }

            Button(
                onClick = { if (name.isNotBlank()) onSave(name, selectedType, selectedColor) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Crear Cuenta", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}
