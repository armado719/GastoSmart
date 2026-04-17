package com.tuapp.gastosmart.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    onSignOut: () -> Unit,
    onNavigateToRecurring: () -> Unit = {},
    onNavigateToCategories: () -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
    onNavigateToAccounts: () -> Unit = {},
    viewModel: ExpensesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showBottomSheet by remember { mutableStateOf(false) }
    var addingIncome by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Finanzas", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToAccounts) {
                        Icon(Icons.Default.AccountBalance, contentDescription = "Cuentas")
                    }
                    IconButton(onClick = onNavigateToScanner) {
                        Icon(Icons.Default.Receipt, contentDescription = "Escanear recibo")
                    }
                    IconButton(onClick = onNavigateToCategories) {
                        Icon(Icons.Default.Category, contentDescription = "Categorías")
                    }
                    IconButton(onClick = onNavigateToRecurring) {
                        Icon(Icons.Default.Repeat, contentDescription = "Recurrentes")
                    }
                    IconButton(onClick = { viewModel.signOut(); onSignOut() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallFloatingActionButton(
                    onClick = { addingIncome = true; showBottomSheet = true },
                    containerColor = Color(0xFF00D4AA),
                    contentColor = Color(0xFF0A1628)
                ) {
                    Icon(Icons.Default.TrendingUp, contentDescription = "Agregar ingreso")
                }
                ExtendedFloatingActionButton(
                    onClick = { addingIncome = false; showBottomSheet = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Gasto") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary row: Ingresos | Gastos | Balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    label = "Ingresos",
                    amount = uiState.totalIncomes,
                    color = Color(0xFF00D4AA),
                    icon = { Icon(Icons.Default.TrendingUp, null, tint = Color(0xFF00D4AA), modifier = Modifier.size(16.dp)) }
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    label = "Gastos",
                    amount = uiState.totalExpenses,
                    color = Color(0xFFFF6B6B),
                    icon = { Icon(Icons.Default.TrendingDown, null, tint = Color(0xFFFF6B6B), modifier = Modifier.size(16.dp)) }
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    label = "Balance",
                    amount = uiState.balance,
                    color = if (uiState.balance >= 0) Color(0xFF00D4AA) else Color(0xFFFF6B6B),
                    showSign = true
                )
            }

            // Smart alerts
            if (uiState.smartAlerts.isNotEmpty()) {
                uiState.smartAlerts.forEach { alert ->
                    SmartAlertBanner(message = alert.message, isWarning = alert.isWarning)
                }
            }

            Text("Últimos gastos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(uiState.expenses.sortedByDescending { it.date }, key = { it.id }) { expense ->
                    ExpenseItem(expense) { viewModel.deleteExpense(expense.id) }
                }
            }
        }
    }

    if (showBottomSheet) {
        AddTransactionSheet(
            isIncome = addingIncome,
            onDismiss = { showBottomSheet = false },
            onSave = { description, amount, category ->
                if (addingIncome) viewModel.addIncome(description, amount, category)
                else viewModel.addExpense(description, amount, category)
                showBottomSheet = false
            },
            isLoading = uiState.isLoading
        )
    }
}

@Composable
private fun SmartAlertBanner(message: String, isWarning: Boolean) {
    val bgColor = if (isWarning) Color(0xFF2A1F0A) else Color(0xFF2A0A0A)
    val borderColor = if (isWarning) Color(0xFFFFE66D) else Color(0xFFFF6B6B)
    val textColor = if (isWarning) Color(0xFFFFE66D) else Color(0xFFFF6B6B)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Default.Warning, null, tint = textColor, modifier = Modifier.size(16.dp))
        Text(message, fontSize = 12.sp, color = textColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier = Modifier,
    label: String,
    amount: Double,
    color: Color,
    icon: (@Composable () -> Unit)? = null,
    showSign: Boolean = false
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                icon?.invoke()
                Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
            val prefix = if (showSign && amount >= 0) "+" else ""
            Text(
                "$prefix$${"%.0f".format(amount)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    isIncome: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit,
    isLoading: Boolean
) {
    val sheetState = rememberModalBottomSheetState()
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    val expenseCategories = listOf("Comida", "Transporte", "Ocio", "Salud", "Suscripciones", "Ropa", "Educación", "Hogar", "Otros")
    val incomeCategories = listOf("Salario", "Freelance", "Inversiones", "Regalo", "Venta", "Otros")
    val categories = if (isIncome) incomeCategories else expenseCategories

    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (isIncome) "Nuevo Ingreso" else "Nuevo Gasto",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Monto ($)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.weight(1.2f)
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = { selectedCategory = item; expanded = false }
                            )
                        }
                    }
                }
            }
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (description.isNotBlank() && amt > 0) onSave(description, amt, selectedCategory)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                colors = if (isIncome)
                    ButtonDefaults.buttonColors(containerColor = Color(0xFF00D4AA), contentColor = Color(0xFF0A1628))
                else
                    ButtonDefaults.buttonColors()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit,
    isLoading: Boolean
) = AddTransactionSheet(isIncome = false, onDismiss = onDismiss, onSave = onSave, isLoading = isLoading)
