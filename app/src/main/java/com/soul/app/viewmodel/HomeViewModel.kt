package com.soul.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soul.app.ai.GeminiService
import com.soul.app.data.model.AiChatMessage
import com.soul.app.data.model.DailyLog
import com.soul.app.data.model.MacroTarget
import com.soul.app.data.model.ScheduleBlock
import com.soul.app.data.model.UserProfile
import com.soul.app.data.prefs.PreferencesManager
import com.soul.app.data.schedule.ShiftUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalTime

/**
 * ViewModel for the Home screen.
 * Provides live clock, current/next block, and water intake tracking.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)
    private val geminiService = GeminiService()

    // ─── Live Clock ───────────────────────────────────────────────────────────

    private val _currentTime = MutableStateFlow(LocalTime.now())
    val currentTime: StateFlow<LocalTime> = _currentTime.asStateFlow()

    // ─── Schedule ─────────────────────────────────────────────────────────────

    private val _todaySchedule = MutableStateFlow(ShiftUtils.getTodaySchedule())
    val todaySchedule: StateFlow<List<ScheduleBlock>> = _todaySchedule.asStateFlow()

    private val _currentBlock = MutableStateFlow<ScheduleBlock?>(null)
    val currentBlock: StateFlow<ScheduleBlock?> = _currentBlock.asStateFlow()

    private val _nextBlock = MutableStateFlow<ScheduleBlock?>(null)
    val nextBlock: StateFlow<ScheduleBlock?> = _nextBlock.asStateFlow()

    private val _minutesUntilNext = MutableStateFlow(0L)
    val minutesUntilNext: StateFlow<Long> = _minutesUntilNext.asStateFlow()

    // ─── Daily Log ────────────────────────────────────────────────────────────

    val dailyLog: StateFlow<DailyLog> = prefs.dailyLog
        .stateIn(viewModelScope, SharingStarted.Lazily, DailyLog(date = java.time.LocalDate.now().toString()))

    val userProfile: StateFlow<UserProfile> = prefs.userProfile
        .stateIn(viewModelScope, SharingStarted.Lazily, UserProfile())

    val macroTarget: StateFlow<MacroTarget> = prefs.macroTarget
        .stateIn(viewModelScope, SharingStarted.Lazily, MacroTarget())

    val aiMemory: StateFlow<List<AiChatMessage>> = prefs.aiMemory
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _aiAnswer = MutableStateFlow("")
    val aiAnswer: StateFlow<String> = _aiAnswer.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // ─── Shift Type ───────────────────────────────────────────────────────────

    val shiftType = ShiftUtils.getTodayShiftType()

    // ─── Greeting ─────────────────────────────────────────────────────────────

    private val _greeting = MutableStateFlow(computeGreeting())
    val greeting: StateFlow<String> = _greeting.asStateFlow()

    private var clockJob: Job? = null

    init {
        startClock()
        refreshSchedule()
    }

    private fun startClock() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                val now = LocalTime.now()
                _currentTime.value = now
                _greeting.value    = computeGreeting()
                updateActiveBlocks()
                delay(1_000L)
            }
        }
    }

    private fun updateActiveBlocks() {
        val schedule = _todaySchedule.value
        val current  = ShiftUtils.getCurrentBlock(schedule)
        val next     = ShiftUtils.getNextBlock(schedule)
        _currentBlock.value      = current
        _nextBlock.value         = next
        _minutesUntilNext.value  = next?.let { ShiftUtils.minutesUntilBlock(it) } ?: 0L
    }

    private fun refreshSchedule() {
        _todaySchedule.value = ShiftUtils.getTodaySchedule()
        updateActiveBlocks()
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    fun addWater(ml: Int) {
        viewModelScope.launch {
            prefs.addWater(ml)
        }
    }

    fun askSoul(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return
        viewModelScope.launch {
            _isAiLoading.value = true
            val answer = geminiService.answerSoulQuestion(
                profile = userProfile.value,
                target = macroTarget.value,
                history = aiMemory.value,
                query = cleanQuery
            )
            _aiAnswer.value = answer
            prefs.appendAiMemory(
                AiChatMessage(role = "user", content = cleanQuery),
                AiChatMessage(role = "model", content = answer)
            )
            _isAiLoading.value = false
        }
    }

    private fun computeGreeting(): String {
        val hour = LocalTime.now().hour
        return when {
            hour in 5..11  -> "Hi Abhishek, good morning"
            hour in 12..17 -> "Hi Abhishek, good afternoon"
            hour in 18..21 -> "Hi Abhishek, good evening"
            else           -> "Hi Abhishek, time to wind down"
        }
    }

    override fun onCleared() {
        super.onCleared()
        clockJob?.cancel()
    }
}

