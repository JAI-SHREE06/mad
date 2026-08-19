package com.example.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificationUtils {

    const val CHANNEL_ID_MATCHES = "reconnect_matches"
    const val CHANNEL_ID_ALERTS = "reconnect_geo_alerts"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nameMatches = "Match Alerts"
            val descriptionTextMatches = "Alerts for potential missing person face matches"
            val importanceMatches = NotificationManager.IMPORTANCE_HIGH
            val channelMatches = NotificationChannel(CHANNEL_ID_MATCHES, nameMatches, importanceMatches).apply {
                description = descriptionTextMatches
                enableVibration(true)
            }

            val nameAlerts = "Geo Alerts"
            val descriptionTextAlerts = "Alerts for missing persons reported nearby"
            val importanceAlerts = NotificationManager.IMPORTANCE_DEFAULT
            val channelAlerts = NotificationChannel(CHANNEL_ID_ALERTS, nameAlerts, importanceAlerts).apply {
                description = descriptionTextAlerts
            }

            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channelMatches)
            notificationManager.createNotificationChannel(channelAlerts)
        }
    }

    fun showMatchNotification(context: Context, title: String, message: String, notificationId: Int = 1001) {
        try {
            createNotificationChannels(context)
            val builder = NotificationCompat.Builder(context, CHANNEL_ID_MATCHES)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

            with(NotificationManagerCompat.from(context)) {
                try {
                    notify(notificationId, builder.build())
                } catch (e: SecurityException) {
                    // Notification permission not granted yet
                }
            }
        } catch (e: Exception) {
            // Graceful handling
        }
    }
}
