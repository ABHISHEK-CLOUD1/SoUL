package com.soul.app.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.soul.app.data.schedule.ShiftUtils

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AlarmScheduler.scheduleAllAlarmsForToday(context, ShiftUtils.getTodayShiftType())
        }
    }
}
