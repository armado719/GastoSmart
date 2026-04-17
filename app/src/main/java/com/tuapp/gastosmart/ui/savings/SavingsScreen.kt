package com.tuapp.gastosmart.ui.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.gastosmart.data.model.SavingsGoal
import java.text.SimpleDateFormat
import java.util.*

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val NavyCardLight = Color(0xFF1A2F50)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

@Composable
fun SavingsScreen(vm: SavingsViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }
    var depositTarget by remember { mutableStateOf<SavingsGoal?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it); vm.clearError() }
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyBg)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Metas de Ahorro", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Toca una meta para abonar dinero", fontSize = 13.sp, color = TextSecondary)

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentTeal)
                }
            } else if (state.goals.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Savings, null, tint = TextSecondary, modifier = Modifier.size(52.dp))
                        Text("Sin metas de ahorro", color = TextSecondary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Toca + para crear tu primera meta", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.goals, key = { it.id }) { goal ->
                        GoalCard(
                            goal = goal,
                            daysRemaining = vm.daysRemaining(goal.targetDateMillis),
                            onClick = { depositTarget = goal },
                            onDelete = { vm.deleteGoal(goal.id) }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddSheet = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = AccentTeal,
            contentColor = Color(0xFF0A1628)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nueva meta")
        }

        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (showAddSheet) {
        AddGoalSheet(
            colors = vm.goalColors,
            onDismiss = { showAddSheet = false },
            onSave = { name, target, date, color ->
                vm.addGoal(name, target, date, color)
                showAddSheet = false
            }
        )
    }

    depositTarget?.let { goal ->
        DepositSheet(
            goal = goal,
            onDismiss = { depositTarget = null },
            onDeposit = { amt -> vm.deposit(goal, amt); depositTarget = null }
        )
    }
}

@Composable
private fun GoalCard(goal: SavingsGoal, daysRemaining: Int, onClick: () -> Unit, onDelete: () -> Unit) {
    val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    val color = parseColor(goal.colorHex)
    val pct = (progress * 100).toInt()
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX")).format(Date(goal.targetDateMillis))

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(goal.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Meta: $${"%.2f".format(goal.targetAmount)}", fontSize = 12.sp, color = TextSecondary)
                    Text("Vence: $dateStr · $daysRemaining días", fontSize = 11.sp, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$pct%", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = color,
                trackColor = NavyCardLight,
                strokeCap = StrokeCap.Round
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ahorrado: $${"%.2f".format(goal.currentAmount)}", fontSize = 13.sp, color = color, fontWeight = FontWeight.SemiBold)
                Text("Falta: $${"%.2f".format(goal.targetAmount - goal.currentAmount)}", fontSize = 13.sp, color = TextSecondary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalSheet(colors: List<String>, onDismiss: () -> Unit, onSave: (String, Double, Long, String) -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    var name by remember { mutableStateOf("") }
    var targetAmount by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(colors[0]) }
    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, 6) }
    var targetDateMillis by remember { mutableStateOf(cal.timeInMillis) }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX")).format(Date(targetDateMillis))

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = NavyCard) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Nueva Meta de Ahorro", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Nombre de la meta", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                colors = navyColors())

            OutlinedTextField(value = targetAmount, onValueChange = { targetAmount = it },
                label = { Text("Monto objetivo ($)", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = navyColors())

            // Date button
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyCardLight)
            ) {
                Text("Fecha límite: $dateStr", color = TextPrimary)
            }

            // Color picker
            Text("Color de la meta", fontSize = 13.sp, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                colors.forEach { hex ->
                    val c = parseColor(hex)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(if (hex == selectedColor) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                            .clickable { selectedColor = hex }
                    )
                }
            }

            Button(
                onClick = {
                    val amt = targetAmount.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && amt > 0) onSave(name, amt, targetDateMillis, selectedColor)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Crear Meta", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = targetDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { targetDateMillis = it }
                    showDatePicker = false
                }) { Text("OK", color = AccentTeal) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar", color = TextSecondary) }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepositSheet(goal: SavingsGoal, onDismiss: () -> Unit, onDeposit: (Double) -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    var amount by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = NavyCard) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Abonar a \"${goal.name}\"", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Ahorrado: $${"%.2f".format(goal.currentAmount)} / $${"%.2f".format(goal.targetAmount)}", fontSize = 13.sp, color = TextSecondary)

            OutlinedTextField(value = amount, onValueChange = { amount = it },
                label = { Text("Cantidad a abonar ($)", color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = navyColors())

            Button(
                onClick = { amount.toDoubleOrNull()?.let { if (it > 0) onDeposit(it) } },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Abonar", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

private fun parseColor(hex: String): Color {
    return try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Color(0xFF00D4AA) }
}

@Composable
private fun navyColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentTeal, unfocusedBorderColor = NavyCardLight,
    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = AccentTeal
)
