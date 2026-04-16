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
