package com.example.soul.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.soul.alarms.AlarmScheduler
import com.example.soul.data.model.AlarmItem
import com.example.soul.data.model.ShiftType
import com.example.soul.data.prefs.PreferencesManager
import com.example.soul.data.schedule.ShiftUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)
    private val context = application.applicationContext

    private val _todayShiftType = MutableStateFlow(ShiftUtils.getTodayShiftType())
    val todayShiftType: StateFlow<ShiftType> = _todayShiftType.asStateFlow()

    private val _alarms = MutableStateFlow<List<AlarmItem>>(emptyList())
    val alarms: StateFlow<List<AlarmItem>> = _alarms.asStateFlow()

    init {
        loadAlarms()
    }

    private fun loadAlarms() {
        viewModelScope.launch {
            val shiftType = ShiftUtils.getTodayShiftType()
            _todayShiftType.value = shiftType
            val defaultAlarms = AlarmScheduler.getDefaultAlarms(shiftType)
            val savedStates = prefs.alarmStatesFlow.first()

            // Apply saved enabled states to defaults
            _alarms.value = defaultAlarms.map { alarm ->
                alarm.copy(isEnabled = savedStates[alarm.id] ?: alarm.isEnabled)
            }
        }
    }

    fun toggleAlarm(alarmId: Int, enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAlarmEnabled(alarmId, enabled)
            _alarms.value = _alarms.value.map { alarm ->
                if (alarm.id == alarmId) alarm.copy(isEnabled = enabled) else alarm
            }
            // Schedule or cancel
            val alarm = _alarms.value.find { it.id == alarmId }
            if (alarm != null) {
                if (enabled) {
                    AlarmScheduler.scheduleAlarm(context, alarm)
                } else {
                    AlarmScheduler.cancelAlarm(context, alarmId)
                }
            }
        }
    }

    fun addCustomAlarm(label: String, hour: Int, minute: Int, isLoud: Boolean) {
        val newId = 1000 + _alarms.value.filter { it.isCustom }.size
        val newAlarm = AlarmItem(
            id = newId,
            label = label,
            hour = hour,
            minute = minute,
            isEnabled = true,
            isLoud = isLoud,
            shiftTypes = ShiftType.entries.toList(),
            isCustom = true
        )
        _alarms.value = _alarms.value + newAlarm
        AlarmScheduler.scheduleAlarm(context, newAlarm)
    }

    fun rescheduleAll() {
        val enabled = _alarms.value.filter { it.isEnabled }
        enabled.forEach { AlarmScheduler.scheduleAlarm(context, it) }
    }
}
