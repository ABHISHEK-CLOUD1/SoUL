package com.example.soul.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.soul.data.model.AlarmItem
import com.example.soul.data.model.ShiftType
import java.util.Calendar

object AlarmScheduler {

    const val EXTRA_ALARM_ID = "alarm_id"
    const val EXTRA_ALARM_LABEL = "alarm_label"
    const val EXTRA_IS_LOUD = "is_loud"
    const val ACTION_ALARM = "com.example.soul.ALARM_TRIGGER"

    /** Default alarms for each shift type */
    fun getDefaultAlarms(shiftType: ShiftType): List<AlarmItem> = when (shiftType) {
        ShiftType.AM_SHIFT -> listOf(
            AlarmItem(1, "⏰ Wake Up", 6, 0, isLoud = true, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(2, "💧 Morning Water Flush", 6, 5, isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(3, "🍳 Breakfast Time", 9, 0, isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(4, "💧 Water Reminder", 11, 0, isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(5, "🥗 Light Lunch", 14, 15, isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(6, "💪 Gym Time!", 18, 0, isLoud = true, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(7, "💧 Gym Water Reminder", 18, 30, isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(8, "🥤 Whey Protein!", 19, 30, isLoud = true, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(9, "🍽️ Dinner Time", 20, 0, isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
            AlarmItem(10, "😴 Prepare for Sleep", 22, 0, isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT))
        )
        ShiftType.PM_SHIFT -> listOf(
            AlarmItem(11, "⏰ Wake Up", 13, 0, isLoud = true, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(12, "💧 Morning Water Flush", 13, 5, isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(13, "🍳 Breakfast Time", 14, 15, isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(14, "💧 Water Reminder", 15, 30, isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(15, "📞 Work Call in 5 min!", 17, 25, isLoud = true, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(16, "💪 FLEX Gym Slot", 18, 15, isLoud = true, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(17, "🥤 Whey Protein (FLEX)", 19, 30, isLoud = true, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(18, "🍽️ Dinner (FLEX)", 20, 0, isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT)),
            AlarmItem(19, "💧 Hydration Check", 22, 0, isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT))
        )
        ShiftType.OFF -> listOf(
            AlarmItem(21, "⏰ Wake Up (Day Off)", 13, 0, isLoud = true, shiftTypes = listOf(ShiftType.OFF)),
            AlarmItem(22, "💧 Morning Water Flush", 13, 5, isLoud = false, shiftTypes = listOf(ShiftType.OFF)),
            AlarmItem(23, "🍳 Breakfast Time", 14, 15, isLoud = false, shiftTypes = listOf(ShiftType.OFF)),
            AlarmItem(24, "💧 Water Reminder", 16, 0, isLoud = false, shiftTypes = listOf(ShiftType.OFF)),
            AlarmItem(25, "💪 Gym Time!", 18, 0, isLoud = true, shiftTypes = listOf(ShiftType.OFF)),
            AlarmItem(26, "🥤 Whey Protein!", 19, 30, isLoud = true, shiftTypes = listOf(ShiftType.OFF)),
            AlarmItem(27, "🍽️ Dinner Time", 20, 0, isLoud = false, shiftTypes = listOf(ShiftType.OFF))
        )
    }

    fun scheduleAllAlarmsForToday(context: Context, shiftType: ShiftType) {
        val alarms = getDefaultAlarms(shiftType)
        alarms.filter { it.isEnabled }.forEach { scheduleAlarm(context, it) }
    }

    fun scheduleAlarm(context: Context, item: AlarmItem) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_ALARM
            putExtra(EXTRA_ALARM_ID, item.id)
            putExtra(EXTRA_ALARM_LABEL, item.label)
            putExtra(EXTRA_IS_LOUD, item.isLoud)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            item.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, item.hour)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // If time has passed today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAlarmClock(
                        AlarmManager.AlarmClockInfo(cal.timeInMillis, pendingIntent),
                        pendingIntent
                    )
                } else {
                    // Fallback to inexact alarm
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        cal.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(cal.timeInMillis, pendingIntent),
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Permission not granted yet
        }
    }

    fun cancelAlarm(context: Context, alarmId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager.cancel(it) }
    }

    fun cancelAllAlarms(context: Context) {
        ShiftType.entries.forEach { shift ->
            getDefaultAlarms(shift).forEach { alarm ->
                cancelAlarm(context, alarm.id)
            }
        }
    }
}
