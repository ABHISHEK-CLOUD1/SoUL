package com.example.soul.alarms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.soul.MainActivity

object NotificationHelper {

    private const val CHANNEL_ALARMS = "soul_alarms"
    private const val CHANNEL_REMINDERS = "soul_reminders"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // High-priority alarm channel (wake-up, gym, supplements)
            val alarmsChannel = NotificationChannel(
                CHANNEL_ALARMS,
                "Soul Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical alarms: wake-up, gym, supplements"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                setShowBadge(true)
            }

            // Low-priority reminder channel (water, light reminders)
            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Soul Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle reminders: water, meals, wind-down"
                enableVibration(false)
                setShowBadge(false)
            }

            notificationManager.createNotificationChannel(alarmsChannel)
            notificationManager.createNotificationChannel(remindersChannel)
        }
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        isLoud: Boolean,
        notificationId: Int = System.currentTimeMillis().toInt()
    ) {
        val channelId = if (isLoud) CHANNEL_ALARMS else CHANNEL_REMINDERS

        val openAppIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (isLoud) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(if (isLoud) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .also {
                if (isLoud) {
                    it.setDefaults(NotificationCompat.DEFAULT_ALL)
                }
            }
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
        }
    }
}
