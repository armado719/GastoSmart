package com.tuapp.gastosmart.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.tuapp.gastosmart.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class GastoSmartWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val total = loadMonthTotal()
        provideContent {
            WidgetContent(total = total)
        }
    }

    private suspend fun loadMonthTotal(): Double {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return 0.0
        return try {
            val cal = Calendar.getInstance()
            val month = cal.get(Calendar.MONTH)
            val year = cal.get(Calendar.YEAR)
            val snapshot = FirebaseFirestore.getInstance()
                .collection("expenses")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.documents.sumOf { doc ->
                val date = doc.getLong("date") ?: 0L
                val c = Calendar.getInstance().apply { timeInMillis = date }
                if (c.get(Calendar.MONTH) == month && c.get(Calendar.YEAR) == year) {
                    doc.getDouble("amount") ?: 0.0
                } else 0.0
            }
        } catch (e: Exception) { 0.0 }
    }
}

@Composable
private fun WidgetContent(total: Double) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF0A1628)))
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "GastoSmart",
            style = TextStyle(
                color = ColorProvider(Color(0xFF00D4AA)),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
            "Este mes",
            style = TextStyle(color = ColorProvider(Color(0xFF8BA7C0)), fontSize = 11.sp)
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            "-$${"%.0f".format(total)}",
            style = TextStyle(
                color = ColorProvider(Color(0xFFFF6B6B)),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(8.dp))
        Text(
            "Toca para abrir",
            style = TextStyle(color = ColorProvider(Color(0xFF8BA7C0)), fontSize = 10.sp)
        )
    }
}

class GastoSmartWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GastoSmartWidget()
}

// Extension to await Firebase Task
suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T {
    return kotlinx.coroutines.tasks.await(this)
}
