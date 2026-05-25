package com.soul.app.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.soul.app.data.model.AlarmItem
import com.soul.app.data.model.ShiftType
import java.util.Calendar

/**
 * Schedules and cancels alarms using AlarmManager.
 */
object AlarmScheduler {

    private const val EXTRA_ALARM_ID    = "alarm_id"
    private const val EXTRA_ALARM_LABEL = "alarm_label"
    private const val EXTRA_IS_LOUD     = "is_loud"

    // ─── Alarm Definitions Per Shift ──────────────────────────────────────────

    private fun amShiftAlarms(): List<AlarmItem> = listOf(
        AlarmItem(id = 101, label = "⏰ Wake Up! AM Shift",        hour = 6,  minute = 0,  isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 102, label = "💧 Water – Morning Flush",    hour = 6,  minute = 5,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 103, label = "💧 Water – Work Sip",         hour = 7,  minute = 0,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 104, label = "🍳 Breakfast Time",           hour = 9,  minute = 0,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 105, label = "💧 Water – Mid-Work Sip",     hour = 9,  minute = 30, isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 106, label = "🥗 Light Meal",               hour = 14, minute = 15, isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 107, label = "💪 Gym Time!",                hour = 18, minute = 0,  isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 108, label = "🥤 Whey Protein – Post Gym",  hour = 19, minute = 30, isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 109, label = "🍽️ Dinner Time",              hour = 20, minute = 0,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT)),
        AlarmItem(id = 110, label = "😴 Prepare for Sleep",        hour = 22, minute = 0,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.AM_SHIFT))
    )

    private fun pmShiftAlarms(): List<AlarmItem> = listOf(
        AlarmItem(id = 201, label = "⏰ Wake Up! PM Shift",        hour = 13, minute = 0,  isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.PM_SHIFT)),
        AlarmItem(id = 202, label = "💧 Water – Morning Flush",    hour = 13, minute = 5,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT)),
        AlarmItem(id = 203, label = "🍳 Heavy Breakfast",          hour = 14, minute = 15, isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT)),
        AlarmItem(id = 204, label = "💧 Water – Afternoon Sip",    hour = 15, minute = 0,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT)),
        AlarmItem(id = 205, label = "📞 Work Call Prep",           hour = 17, minute = 25, isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.PM_SHIFT)),
        AlarmItem(id = 206, label = "💪 Gym / Work Start (FLEX)",  hour = 18, minute = 15, isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.PM_SHIFT)),
        AlarmItem(id = 207, label = "🥤 Whey Protein (FLEX)",      hour = 19, minute = 30, isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.PM_SHIFT)),
        AlarmItem(id = 208, label = "🍽️ Dinner (FLEX 8:45 PM)",   hour = 20, minute = 0,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.PM_SHIFT))
    )

    private fun offAlarms(): List<AlarmItem> = listOf(
        AlarmItem(id = 301, label = "⏰ Wake Up! Day Off",         hour = 13, minute = 0,  isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.OFF)),
        AlarmItem(id = 302, label = "💧 Water – Morning Flush",    hour = 13, minute = 5,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.OFF)),
        AlarmItem(id = 303, label = "🍳 Heavy Breakfast",          hour = 14, minute = 15, isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.OFF)),
        AlarmItem(id = 304, label = "💪 Gym Time! (FLEX)",         hour = 18, minute = 0,  isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.OFF)),
        AlarmItem(id = 305, label = "🥤 Whey Protein – Post Gym",  hour = 19, minute = 30, isEnabled = true,  isLoud = true,  shiftTypes = listOf(ShiftType.OFF)),
        AlarmItem(id = 306, label = "🍽️ Dinner Time",              hour = 20, minute = 0,  isEnabled = true,  isLoud = false, shiftTypes = listOf(ShiftType.OFF))
    )

    fun getAlarmsForShift(shiftType: ShiftType): List<AlarmItem> = when (shiftType) {
        ShiftType.AM_SHIFT -> amShiftAlarms()
        ShiftType.PM_SHIFT -> pmShiftAlarms()
        ShiftType.OFF      -> offAlarms()
    }

    // ─── Scheduling ───────────────────────────────────────────────────────────

    fun scheduleAllAlarmsForToday(context: Context, shiftType: ShiftType) {
        val alarms = getAlarmsForShift(shiftType).filter { it.isEnabled }
        alarms.forEach { scheduleAlarm(context, it) }
    }

    fun cancelAllAlarms(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val allAlarms = amShiftAlarms() + pmShiftAlarms() + offAlarms()
        allAlarms.forEach { item ->
            val intent = buildIntent(context, item)
            val pi = PendingIntent.getBroadcast(
                context, item.id, intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pi?.let { am.cancel(it) }
        }
    }

    fun scheduleAlarm(context: Context, item: AlarmItem) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, item.hour)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // If time already passed today, don't reschedule to tomorrow (one-shot for today only)
            if (timeInMillis <= System.currentTimeMillis()) return
        }

        val intent = buildIntent(context, item)
        val pi = PendingIntent.getBroadcast(
            context, item.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pi)
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pi)
            }
        } catch (e: SecurityException) {
            // SCHEDULE_EXACT_ALARM not granted; fall back to inexact
            am.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pi)
        }
    }

    fun cancelAlarm(context: Context, item: AlarmItem) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = buildIntent(context, item)
        val pi = PendingIntent.getBroadcast(
            context, item.id, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        am.cancel(pi)
    }

    private fun buildIntent(context: Context, item: AlarmItem): Intent =
        Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID,    item.id)
            putExtra(EXTRA_ALARM_LABEL, item.label)
            putExtra(EXTRA_IS_LOUD,     item.isLoud)
        }
}
