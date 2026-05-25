package com.soul.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soul.app.alarms.AlarmScheduler
import com.soul.app.data.model.AlarmItem
import com.soul.app.data.model.ShiftType
import com.soul.app.data.prefs.PreferencesManager
import com.soul.app.data.schedule.ShiftUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Alarms screen.
 * Manages alarm state, toggling, and custom alarm creation.
 */
class AlarmsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs     = PreferencesManager(application)
    private val context   = application.applicationContext
    val shiftType: ShiftType = ShiftUtils.getTodayShiftType()

    // ─── Alarm List ───────────────────────────────────────────────────────────

    private val _alarms = MutableStateFlow(AlarmScheduler.getAlarmsForShift(shiftType))
    val alarms: StateFlow<List<AlarmItem>> = _alarms.asStateFlow()

    // ─── Persisted Enabled States ─────────────────────────────────────────────

    private val alarmStates: StateFlow<Map<Int, Boolean>> = prefs.alarmStates
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    init {
        // Sync persisted enabled states with alarm list
        viewModelScope.launch {
            alarmStates.collect { states ->
                _alarms.value = _alarms.value.map { alarm ->
                    val persisted = states[alarm.id]
                    if (persisted != null) alarm.copy(isEnabled = persisted) else alarm
                }
            }
        }
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    fun toggleAlarm(id: Int, enabled: Boolean) {
        viewModelScope.launch {
            // Update in-memory list
            _alarms.value = _alarms.value.map { alarm ->
                if (alarm.id == id) alarm.copy(isEnabled = enabled) else alarm
            }
            // Persist state
            prefs.setAlarmEnabled(id, enabled)
            // Schedule or cancel
            val alarm = _alarms.value.find { it.id == id }
            if (alarm != null) {
                if (enabled) AlarmScheduler.scheduleAlarm(context, alarm)
                else         AlarmScheduler.cancelAlarm(context, alarm)
            }
        }
    }

    fun addCustomAlarm(label: String, hour: Int, minute: Int, isLoud: Boolean) {
        viewModelScope.launch {
            val newId = (_alarms.value.maxOfOrNull { it.id } ?: 999) + 1
            val newAlarm = AlarmItem(
                id         = newId,
                label      = label,
                hour       = hour,
                minute     = minute,
                isEnabled  = true,
                isLoud     = isLoud,
                shiftTypes = ShiftType.entries.toList()
            )
            _alarms.value = _alarms.value + newAlarm
            prefs.setAlarmEnabled(newId, true)
            AlarmScheduler.scheduleAlarm(context, newAlarm)
        }
    }

    fun rescheduleAllForToday() {
        viewModelScope.launch {
            AlarmScheduler.scheduleAllAlarmsForToday(context, shiftType)
        }
    }
}
