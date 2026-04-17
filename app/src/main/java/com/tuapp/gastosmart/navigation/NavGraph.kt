package com.tuapp.gastosmart.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.tuapp.gastosmart.ui.categories.CategoriesScreen
import com.tuapp.gastosmart.ui.expenses.ExpensesScreen
import com.tuapp.gastosmart.ui.graficas.GraficasScreen
import com.tuapp.gastosmart.ui.historial.HistorialScreen
import com.tuapp.gastosmart.ui.presupuestos.PresupuestosScreen
import com.tuapp.gastosmart.ui.recurring.RecurringScreen
import com.tuapp.gastosmart.ui.savings.SavingsScreen

@Composable
fun NavGraph(navController: NavHostController, onSignOut: () -> Unit) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Gastos.route
    ) {
        composable(BottomNavItem.Gastos.route) {
            ExpensesScreen(
                onSignOut = onSignOut,
                onNavigateToRecurring = { navController.navigate("recurring") },
                onNavigateToCategories = { navController.navigate("categories") }
            )
        }
        composable(BottomNavItem.Graficas.route) { GraficasScreen() }
        composable(BottomNavItem.Presupuestos.route) { PresupuestosScreen() }
        composable(BottomNavItem.Metas.route) { SavingsScreen() }
        composable(BottomNavItem.Historial.route) { HistorialScreen() }
        composable("recurring") { RecurringScreen(onBack = { navController.popBackStack() }) }
        composable("categories") { CategoriesScreen(onBack = { navController.popBackStack() }) }
    }
}
