# GastoSmart — Nuevas Funcionalidades Design

**Fecha:** 2026-04-15  
**Objetivo:** Completar GastoSmart con 4 funcionalidades que resuelven las frustraciones de uso personal: saber a dónde va el dinero, controlar el gasto por categoría, encontrar gastos pasados y registrar rápido.

---

## Arquitectura General

Se introduce **navegación bottom nav** con 4 pestañas. La pantalla principal pasa a ser un `NavHost` con `BottomNavigation`. Cada pestaña es una pantalla independiente con su propio ViewModel. Se agrega la dependencia `navigation-compose` y `charts` (Vico o MPAndroidChart).

**Stack:** Kotlin + Jetpack Compose + Material 3 + Navigation Compose + Firebase Firestore + librería de gráficas (Vico)

---

## Pantalla 1 — Gastos (refactor menor)

**Cambios sobre la pantalla actual:**
- Quitar el formulario de "Nuevo Gasto" de la pantalla principal. Moverlo a un **Bottom Sheet** que se abre al tocar el botón `+` flotante (FAB).
- La pantalla queda limpia: solo el total y la lista de gastos.
- El FAB (`ExtendedFloatingActionButton`) muestra "＋ Agregar" en la esquina inferior derecha.

**Bottom Sheet de nuevo gasto:**
- Campos: Descripción, Monto, Categoría (dropdown)
- Botón "Guardar" — llama a `ExpensesViewModel.addExpense()`
- Se cierra automáticamente al guardar con éxito

---

## Pantalla 2 — Gráficas

**Ruta:** `graficas`  
**ViewModel:** `GraficasViewModel`

**Contenido:**
1. **Selector de mes** — flechas `‹ Abril 2026 ›` para navegar entre meses
2. **Gráfica de dona (Pie Chart)** — gastos agrupados por categoría del mes seleccionado. Cada categoría tiene un color fijo.
3. **Leyenda** — lista debajo de la dona con categoría, porcentaje y monto total
4. **Gráfica de barras** — últimos 4 meses, una barra por mes con el total gastado. La barra del mes actual se resalta.

**Datos:** Se calculan client-side filtrando la lista de gastos por mes/año. No se necesita estructura nueva en Firestore.

**Colores por categoría (fijos):**
- Comida: `#6650A4`
- Transporte: `#7D6BD6`
- Ocio: `#F4A261`
- Salud: `#4CAF50`
- Suscripciones: `#E76F51`
- Otros: `#9CC5A1`

---

## Pantalla 3 — Presupuestos

**Ruta:** `presupuestos`  
**ViewModel:** `PresupuestosViewModel`

**Modelo de datos nuevo — `Budget`:**
```kotlin
data class Budget(
    val id: String = "",
    val category: String = "",
    val limitAmount: Double = 0.0,
    val userId: String = ""
)
```
Colección Firestore: `budgets` (mismo patrón que `expenses`)

**Contenido:**
1. **Lista de presupuestos** — una tarjeta por categoría con:
   - Nombre de categoría + ícono
   - Barra de progreso (`LinearProgressIndicator`) coloreada según estado:
     - Verde (`< 70%`): dentro del límite
     - Naranja (`70–99%`): cerca del límite  
     - Rojo (`≥ 100%`): superado
   - Texto `$gastado / $límite` y estado textual
2. **Botón "＋ Agregar presupuesto"** — abre Bottom Sheet con selector de categoría y campo de monto límite
3. **Swipe to delete** — deslizar una tarjeta a la izquierda elimina el presupuesto

**Lógica:** El monto gastado se calcula cruzando los gastos del mes actual con la categoría del presupuesto. Se hace en el ViewModel con `combine()` de dos Flows (expenses + budgets).

---

## Pantalla 4 — Historial

**Ruta:** `historial`  
**ViewModel:** `HistorialViewModel`

**Contenido:**
1. **Barra de búsqueda** (`SearchBar`) — filtra gastos por descripción en tiempo real
2. **Chips de filtro rápido** (selección múltiple):
   - Por tiempo: `Este mes`, `Mes anterior`, `Últimos 3 meses`, `Todo`
   - Por categoría: `Comida`, `Transporte`, `Ocio`, `Salud`, `Suscripciones`, `Otros`
3. **Lista agrupada por fecha** — encabezados `Hoy`, `Ayer`, `dd/MM/yyyy` sobre cada grupo de gastos del mismo día
4. **Swipe to delete** — consistente con la pantalla de Gastos

**Lógica de filtrado:** Se hace en el ViewModel con `StateFlow` combinando texto de búsqueda + filtros activos. No requiere nuevas consultas a Firestore — filtra sobre la lista ya cargada.

---

## Navegación

**Implementación:** `androidx.navigation:navigation-compose`

```
NavHost(startDestination = "gastos") {
    composable("gastos")      { ExpensesScreen() }
    composable("graficas")    { GraficasScreen() }
    composable("presupuestos"){ PresupuestosScreen() }
    composable("historial")   { HistorialScreen() }
}
```

`MainActivity` pasa a alojar el `NavHost` + `BottomNavigationBar`. El estado de navegación se gestiona con `rememberNavController()`.

---

## Dependencias a agregar

```kotlin
// Navigation Compose
implementation("androidx.navigation:navigation-compose:2.7.7")

// Vico Charts (gráficas)
implementation("com.patrykandpatrick.vico:compose-m3:1.15.0")
```

---

## Lo que NO entra en este spec

- Notificaciones push al superar presupuesto (requiere FCM, es un feature separado)
- Exportar a CSV/PDF
- Modo oscuro personalizado
- Soporte multi-moneda

---

## Criterios de éxito

1. Bottom nav funciona y persiste el estado de cada pestaña al navegar
2. Gráfica de dona muestra correctamente los gastos del mes seleccionado
3. Presupuesto cambia de color según el porcentaje gastado
4. Búsqueda en Historial filtra en tiempo real sin lag visible
5. El FAB abre un Bottom Sheet que cierra al guardar
6. No hay acceso directo a Firebase desde ninguna pantalla (todo pasa por ViewModel)
