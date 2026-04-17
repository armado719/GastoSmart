package com.tuapp.gastosmart

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.tuapp.gastosmart.navigation.BottomNavItem
import com.tuapp.gastosmart.navigation.NavGraph
import com.tuapp.gastosmart.services.NotificationHelper
import com.tuapp.gastosmart.ui.auth.AuthScreen
import com.tuapp.gastosmart.ui.lock.LockScreen
import com.tuapp.gastosmart.ui.theme.GastoSmartTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled silently */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            GastoSmartTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    var isLoggedIn by remember {
                        mutableStateOf(FirebaseAuth.getInstance().currentUser != null)
                    }
                    var isUnlocked by remember { mutableStateOf(false) }

                    when {
                        !isLoggedIn -> AuthScreen(onAuthSuccess = { isLoggedIn = true })
                        !isUnlocked -> LockScreen(onUnlocked = { isUnlocked = true })
                        else -> MainScreen(onSignOut = { isLoggedIn = false; isUnlocked = false })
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
        BottomNavItem.Metas,
        BottomNavItem.Historial
    )

    val bottomBarRoutes = navItems.map { it.route }.toSet()

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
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
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavGraph(navController = navController, onSignOut = onSignOut)
        }
    }
}
