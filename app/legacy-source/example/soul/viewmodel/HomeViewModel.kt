package com.example.soul.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.soul.data.model.DailyLog
import com.example.soul.data.model.ScheduleBlock
import com.example.soul.data.model.ShiftType
import com.example.soul.data.model.UserProfile
import com.example.soul.data.prefs.PreferencesManager
import com.example.soul.data.schedule.ShiftUtils
import com.example.soul.data.schedule.SoulSchedule
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)

    private val _currentHour = MutableStateFlow(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    val currentHour: StateFlow<Int> = _currentHour.asStateFlow()

    private val _currentMinute = MutableStateFlow(Calendar.getInstance().get(Calendar.MINUTE))
    val currentMinute: StateFlow<Int> = _currentMinute.asStateFlow()

    private val _currentSecond = MutableStateFlow(Calendar.getInstance().get(Calendar.SECOND))
    val currentSecond: StateFlow<Int> = _currentSecond.asStateFlow()

    private val _todaySchedule = MutableStateFlow<List<ScheduleBlock>>(emptyList())
    val todaySchedule: StateFlow<List<ScheduleBlock>> = _todaySchedule.asStateFlow()

    private val _currentBlock = MutableStateFlow<ScheduleBlock?>(null)
    val currentBlock: StateFlow<ScheduleBlock?> = _currentBlock.asStateFlow()

    private val _nextBlock = MutableStateFlow<ScheduleBlock?>(null)
    val nextBlock: StateFlow<ScheduleBlock?> = _nextBlock.asStateFlow()

    private val _shiftType = MutableStateFlow(ShiftUtils.getTodayShiftType())
    val shiftType: StateFlow<ShiftType> = _shiftType.asStateFlow()

    private val _greeting = MutableStateFlow(ShiftUtils.getGreeting())
    val greeting: StateFlow<String> = _greeting.asStateFlow()

    val dailyLog = prefs.dailyLogFlow
    val userProfile = prefs.userProfileFlow

    init {
        loadTodaySchedule()
        startClock()
    }

    private fun loadTodaySchedule() {
        val schedule = ShiftUtils.getTodaySchedule()
        _todaySchedule.value = schedule
        _currentBlock.value = ShiftUtils.getCurrentBlock(schedule)
        _nextBlock.value = ShiftUtils.getNextBlock(schedule)
        _shiftType.value = ShiftUtils.getTodayShiftType()
        _greeting.value = ShiftUtils.getGreeting()
    }

    private fun startClock() {
        viewModelScope.launch {
            while (true) {
                val cal = Calendar.getInstance()
                _currentHour.value = cal.get(Calendar.HOUR_OF_DAY)
                _currentMinute.value = cal.get(Calendar.MINUTE)
                _currentSecond.value = cal.get(Calendar.SECOND)
                _greeting.value = ShiftUtils.getGreeting()

                // Update current/next block every minute
                if (cal.get(Calendar.SECOND) == 0) {
                    val schedule = _todaySchedule.value
                    _currentBlock.value = ShiftUtils.getCurrentBlock(schedule)
                    _nextBlock.value = ShiftUtils.getNextBlock(schedule)
                }

                delay(1000L)
            }
        }
    }

    fun addWater(ml: Int) {
        viewModelScope.launch {
            prefs.addWater(ml)
        }
    }

    fun getMinutesUntilNext(): Long {
        val next = _nextBlock.value ?: return 0L
        return ShiftUtils.minutesUntilBlock(next)
    }

    fun getScheduleForDay(dayOfWeek: Int): List<ScheduleBlock> {
        return SoulSchedule.getScheduleForDay(dayOfWeek)
    }

    fun getShiftTypeForDay(dayOfWeek: Int): ShiftType {
        return SoulSchedule.getShiftTypeForDay(dayOfWeek)
    }
}
