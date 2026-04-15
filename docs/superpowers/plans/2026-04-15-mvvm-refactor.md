# MVVM Refactor — Prioridades Altas Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Introducir arquitectura MVVM con repositorios para desacoplar la UI de la capa de datos y dividir el archivo monolitico MainActivity.kt.

**Architecture:** Se crea una capa `data/repository` con `AuthRepository` y `ExpenseRepository` que encapsulan Firebase. Los ViewModels (`AuthViewModel`, `ExpensesViewModel`) exponen `StateFlow` y manejan la logica. Los Composables se mueven a archivos propios y solo consumen UI state.

**Tech Stack:** Kotlin, Jetpack Compose, ViewModel (androidx.lifecycle), StateFlow, Firebase Auth, Cloud Firestore

---

## Estructura de Archivos

```
app/src/main/java/com/tuapp/gastosmart/
├── data/
│   ├── model/
│   │   └── Expense.kt                     (MOVER desde raiz)
│   └── repository/
│       ├── AuthRepository.kt              (CREAR — wraps AuthManager)
│       └── ExpenseRepository.kt           (CREAR — wraps FirestoreManager)
├── ui/
│   ├── auth/
│   │   ├── AuthScreen.kt                  (EXTRAER desde MainActivity.kt)
│   │   └── AuthViewModel.kt               (CREAR)
│   └── expenses/
│       ├── ExpensesScreen.kt              (EXTRAER desde MainActivity.kt)
│       ├── ExpenseItem.kt                 (EXTRAER desde MainActivity.kt)
│       └── ExpensesViewModel.kt           (CREAR)
├── MainActivity.kt                        (SIMPLIFICAR — solo navegacion)
├── AuthManager.kt                         (MANTENER — usado por AuthRepository)
└── FirestoreManager.kt                    (MANTENER — usado por ExpenseRepository)
```

---

## Task 1: Mover Expense al paquete data/model

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/data/model/Expense.kt`
- Delete content of: `app/src/main/java/com/tuapp/gastosmart/Expense.kt`

- [ ] **Step 1: Crear Expense.kt en data/model**

Crear el archivo con el contenido exacto:

```kotlin
package com.tuapp.gastosmart.data.model

data class Expense(
    val id: String = "",
    val description: String = "",
    val amount: Double = 0.0,
    val category: String = "Otros",
    val date: Long = System.currentTimeMillis(),
    val userId: String = ""
)
```

- [ ] **Step 2: Actualizar Expense.kt original para reexportar (evitar romper imports temporalmente)**

Reemplazar el contenido de `app/src/main/java/com/tuapp/gastosmart/Expense.kt`:

```kotlin
package com.tuapp.gastosmart

// Reexport para compatibilidad mientras se migra
typealias Expense = com.tuapp.gastosmart.data.model.Expense
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/data/model/Expense.kt
git add app/src/main/java/com/tuapp/gastosmart/Expense.kt
git commit -m "refactor: move Expense model to data/model package"
```

---

## Task 2: Crear AuthRepository

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/data/repository/AuthRepository.kt`

- [ ] **Step 1: Crear AuthRepository.kt**

```kotlin
package com.tuapp.gastosmart.data.repository

import com.google.firebase.auth.FirebaseUser
import com.tuapp.gastosmart.AuthManager

class AuthRepository(private val authManager: AuthManager = AuthManager()) {

    fun getCurrentUser(): FirebaseUser? = authManager.getCurrentUser()

    fun register(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        authManager.register(email, password, onResult)
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        authManager.login(email, password, onResult)
    }

    fun signOut() {
        authManager.signOut()
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/data/repository/AuthRepository.kt
git commit -m "refactor: add AuthRepository wrapping AuthManager"
```

---

## Task 3: Crear ExpenseRepository

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/data/repository/ExpenseRepository.kt`

- [ ] **Step 1: Crear ExpenseRepository.kt**

```kotlin
package com.tuapp.gastosmart.data.repository

