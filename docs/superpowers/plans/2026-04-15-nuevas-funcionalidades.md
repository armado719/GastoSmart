# Nuevas Funcionalidades GastoSmart Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Agregar navegación bottom nav, gráficas por categoría, presupuestos con alertas de color y búsqueda/historial con filtros a GastoSmart.

**Architecture:** Se introduce `navigation-compose` con un `NavHost` de 4 rutas. Cada pantalla nueva tiene su propio ViewModel que consume los repositorios existentes. Las gráficas se implementan con Canvas nativo de Compose (sin librería externa). Los presupuestos usan `combine()` de dos Flows para cruzar gastos y límites en tiempo real.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Navigation Compose 2.7.7, Firebase Firestore, kotlinx.coroutines.flow (combine, stateIn), Canvas API

---

## Estructura de archivos

```
app/src/main/java/com/tuapp/gastosmart/
├── navigation/
│   ├── BottomNavItem.kt          CREAR — rutas + iconos del bottom nav
│   └── NavGraph.kt               CREAR — NavHost con las 4 rutas
├── data/
│   ├── model/
│   │   └── Budget.kt             CREAR — modelo de presupuesto
│   └── repository/
│       └── BudgetRepository.kt   CREAR — CRUD presupuestos
├── ui/
│   ├── expenses/
│   │   └── ExpensesScreen.kt     MODIFICAR — quitar form inline, agregar FAB + BottomSheet
│   ├── graficas/
│   │   ├── charts/
│   │   │   ├── DonutChart.kt     CREAR — gráfica de dona (Canvas)
│   │   │   └── BarChart.kt       CREAR — gráfica de barras (Canvas)
│   │   ├── GraficasViewModel.kt  CREAR
│   │   └── GraficasScreen.kt     CREAR
│   ├── presupuestos/
│   │   ├── PresupuestosViewModel.kt  CREAR
│   │   └── PresupuestosScreen.kt     CREAR
│   └── historial/
│       ├── HistorialViewModel.kt CREAR
│       └── HistorialScreen.kt    CREAR
├── FirestoreManager.kt           MODIFICAR — agregar CRUD de budgets
└── MainActivity.kt               MODIFICAR — usar NavGraph + MainScreen
```

---

## Task 1: Agregar dependencia navigation-compose

**Files:**
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: Agregar navigation-compose al bloque dependencies**

Abrir `app/build.gradle.kts` y agregar después de la línea de `lifecycle-viewmodel-compose`:

```kotlin
// Navigation Compose
implementation("androidx.navigation:navigation-compose:2.7.7")
```

El bloque dependencies debe quedar con esta sección:
```kotlin
// Lifecycle ViewModel Compose
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")

// Navigation Compose
implementation("androidx.navigation:navigation-compose:2.7.7")
```

- [ ] **Step 2: Commit**

```bash
git add app/build.gradle.kts
git commit -m "build: add navigation-compose dependency"
```

---

## Task 2: Budget model + FirestoreManager + BudgetRepository

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/data/model/Budget.kt`
- Modify: `app/src/main/java/com/tuapp/gastosmart/FirestoreManager.kt`
- Create: `app/src/main/java/com/tuapp/gastosmart/data/repository/BudgetRepository.kt`

- [ ] **Step 1: Crear Budget.kt**

```kotlin
package com.tuapp.gastosmart.data.model

data class Budget(
    val id: String = "",
    val category: String = "",
    val limitAmount: Double = 0.0,
    val userId: String = ""
)
```

- [ ] **Step 2: Agregar métodos de budgets a FirestoreManager.kt**

Leer el archivo actual. Agregar al final de la clase, antes del cierre `}`:

```kotlin
private val budgetsCollection = firestore.collection("budgets")

fun addBudget(budget: Budget, onResult: (Boolean) -> Unit) {
    val id = budgetsCollection.document().id
    val newBudget = budget.copy(id = id)
    budgetsCollection.document(id).set(newBudget)
        .addOnCompleteListener { onResult(it.isSuccessful) }
}

