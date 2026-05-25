package com.example.soul.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmScheduler.ACTION_ALARM) return

        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, 0)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Soul Reminder"
        val isLoud = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_LOUD, false)

        NotificationHelper.showNotification(context, label, getSubtext(label), isLoud, alarmId)
    }

    private fun getSubtext(label: String): String = when {
        label.contains("Wake") -> "Time to start your day, Soul! 🌟"
        label.contains("Gym") || label.contains("Workout") -> "Let's crush it! 💪 Your gym slot is ready."
        label.contains("Whey") || label.contains("Protein") -> "Don't forget your post-workout shake! 🥤"
        label.contains("Breakfast") || label.contains("Dinner") || label.contains("Meal") ||
                label.contains("Lunch") -> "Fuel your body right! 🍽️"
        label.contains("Water") || label.contains("Hydration") -> "Stay hydrated! Drink up 💧"
        label.contains("Sleep") || label.contains("Prepare for Sleep") -> "Wind down — great day, Soul! 😴"
        label.contains("Work Call") -> "Work call starting soon — get ready! 📞"
        else -> "Your Soul reminder is here ✨"
    }
}
