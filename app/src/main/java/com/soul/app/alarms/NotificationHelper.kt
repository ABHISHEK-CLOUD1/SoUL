package com.soul.app.alarms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import android.R as AndroidR

/**
 * Creates notification channels and shows notifications for Soul alarms.
 */
object NotificationHelper {

    const val CHANNEL_ALARMS    = "soul_alarms"     // High priority, sound + vibration
    const val CHANNEL_REMINDERS = "soul_reminders"  // Low priority, silent

    /**
     * Creates both notification channels. Safe to call multiple times.
     */
    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // High-priority alarm channel
            val alarmChannel = NotificationChannel(
                CHANNEL_ALARMS,
                "Soul Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical alarms: wake-up, gym, supplements"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 500L, 250L, 500L, 250L, 500L)
                val audioAttr = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), audioAttr)
                enableLights(true)
                lightColor = 0xFF27AE60.toInt()
            }

            // Low-priority reminder channel
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Soul Reminders",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Silent reminders: water intake, meals, transitions"
                enableVibration(false)
                setSound(null, null)
            }

            nm.createNotificationChannel(alarmChannel)
            nm.createNotificationChannel(reminderChannel)
        }
    }

    /**
     * Shows a notification. Uses CHANNEL_ALARMS for loud, CHANNEL_REMINDERS for silent.
     */
    fun showNotification(
        context: Context,
        notifId: Int,
        title:   String,
        body:    String,
        isLoud:  Boolean
    ) {
        createNotificationChannels(context)

        val channelId = if (isLoud) CHANNEL_ALARMS else CHANNEL_REMINDERS
        val priority  = if (isLoud) NotificationCompat.PRIORITY_MAX
                        else         NotificationCompat.PRIORITY_LOW

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(AndroidR.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(priority)
            .setAutoCancel(true)
            .setCategory(
                if (isLoud) NotificationCompat.CATEGORY_ALARM
                else         NotificationCompat.CATEGORY_REMINDER
            )

        if (!isLoud) {
            builder.setSilent(true)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, builder.build())
    }
}
