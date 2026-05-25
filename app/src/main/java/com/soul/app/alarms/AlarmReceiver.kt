package com.soul.app.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver that fires when an AlarmManager alarm triggers.
 * Reads alarm metadata from Intent extras and delegates to NotificationHelper.
 */
class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_ALARM_ID    = "alarm_id"
        const val EXTRA_ALARM_LABEL = "alarm_label"
        const val EXTRA_IS_LOUD     = "is_loud"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        val label   = intent.getStringExtra(EXTRA_ALARM_LABEL) ?: "Soul Reminder"
        val isLoud  = intent.getBooleanExtra(EXTRA_IS_LOUD, false)

        // Build a contextual body based on the label content
        val body = buildNotificationBody(label)

        NotificationHelper.showNotification(
            context    = context,
            notifId    = alarmId,
            title      = label,
            body       = body,
            isLoud     = isLoud
        )
    }

    private fun buildNotificationBody(label: String): String = when {
        label.contains("Wake Up", ignoreCase = true)  -> "Rise and shine! Your day starts now. 🌅"
        label.contains("Gym",     ignoreCase = true)  -> "Time to hit the weights! Stay strong. 💪"
        label.contains("Whey",    ignoreCase = true)  -> "Post-workout protein window! Shake it up. 🥤"
        label.contains("Breakfast", ignoreCase = true) || label.contains("Meal", ignoreCase = true)
                                                        -> "Fuel up! Nutrition drives performance. 🍳"
        label.contains("Dinner",  ignoreCase = true)  -> "Dinner time — eat well, recover well. 🍽️"
        label.contains("Water",   ignoreCase = true)  -> "Stay hydrated — sip your water now. 💧"
        label.contains("Work Call", ignoreCase = true) -> "Work call in 5 minutes. Get ready! 📞"
        label.contains("Sleep", ignoreCase = true) ||
        label.contains("Prepare for Sleep", ignoreCase = true) -> "Wind down and prepare for sleep. 😴"
        else                                           -> "Your Soul reminder is here. ✅"
    }
}
