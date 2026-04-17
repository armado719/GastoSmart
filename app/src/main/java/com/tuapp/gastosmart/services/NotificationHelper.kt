package com.tuapp.gastosmart.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.tuapp.gastosmart.R

object NotificationHelper {

    private const val CHANNEL_ID = "gastosmart_alerts"
    private const val CHANNEL_NAME = "Alertas de presupuesto"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones de presupuesto y metas"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun sendBudgetAlert(context: Context, category: String, percentage: Int, notifId: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val message = when {
            percentage >= 100 -> "¡Superaste tu límite en $category!"
            percentage >= 90 -> "Cuidado: has usado el $percentage% de tu presupuesto de $category"
            else -> "Has usado el $percentage% de tu presupuesto de $category"
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("GastoSmart · Presupuesto")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        manager.notify(notifId, notification)
    }

    fun sendGoalAchieved(context: Context, goalName: String, notifId: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.star_big_on)
            .setContentTitle("🎉 ¡Meta alcanzada!")
            .setContentText("Lograste tu meta \"$goalName\". ¡Felicidades!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify(notifId, notification)
    }
}

data class SmartAlert(
    val message: String,
    val level: AlertLevel,
    val category: String = ""
)

enum class AlertLevel { WARNING, DANGER, SUCCESS }
