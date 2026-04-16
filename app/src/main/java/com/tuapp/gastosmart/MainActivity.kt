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
