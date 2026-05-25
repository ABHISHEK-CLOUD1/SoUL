package com.example.soul.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.soul.data.schedule.ShiftUtils

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Re-schedule today's alarms after device reboot
            val shiftType = ShiftUtils.getTodayShiftType()
            AlarmScheduler.scheduleAllAlarmsForToday(context, shiftType)
        }
    }
}
