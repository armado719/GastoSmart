package com.tuapp.gastosmart.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Savings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Gastos : BottomNavItem("gastos", Icons.Default.CreditCard, "Gastos")
    object Graficas : BottomNavItem("graficas", Icons.Default.BarChart, "Gráficas")
    object Presupuestos : BottomNavItem("presupuestos", Icons.Default.Flag, "Presupuesto")
    object Metas : BottomNavItem("metas", Icons.Default.Savings, "Metas")
    object Historial : BottomNavItem("historial", Icons.Default.Search, "Historial")
}
