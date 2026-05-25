package com.soul.app

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.soul.app.alarms.AlarmScheduler
import com.soul.app.alarms.NotificationHelper
import com.soul.app.data.schedule.ShiftUtils
import com.soul.app.navigation.SoulNavigation
import com.soul.app.ui.theme.SoulTheme

class MainActivity : ComponentActivity() {

    // ── Permission Launchers ──────────────────────────────────────────────────

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) scheduleAlarmsForToday()
        }

    // ─────────────────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channels early
        NotificationHelper.createNotificationChannels(this)

        // Request permissions then schedule alarms
        requestPermissionsAndScheduleAlarms()

        setContent {
            SoulTheme {
                SoulNavigation()
            }
        }
    }

    // ─── Permissions & Alarm Setup ────────────────────────────────────────────

    private fun requestPermissionsAndScheduleAlarms() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+: request POST_NOTIFICATIONS
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    checkExactAlarmPermissionAndSchedule()
                }
                else -> {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            checkExactAlarmPermissionAndSchedule()
        }
    }

    private fun checkExactAlarmPermissionAndSchedule() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                // Redirect user to settings to grant SCHEDULE_EXACT_ALARM
                try {
                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(intent)
                } catch (e: Exception) {
                    // Settings page not available; alarms will use inexact fallback
                }
            }
        }
        // Schedule regardless — AlarmScheduler handles the SecurityException fallback
        scheduleAlarmsForToday()
    }

    private fun scheduleAlarmsForToday() {
        val shiftType = ShiftUtils.getTodayShiftType()
        AlarmScheduler.scheduleAllAlarmsForToday(this, shiftType)
    }
}
