package com.tuapp.gastosmart.ui.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.gastosmart.data.model.RecurringExpense

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val NavyCardLight = Color(0xFF1A2F50)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

private val categories = listOf(
    "Suscripciones", "Renta", "Servicios", "Comida", "Transporte",
    "Salud", "Educación", "Hogar", "Otros"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringScreen(onBack: () -> Unit, vm: RecurringViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var showSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it); vm.clearError() }
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyBg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = AccentTeal)
                }
                Column {
                    Text("Gastos Recurrentes", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Se registran automáticamente cada mes", fontSize = 12.sp, color = TextSecondary)
                }
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentTeal)
                }
            } else if (state.items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Repeat, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Text("Sin gastos recurrentes", color = TextSecondary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Toca + para agregar suscripciones o pagos fijos", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.items, key = { it.id }) { item ->
                        RecurringCard(item = item, onToggle = { vm.toggleActive(item) }, onDelete = { vm.delete(item.id) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { showSheet = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = AccentTeal,
            contentColor = Color(0xFF0A1628)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Agregar recurrente")
        }

        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (showSheet) {
        AddRecurringSheet(
            onDismiss = { showSheet = false },
            onSave = { desc, amt, cat, day -> vm.addRecurring(desc, amt, cat, day); showSheet = false }
        )
    }
}

@Composable
private fun RecurringCard(item: RecurringExpense, onToggle: () -> Unit, onDelete: () -> Unit) {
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(NavyCardLight, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("día\n${item.dayOfMonth}", fontSize = 10.sp, color = AccentTeal, fontWeight = FontWeight.Bold, lineHeight = 13.sp)
                }
                Column {
                    Text(item.description, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("${item.category} · cada mes", fontSize = 12.sp, color = TextSecondary)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$${"%.2f".format(item.amount)}", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    color = if (item.isActive) AccentTeal else TextSecondary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = item.isActive,
                        onCheckedChange = { onToggle() },
                        modifier = Modifier.size(32.dp),
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0A1628), checkedTrackColor = AccentTeal)
                    )
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRecurringSheet(onDismiss: () -> Unit, onSave: (String, Double, String, Int) -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dayOfMonth by remember { mutableStateOf("1") }
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var expanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = NavyCard) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Nuevo Gasto Recurrente", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

            OutlinedTextField(value = description, onValueChange = { description = it },
                label = { Text("Descripción (ej: Netflix)", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = navyTextFieldColors())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = amount, onValueChange = { amount = it },
                    label = { Text("Monto ($)", color = TextSecondary) },
                    modifier = Modifier.weight(1f), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = navyTextFieldColors())

                OutlinedTextField(value = dayOfMonth, onValueChange = { dayOfMonth = it.filter { c -> c.isDigit() } },
                    label = { Text("Día del mes", color = TextSecondary) },
                    modifier = Modifier.weight(0.8f), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = navyTextFieldColors())
            }

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(value = selectedCategory, onValueChange = {}, readOnly = true,
                    label = { Text("Categoría", color = TextSecondary) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(), colors = navyTextFieldColors())
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = NavyCard) {
                    categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat, color = TextPrimary) },
                            onClick = { selectedCategory = cat; expanded = false })
                    }
                }
            }

            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    val day = dayOfMonth.toIntOrNull()?.coerceIn(1, 28) ?: 1
                    if (description.isNotBlank() && amt > 0) onSave(description, amt, selectedCategory, day)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun navyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentTeal, unfocusedBorderColor = NavyCardLight,
    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = AccentTeal
)