fun getBudgets(userId: String): Flow<List<Budget>> = callbackFlow {
    val subscription = budgetsCollection
        .whereEqualTo("userId", userId)
        .addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            if (snapshot != null) trySend(snapshot.toObjects(Budget::class.java))
        }
    awaitClose { subscription.remove() }
}

fun deleteBudget(budgetId: String, onResult: (Boolean) -> Unit) {
    budgetsCollection.document(budgetId).delete()
        .addOnCompleteListener { onResult(it.isSuccessful) }
}
```

También agregar el import al inicio del archivo si no existe:
```kotlin
import com.tuapp.gastosmart.data.model.Budget
```

- [ ] **Step 3: Crear BudgetRepository.kt**

```kotlin
package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.Budget
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val firestoreManager: FirestoreManager = FirestoreManager()) {

    fun getBudgets(userId: String): Flow<List<Budget>> =
        firestoreManager.getBudgets(userId)

    fun addBudget(budget: Budget, onResult: (Boolean) -> Unit) {
        firestoreManager.addBudget(budget, onResult)
    }

    fun deleteBudget(budgetId: String, onResult: (Boolean) -> Unit) {
        firestoreManager.deleteBudget(budgetId, onResult)
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/data/model/Budget.kt
git add app/src/main/java/com/tuapp/gastosmart/FirestoreManager.kt
git add app/src/main/java/com/tuapp/gastosmart/data/repository/BudgetRepository.kt
git commit -m "feat: add Budget model, Firestore CRUD and BudgetRepository"
```

---

## Task 3: Infraestructura de navegación + pantallas stub

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/navigation/BottomNavItem.kt`
- Create: `app/src/main/java/com/tuapp/gastosmart/navigation/NavGraph.kt`
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/graficas/GraficasScreen.kt` (stub)
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/presupuestos/PresupuestosScreen.kt` (stub)
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/historial/HistorialScreen.kt` (stub)

**Nota:** Se crean 3 pantallas stub de una sola línea para que NavGraph y MainActivity compilen. Los Tasks 8, 10 y 12 reemplazan estos stubs con la implementación real.

- [ ] **Step 1: Crear BottomNavItem.kt**

```kotlin
package com.tuapp.gastosmart.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Gastos : BottomNavItem("gastos", Icons.Default.CreditCard, "Gastos")
    object Graficas : BottomNavItem("graficas", Icons.Default.BarChart, "Gráficas")
    object Presupuestos : BottomNavItem("presupuestos", Icons.Default.Flag, "Presupuesto")
    object Historial : BottomNavItem("historial", Icons.Default.Search, "Historial")
}
```

- [ ] **Step 2: Crear NavGraph.kt**

```kotlin
package com.tuapp.gastosmart.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.tuapp.gastosmart.ui.expenses.ExpensesScreen
import com.tuapp.gastosmart.ui.graficas.GraficasScreen
import com.tuapp.gastosmart.ui.historial.HistorialScreen
import com.tuapp.gastosmart.ui.presupuestos.PresupuestosScreen

@Composable
fun NavGraph(navController: NavHostController, onSignOut: () -> Unit) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Gastos.route
    ) {
        composable(BottomNavItem.Gastos.route) {
            ExpensesScreen(onSignOut = onSignOut)
        }
        composable(BottomNavItem.Graficas.route) {
            GraficasScreen()
        }
        composable(BottomNavItem.Presupuestos.route) {
            PresupuestosScreen()
        }
        composable(BottomNavItem.Historial.route) {
            HistorialScreen()
        }
    }
}
```

- [ ] **Step 3: Crear pantallas stub para que el proyecto compile**

Crear los 3 archivos siguientes exactamente así:

`app/src/main/java/com/tuapp/gastosmart/ui/graficas/GraficasScreen.kt`:
```kotlin
package com.tuapp.gastosmart.ui.graficas

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun GraficasScreen() { Text("Gráficas") }
```

`app/src/main/java/com/tuapp/gastosmart/ui/presupuestos/PresupuestosScreen.kt`:
```kotlin
package com.tuapp.gastosmart.ui.presupuestos

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun PresupuestosScreen() { Text("Presupuestos") }
```

`app/src/main/java/com/tuapp/gastosmart/ui/historial/HistorialScreen.kt`:
```kotlin
package com.tuapp.gastosmart.ui.historial

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun HistorialScreen() { Text("Historial") }
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/navigation/BottomNavItem.kt
git add app/src/main/java/com/tuapp/gastosmart/navigation/NavGraph.kt
git add app/src/main/java/com/tuapp/gastosmart/ui/graficas/GraficasScreen.kt
git add app/src/main/java/com/tuapp/gastosmart/ui/presupuestos/PresupuestosScreen.kt
git add app/src/main/java/com/tuapp/gastosmart/ui/historial/HistorialScreen.kt
git commit -m "feat: add bottom nav items, NavGraph, and screen stubs"
```

---

## Task 4: Actualizar MainActivity con navegación

**Files:**
- Modify: `app/src/main/java/com/tuapp/gastosmart/MainActivity.kt`

- [ ] **Step 1: Reemplazar MainActivity.kt completo**

```kotlin
package com.tuapp.gastosmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.tuapp.gastosmart.navigation.BottomNavItem
import com.tuapp.gastosmart.navigation.NavGraph
import com.tuapp.gastosmart.ui.auth.AuthScreen
import com.tuapp.gastosmart.ui.theme.GastoSmartTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GastoSmartTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    var isLoggedIn by remember {
                        mutableStateOf(FirebaseAuth.getInstance().currentUser != null)
                    }
                    if (isLoggedIn) {
                        MainScreen(onSignOut = { isLoggedIn = false })
                    } else {
                        AuthScreen(onAuthSuccess = { isLoggedIn = true })
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreen(onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navItems = listOf(
        BottomNavItem.Gastos,
        BottomNavItem.Graficas,
        BottomNavItem.Presupuestos,
        BottomNavItem.Historial
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavGraph(navController = navController, onSignOut = onSignOut)
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/MainActivity.kt
git commit -m "feat: add MainScreen with bottom navigation bar"
```

---

## Task 5: Refactorizar ExpensesScreen — FAB + BottomSheet

**Files:**
- Modify: `app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpensesScreen.kt`

El formulario "Nuevo Gasto" se mueve a un `ModalBottomSheet`. La pantalla queda limpia con solo el total y la lista. El FAB abre el sheet.

- [ ] **Step 1: Reemplazar ExpensesScreen.kt completo**

```kotlin
package com.tuapp.gastosmart.ui.expenses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    onSignOut: () -> Unit,
    viewModel: ExpensesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showBottomSheet by remember { mutableStateOf(false) }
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
                title = { Text("Mis Gastos", fontWeight = FontWeight.Bold) },
                actions = {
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
            ExtendedFloatingActionButton(
                onClick = { showBottomSheet = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Agregar") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Gastado", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "$${String.format("%.2f", uiState.expenses.sumOf { it.amount })}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Text("Historial", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(uiState.expenses, key = { it.id }) { expense ->
                    ExpenseItem(expense) { viewModel.deleteExpense(expense.id) }
                }
            }
        }
    }

    if (showBottomSheet) {
        AddExpenseBottomSheet(
            onDismiss = { showBottomSheet = false },
            onSave = { description, amount, category ->
                viewModel.addExpense(description, amount, category)
                showBottomSheet = false
            },
            isLoading = uiState.isLoading
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit,
    isLoading: Boolean
) {
    val sheetState = rememberModalBottomSheetState()
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    val categories = listOf("Comida", "Transporte", "Ocio", "Salud", "Suscripciones", "Otros")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Nuevo Gasto", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))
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
                            DropdownMenuItem(text = { Text(item) }, onClick = { selectedCategory = item; expanded = false })
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (description.isNotBlank() && amt > 0) onSave(description, amt, selectedCategory)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text("Guardar", modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpensesScreen.kt
git commit -m "refactor: move add-expense form to ModalBottomSheet with FAB"
```

---

## Task 6: Composables de gráficas (Canvas)

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/graficas/charts/DonutChart.kt`
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/graficas/charts/BarChart.kt`

- [ ] **Step 1: Crear DonutChart.kt**

```kotlin
package com.tuapp.gastosmart.ui.graficas.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class DonutSlice(val label: String, val value: Double, val color: Color)

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    strokeWidth: Dp = 28.dp
) {
    val total = slices.sumOf { it.value }.takeIf { it > 0 } ?: 1.0

    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = strokeWidth.toPx())
        val diameter = this.size.minDimension - strokeWidth.toPx()
        val topLeft = Offset((this.size.width - diameter) / 2f, (this.size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)

        var startAngle = -90f
        slices.forEach { slice ->
            val sweepAngle = (slice.value / total * 360.0).toFloat()
            drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            startAngle += sweepAngle
        }
    }
}
```

- [ ] **Step 2: Crear BarChart.kt**

```kotlin
package com.tuapp.gastosmart.ui.graficas.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class BarData(val label: String, val value: Double, val highlighted: Boolean = false)

@Composable
fun BarChart(
    bars: List<BarData>,
    modifier: Modifier = Modifier,
    highlightColor: Color = Color(0xFF6650A4),
    baseColor: Color = Color(0xFFC4B5FD)
) {
    val textMeasurer = rememberTextMeasurer()
    val maxValue = bars.maxOfOrNull { it.value }?.takeIf { it > 0 } ?: 1.0

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val labelHeight = 20.dp.toPx()
        val chartHeight = size.height - labelHeight
        val barWidth = (size.width / bars.size) * 0.6f
        val gap = (size.width / bars.size) * 0.4f / 2f

        bars.forEachIndexed { index, bar ->
            val barHeight = (bar.value / maxValue * chartHeight).toFloat()
            val x = index * (size.width / bars.size) + gap
            val y = chartHeight - barHeight

            drawRoundRect(
                color = if (bar.highlighted) highlightColor else baseColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4.dp.toPx())
            )

            val textLayout = textMeasurer.measure(
                text = bar.label,
                style = TextStyle(fontSize = 10.sp)
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(
                    x = x + barWidth / 2 - textLayout.size.width / 2,
                    y = chartHeight + 4.dp.toPx()
                )
            )
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/graficas/charts/DonutChart.kt
git add app/src/main/java/com/tuapp/gastosmart/ui/graficas/charts/BarChart.kt
git commit -m "feat: add DonutChart and BarChart Canvas composables"
```

---

## Task 7: GraficasViewModel

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/graficas/GraficasViewModel.kt`

- [ ] **Step 1: Crear GraficasViewModel.kt**

```kotlin
package com.tuapp.gastosmart.ui.graficas

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import com.tuapp.gastosmart.ui.graficas.charts.BarData
import com.tuapp.gastosmart.ui.graficas.charts.DonutSlice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class GraficasUiState(
    val donutSlices: List<DonutSlice> = emptyList(),
    val barData: List<BarData> = emptyList(),
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val monthLabel: String = ""
)

class GraficasViewModel(
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val userId: String get() = authRepository.getCurrentUser()?.uid ?: ""

    private val _uiState = MutableStateFlow(GraficasUiState())
    val uiState: StateFlow<GraficasUiState> = _uiState.asStateFlow()

    private val categoryColors = mapOf(
        "Comida" to Color(0xFF6650A4),
        "Transporte" to Color(0xFF7D6BD6),
        "Ocio" to Color(0xFFF4A261),
        "Salud" to Color(0xFF4CAF50),
        "Suscripciones" to Color(0xFFE76F51),
        "Otros" to Color(0xFF9CC5A1)
    )

    private val monthNames = listOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    )

    private val fullMonthNames = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    init {
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            expenseRepository.getExpenses(userId).collect { expenses ->
                val state = _uiState.value
                updateCharts(expenses, state.selectedMonth, state.selectedYear)
            }
        }
    }

    fun previousMonth() {
        val state = _uiState.value
        val newMonth = if (state.selectedMonth == 1) 12 else state.selectedMonth - 1
        val newYear = if (state.selectedMonth == 1) state.selectedYear - 1 else state.selectedYear
        viewModelScope.launch {
            expenseRepository.getExpenses(userId).collect { expenses ->
                updateCharts(expenses, newMonth, newYear)
            }
        }
    }

    fun nextMonth() {
        val state = _uiState.value
        val currentCal = Calendar.getInstance()
        val isCurrentOrFuture = state.selectedYear > currentCal.get(Calendar.YEAR) ||
            (state.selectedYear == currentCal.get(Calendar.YEAR) &&
             state.selectedMonth >= currentCal.get(Calendar.MONTH) + 1)
        if (isCurrentOrFuture) return
        val newMonth = if (state.selectedMonth == 12) 1 else state.selectedMonth + 1
        val newYear = if (state.selectedMonth == 12) state.selectedYear + 1 else state.selectedYear
        viewModelScope.launch {
            expenseRepository.getExpenses(userId).collect { expenses ->
                updateCharts(expenses, newMonth, newYear)
            }
        }
    }

    private fun updateCharts(
        expenses: List<com.tuapp.gastosmart.data.model.Expense>,
        month: Int,
        year: Int
    ) {
        // Gastos del mes seleccionado para la dona
        val monthExpenses = expenses.filter { expense ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = expense.date
            cal.get(Calendar.MONTH) + 1 == month && cal.get(Calendar.YEAR) == year
        }

        val byCategory = monthExpenses.groupBy { it.category }
            .mapValues { (_, exps) -> exps.sumOf { it.amount } }

        val slices = byCategory.map { (category, amount) ->
            DonutSlice(
                label = category,
                value = amount,
                color = categoryColors[category] ?: Color(0xFF9CC5A1)
            )
        }

        // Últimos 4 meses para las barras
        val barData = (3 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.set(Calendar.MONTH, month - 1)
            cal.set(Calendar.YEAR, year)
            cal.add(Calendar.MONTH, -offset)
            val m = cal.get(Calendar.MONTH) + 1
            val y = cal.get(Calendar.YEAR)
            val total = expenses.filter { expense ->
                val eCal = Calendar.getInstance()
                eCal.timeInMillis = expense.date
                eCal.get(Calendar.MONTH) + 1 == m && eCal.get(Calendar.YEAR) == y
            }.sumOf { it.amount }
            BarData(
                label = monthNames[m - 1],
                value = total,
                highlighted = m == month && y == year
            )
        }

        _uiState.value = GraficasUiState(
            donutSlices = slices,
            barData = barData,
            selectedMonth = month,
            selectedYear = year,
            monthLabel = "${fullMonthNames[month - 1]} $year"
        )
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/graficas/GraficasViewModel.kt
git commit -m "feat: add GraficasViewModel with dona and bar chart data"
```

---

## Task 8: GraficasScreen (reemplaza stub del Task 3)

**Files:**
- Replace: `app/src/main/java/com/tuapp/gastosmart/ui/graficas/GraficasScreen.kt`

- [ ] **Step 1: Crear GraficasScreen.kt**

```kotlin
package com.tuapp.gastosmart.ui.graficas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.gastosmart.ui.graficas.charts.BarChart
import com.tuapp.gastosmart.ui.graficas.charts.DonutChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraficasScreen(viewModel: GraficasViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Gráficas", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Selector de mes
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { viewModel.previousMonth() }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Mes anterior")
                }
                Text(
                    text = uiState.monthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                IconButton(onClick = { viewModel.nextMonth() }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Mes siguiente")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gráfica de dona
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Por categoría", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (uiState.donutSlices.isEmpty()) {
                        Text(
                            "Sin gastos este mes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 32.dp)
                        )
                    } else {
                        DonutChart(slices = uiState.donutSlices)
                        Spacer(modifier = Modifier.height(16.dp))

                        val total = uiState.donutSlices.sumOf { it.value }
                        uiState.donutSlices.forEach { slice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .then(Modifier.padding(end = 0.dp))
                                ) {
                                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(color = slice.color)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(slice.label, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Text(
                                    "$${String.format("%.2f", slice.value)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "  ${String.format("%.0f", slice.value / total * 100)}%",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gráfica de barras
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Últimos 4 meses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    if (uiState.barData.all { it.value == 0.0 }) {
                        Text(
                            "Sin datos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    } else {
                        BarChart(bars = uiState.barData)
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/graficas/GraficasScreen.kt
git commit -m "feat: add GraficasScreen with donut and bar charts"
```

---

## Task 9: PresupuestosViewModel

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/presupuestos/PresupuestosViewModel.kt`

- [ ] **Step 1: Crear PresupuestosViewModel.kt**

```kotlin
package com.tuapp.gastosmart.ui.presupuestos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Budget
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.BudgetRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar

data class BudgetItem(
    val budget: Budget,
    val spent: Double
) {
    val percentage: Float get() = if (budget.limitAmount > 0) (spent / budget.limitAmount).toFloat() else 0f
    val status: BudgetStatus get() = when {
        percentage >= 1f -> BudgetStatus.EXCEEDED
        percentage >= 0.7f -> BudgetStatus.WARNING
        else -> BudgetStatus.OK
    }
}

enum class BudgetStatus { OK, WARNING, EXCEEDED }

data class PresupuestosUiState(
    val budgetItems: List<BudgetItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PresupuestosViewModel(
    private val budgetRepository: BudgetRepository = BudgetRepository(),
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val userId: String get() = authRepository.getCurrentUser()?.uid ?: ""

    private val _uiState = MutableStateFlow(PresupuestosUiState())
    val uiState: StateFlow<PresupuestosUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                expenseRepository.getExpenses(userId),
                budgetRepository.getBudgets(userId)
            ) { expenses, budgets ->
                val now = Calendar.getInstance()
                val currentMonth = now.get(Calendar.MONTH)
                val currentYear = now.get(Calendar.YEAR)

                val thisMonthExpenses = expenses.filter { expense ->
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = expense.date
                    cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
                }

                val spentByCategory = thisMonthExpenses
                    .groupBy { it.category }
                    .mapValues { (_, exps) -> exps.sumOf { it.amount } }

                budgets.map { budget ->
                    BudgetItem(
                        budget = budget,
                        spent = spentByCategory[budget.category] ?: 0.0
                    )
                }.sortedByDescending { it.percentage }
            }.collect { items ->
                _uiState.value = _uiState.value.copy(budgetItems = items)
            }
        }
    }

    fun addBudget(category: String, limitAmount: Double) {
        if (category.isBlank() || limitAmount <= 0) return
        _uiState.value = _uiState.value.copy(isLoading = true)
        budgetRepository.addBudget(
            Budget(category = category, limitAmount = limitAmount, userId = userId)
        ) { success ->
            viewModelScope.launch(Dispatchers.Main) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (!success) "No se pudo guardar el presupuesto" else null
                )
            }
        }
    }

    fun deleteBudget(budgetId: String) {
        budgetRepository.deleteBudget(budgetId) { success ->
            viewModelScope.launch(Dispatchers.Main) {
                if (!success) _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar")
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/presupuestos/PresupuestosViewModel.kt
git commit -m "feat: add PresupuestosViewModel with combine() flow logic"
```

---

## Task 10: PresupuestosScreen (reemplaza stub del Task 3)

**Files:**
- Replace: `app/src/main/java/com/tuapp/gastosmart/ui/presupuestos/PresupuestosScreen.kt`

- [ ] **Step 1: Crear PresupuestosScreen.kt**

```kotlin
package com.tuapp.gastosmart.ui.presupuestos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresupuestosScreen(viewModel: PresupuestosViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showBottomSheet by remember { mutableStateOf(false) }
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
                title = { Text("Presupuestos", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showBottomSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar presupuesto")
            }
        }
    ) { padding ->
        if (uiState.budgetItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sin presupuestos", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Toca + para agregar uno", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.budgetItems, key = { it.budget.id }) { item ->
                    BudgetCard(item = item, onDelete = { viewModel.deleteBudget(item.budget.id) })
                }
            }
        }
    }

    if (showBottomSheet) {
        AddBudgetBottomSheet(
            onDismiss = { showBottomSheet = false },
            onSave = { category, limit ->
                viewModel.addBudget(category, limit)
                showBottomSheet = false
            }
        )
    }
}

@Composable
fun BudgetCard(item: BudgetItem, onDelete: () -> Unit) {
    val progressColor = when (item.status) {
        BudgetStatus.OK -> Color(0xFF4CAF50)
        BudgetStatus.WARNING -> Color(0xFFF4A261)
        BudgetStatus.EXCEEDED -> Color(0xFFC62828)
    }
    val statusText = when (item.status) {
        BudgetStatus.OK -> "✅ Dentro del límite"
        BudgetStatus.WARNING -> "⚠️ Cerca del límite"
        BudgetStatus.EXCEEDED -> "🚨 Límite superado"
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.budget.category, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$${String.format("%.2f", item.spent)} gastado", style = MaterialTheme.typography.bodyMedium)
                Text("límite $${String.format("%.2f", item.budget.limitAmount)}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { item.percentage.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(statusText, style = MaterialTheme.typography.bodySmall, color = progressColor)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBudgetBottomSheet(onDismiss: () -> Unit, onSave: (String, Double) -> Unit) {
    val categories = listOf("Comida", "Transporte", "Ocio", "Salud", "Suscripciones", "Otros")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var limitAmount by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp)
        ) {
            Text("Nuevo Presupuesto", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat) }, onClick = { selectedCategory = cat; expanded = false })
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = limitAmount,
                onValueChange = { limitAmount = it },
                label = { Text("Límite mensual ($)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val limit = limitAmount.toDoubleOrNull() ?: 0.0
                    if (limit > 0) onSave(selectedCategory, limit)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar", modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/presupuestos/PresupuestosScreen.kt
git commit -m "feat: add PresupuestosScreen with progress bars and add/delete"
```

---

## Task 11: HistorialViewModel

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/historial/HistorialViewModel.kt`

- [ ] **Step 1: Crear HistorialViewModel.kt**

```kotlin
package com.tuapp.gastosmart.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HistorialUiState(
    val groupedExpenses: Map<String, List<Expense>> = emptyMap(),
    val activeFilters: Set<String> = emptySet()
)

class HistorialViewModel(
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val userId: String get() = authRepository.getCurrentUser()?.uid ?: ""

    private val _searchQuery = MutableStateFlow("")
    private val _activeFilters = MutableStateFlow<Set<String>>(setOf("Este mes"))

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val activeFilters: StateFlow<Set<String>> = _activeFilters.asStateFlow()

    val timeFilterOptions = listOf("Este mes", "Mes anterior", "Últimos 3 meses", "Todo")
    val categoryFilterOptions = listOf("Comida", "Transporte", "Ocio", "Salud", "Suscripciones", "Otros")

    init {
        viewModelScope.launch {
            combine(
                expenseRepository.getExpenses(userId),
                _searchQuery,
                _activeFilters
            ) { expenses, query, filters ->
                val timeFilters = filters.intersect(timeFilterOptions.toSet())
                val categoryFilters = filters.intersect(categoryFilterOptions.toSet())

                val filtered = expenses
                    .filter { expense ->
                        query.isBlank() || expense.description.contains(query, ignoreCase = true)
                    }
                    .filter { expense ->
                        if (timeFilters.isEmpty()) true
                        else timeFilters.any { filter -> matchesTimeFilter(expense.date, filter) }
                    }
                    .filter { expense ->
                        categoryFilters.isEmpty() || expense.category in categoryFilters
                    }
                    .sortedByDescending { it.date }

                val sdfDay = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val today = sdfDay.format(Date())
                val yesterday = sdfDay.format(Date(System.currentTimeMillis() - 86_400_000))

                filtered.groupBy { expense ->
                    val dayStr = sdfDay.format(Date(expense.date))
                    when (dayStr) {
                        today -> "Hoy"
                        yesterday -> "Ayer"
                        else -> dayStr
                    }
                }
            }.collect { grouped ->
                _uiState.value = HistorialUiState(
                    groupedExpenses = grouped,
                    activeFilters = _activeFilters.value
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleFilter(filter: String) {
        val current = _activeFilters.value.toMutableSet()
        if (filter in timeFilterOptions) {
            // time filters are mutually exclusive
            current.removeAll(timeFilterOptions.toSet())
            if (filter !in _activeFilters.value) current.add(filter)
        } else {
            if (filter in current) current.remove(filter) else current.add(filter)
        }
        _activeFilters.value = current
    }

    fun deleteExpense(expenseId: String) {
        expenseRepository.deleteExpense(expenseId) {}
    }

    private fun matchesTimeFilter(date: Long, filter: String): Boolean {
        val now = Calendar.getInstance()
        val expCal = Calendar.getInstance().apply { timeInMillis = date }
        return when (filter) {
            "Este mes" -> expCal.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
                    expCal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
            "Mes anterior" -> {
                val prevMonth = if (now.get(Calendar.MONTH) == 0) 11 else now.get(Calendar.MONTH) - 1
                val prevYear = if (now.get(Calendar.MONTH) == 0) now.get(Calendar.YEAR) - 1 else now.get(Calendar.YEAR)
                expCal.get(Calendar.MONTH) == prevMonth && expCal.get(Calendar.YEAR) == prevYear
            }
            "Últimos 3 meses" -> {
                val threeMonthsAgo = Calendar.getInstance().apply { add(Calendar.MONTH, -3) }
                expCal.after(threeMonthsAgo)
            }
            "Todo" -> true
            else -> true
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/historial/HistorialViewModel.kt
git commit -m "feat: add HistorialViewModel with search, time and category filters"
```

---

## Task 12: HistorialScreen (reemplaza stub del Task 3)

**Files:**
- Replace: `app/src/main/java/com/tuapp/gastosmart/ui/historial/HistorialScreen.kt`

- [ ] **Step 1: Crear HistorialScreen.kt**

```kotlin
package com.tuapp.gastosmart.ui.historial

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.gastosmart.data.model.Expense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(viewModel: HistorialViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeFilters by viewModel.activeFilters.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Historial", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Barra de búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Buscar gasto...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge
            )

            // Chips de filtro — tiempo
            LazyRow(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(viewModel.timeFilterOptions) { filter ->
                    FilterChip(
                        selected = filter in activeFilters,
                        onClick = { viewModel.toggleFilter(filter) },
                        label = { Text(filter, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Chips de filtro — categorías
            LazyRow(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(viewModel.categoryFilterOptions) { filter ->
                    FilterChip(
                        selected = filter in activeFilters,
                        onClick = { viewModel.toggleFilter(filter) },
                        label = { Text(filter, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.groupedExpenses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sin resultados", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    uiState.groupedExpenses.forEach { (dateLabel, expenses) ->
                        item {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                        }
                        items(expenses, key = { it.id }) { expense ->
                            HistorialExpenseItem(
                                expense = expense,
                                onDelete = { viewModel.deleteExpense(expense.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistorialExpenseItem(expense: Expense, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.description, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(expense.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Text(
                text = "$${String.format("%.2f", expense.amount)}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red, modifier = Modifier.size(18.dp))
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/historial/HistorialScreen.kt
git commit -m "feat: add HistorialScreen with search, filter chips and grouped list"
```

---

## Verificación final

Después de completar los 12 tasks, verificar en Android Studio:

**Build > Make Project** — debe completar sin errores de compilación.

Si hay errores de importación, revisar:
- Que `Budget` se importe desde `com.tuapp.gastosmart.data.model.Budget`
- Que `GraficasScreen`, `PresupuestosScreen`, `HistorialScreen` estén importados en `NavGraph.kt`
- Que `combine` se importe desde `kotlinx.coroutines.flow.combine`