import com.tuapp.gastosmart.FirestoreManager
import com.tuapp.gastosmart.data.model.Expense
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val firestoreManager: FirestoreManager = FirestoreManager()) {

    fun getExpenses(userId: String): Flow<List<Expense>> =
        firestoreManager.getExpenses(userId)

    fun addExpense(expense: Expense, onResult: (Boolean) -> Unit) {
        firestoreManager.addExpense(expense, onResult)
    }

    fun deleteExpense(expenseId: String, onResult: (Boolean) -> Unit) {
        firestoreManager.deleteExpense(expenseId, onResult)
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/data/repository/ExpenseRepository.kt
git commit -m "refactor: add ExpenseRepository wrapping FirestoreManager"
```

---

## Task 4: Crear AuthViewModel

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/auth/AuthViewModel.kt`

- [ ] **Step 1: Verificar que lifecycle-viewmodel-compose esta en las dependencias**

Abrir `app/build.gradle.kts` y confirmar que existe alguna de estas lineas:
```
implementation(libs.androidx.lifecycle.runtime.ktx)
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:<version>")
```

Si no existe `lifecycle-viewmodel-compose`, agregar en el bloque `dependencies`:
```kotlin
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.5")
```

- [ ] **Step 2: Crear AuthViewModel.kt**

```kotlin
package com.tuapp.gastosmart.ui.auth

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import com.tuapp.gastosmart.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
            _uiState.value = AuthUiState(isLoading = false, errorMessage = if (!success) error else null)
            if (success) onSuccess()
        }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        _uiState.value = AuthUiState(isLoading = true)
        authRepository.register(email, password) { success, error ->
            _uiState.value = AuthUiState(isLoading = false, errorMessage = if (!success) error else null)
            if (success) onSuccess()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/auth/AuthViewModel.kt
git commit -m "feat: add AuthViewModel with StateFlow ui state"
```

---

## Task 5: Crear ExpensesViewModel

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpensesViewModel.kt`

- [ ] **Step 1: Crear ExpensesViewModel.kt**

```kotlin
package com.tuapp.gastosmart.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.gastosmart.data.model.Expense
import com.tuapp.gastosmart.data.repository.AuthRepository
import com.tuapp.gastosmart.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExpensesUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ExpensesViewModel(
    private val expenseRepository: ExpenseRepository = ExpenseRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpensesUiState())
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    val userEmail: String
        get() = authRepository.getCurrentUser()?.email ?: "Usuario"

    private val userId: String
        get() = authRepository.getCurrentUser()?.uid ?: ""

    init {
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            expenseRepository.getExpenses(userId).collect { expenses ->
                _uiState.value = _uiState.value.copy(expenses = expenses)
            }
        }
    }

    fun addExpense(description: String, amount: Double, category: String) {
        if (description.isBlank() || amount <= 0) return
        _uiState.value = _uiState.value.copy(isLoading = true)
        expenseRepository.addExpense(
            Expense(
                description = description,
                amount = amount,
                category = category,
                userId = userId
            )
        ) { success ->
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = if (!success) "No se pudo guardar el gasto" else null
            )
        }
    }

    fun deleteExpense(expenseId: String) {
        expenseRepository.deleteExpense(expenseId) { success ->
            if (!success) {
                _uiState.value = _uiState.value.copy(errorMessage = "No se pudo eliminar el gasto")
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpensesViewModel.kt
git commit -m "feat: add ExpensesViewModel with StateFlow and CRUD operations"
```

---

## Task 6: Extraer ExpenseItem a su propio archivo

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpenseItem.kt`

- [ ] **Step 1: Crear ExpenseItem.kt**

```kotlin
package com.tuapp.gastosmart.ui.expenses

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.gastosmart.data.model.Expense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExpenseItem(expense: Expense, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = expense.description, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row {
                    Text(
                        text = expense.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    Text(
                        text = sdf.format(Date(expense.date)),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
            Text(
                text = "$${String.format("%.2f", expense.amount)}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpenseItem.kt
git commit -m "refactor: extract ExpenseItem to its own file, fix amount formatting"
```

---

## Task 7: Extraer ExpensesScreen y conectar con ViewModel

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpensesScreen.kt`

- [ ] **Step 1: Crear ExpensesScreen.kt**

```kotlin
package com.tuapp.gastosmart.ui.expenses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    val categories = listOf("Comida", "Transporte", "Ocio", "Salud", "Suscripciones", "Otros")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    val totalAmount = uiState.expenses.sumOf { it.amount }

    // Mostrar errores como Snackbar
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
                    IconButton(onClick = {
                        viewModel.signOut()
                        onSignOut()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                },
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
        ) {
            // Total acumulado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total Gastado", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "$${String.format("%.2f", totalAmount)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            // Formulario nuevo gasto
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Nuevo Gasto", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("Monto ($)") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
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
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                categories.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item) },
                                        onClick = {
                                            selectedCategory = item
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val amt = amount.toDoubleOrNull() ?: 0.0
                            viewModel.addExpense(description, amt, selectedCategory)
                            description = ""
                            amount = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Añadir")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Historial", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(uiState.expenses) { expense ->
                    ExpenseItem(expense) { viewModel.deleteExpense(expense.id) }
                }
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/expenses/ExpensesScreen.kt
git commit -m "refactor: extract ExpensesScreen, connect to ExpensesViewModel"
```

---

## Task 8: Extraer AuthScreen y conectar con ViewModel

**Files:**
- Create: `app/src/main/java/com/tuapp/gastosmart/ui/auth/AuthScreen.kt`

- [ ] **Step 1: Crear AuthScreen.kt**

```kotlin
package com.tuapp.gastosmart.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "GastoSmart",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isLogin) "Bienvenido de nuevo" else "Crea tu cuenta",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Mensaje de error
        uiState.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (isLogin) viewModel.login(email, password, onAuthSuccess)
                else viewModel.register(email, password, onAuthSuccess)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    if (isLogin) "Iniciar Sesión" else "Registrarse",
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        TextButton(onClick = {
            isLogin = !isLogin
            viewModel.clearError()
        }) {
            Text(if (isLogin) "¿No tienes cuenta? Regístrate" else "¿Ya tienes cuenta? Inicia sesión")
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/tuapp/gastosmart/ui/auth/AuthScreen.kt
git commit -m "refactor: extract AuthScreen, connect to AuthViewModel, add error display"
```

---

## Task 9: Simplificar MainActivity y eliminar codigo obsoleto

**Files:**
- Modify: `app/src/main/java/com/tuapp/gastosmart/MainActivity.kt`
- Delete content of: `app/src/main/java/com/tuapp/gastosmart/Expense.kt` (el typealias ya no es necesario)

- [ ] **Step 1: Reemplazar MainActivity.kt completo**

```kotlin
package com.tuapp.gastosmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.tuapp.gastosmart.ui.auth.AuthScreen
import com.tuapp.gastosmart.ui.expenses.ExpensesScreen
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
                        ExpensesScreen(onSignOut = { isLoggedIn = false })
                    } else {
                        AuthScreen(onAuthSuccess = { isLoggedIn = true })
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 2: Eliminar el typealias del Expense.kt original**

Reemplazar `app/src/main/java/com/tuapp/gastosmart/Expense.kt` con archivo vacio de migracion:

```kotlin
package com.tuapp.gastosmart

// Este archivo puede ser eliminado. El modelo se encuentra en data/model/Expense.kt
```

O simplemente borrar el archivo si el proyecto ya no tiene ninguna referencia a `com.tuapp.gastosmart.Expense`.

- [ ] **Step 3: Verificar que el proyecto compila**

En Android Studio: **Build > Make Project** o desde terminal:
```bash
./gradlew assembleDebug
```
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 4: Commit final**

```bash
git add app/src/main/java/com/tuapp/gastosmart/MainActivity.kt
git add app/src/main/java/com/tuapp/gastosmart/Expense.kt
git commit -m "refactor: simplify MainActivity to navigation only, remove legacy Expense.kt"
```
