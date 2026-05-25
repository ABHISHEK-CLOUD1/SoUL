package com.soul.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soul.app.ai.GeminiService
import com.soul.app.data.model.DailyLog
import com.soul.app.data.model.MacroTarget
import com.soul.app.data.prefs.PreferencesManager
import com.soul.app.data.schedule.ShiftUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * ViewModel for the Macros screen.
 * Handles macro targets, logging, and AI recalculation.
 */
class MacroViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs          = PreferencesManager(application)
    private val geminiService  = GeminiService()
    val shiftType              = ShiftUtils.getTodayShiftType()

    // ─── Macro Target ─────────────────────────────────────────────────────────

    private val _macroTarget = MutableStateFlow(MacroTarget())
    val macroTarget: StateFlow<MacroTarget> = _macroTarget.asStateFlow()

    // ─── Loading / Error ──────────────────────────────────────────────────────

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // ─── Daily Log (for macro progress) ──────────────────────────────────────

    val dailyLog: StateFlow<DailyLog> = prefs.dailyLog
        .stateIn(viewModelScope, SharingStarted.Lazily, DailyLog(date = LocalDate.now().toString()))

    // ─── User Profile ─────────────────────────────────────────────────────────

    val userProfile = prefs.userProfile
        .stateIn(viewModelScope, SharingStarted.Lazily, com.soul.app.data.model.UserProfile())

    init {
        recalculateMacros()
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    fun recalculateMacros() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value     = null
            try {
                val profile = userProfile.value
                val result  = geminiService.calculateMacros(profile, shiftType)
                _macroTarget.value = result
                prefs.saveMacroTarget(result)
            } catch (e: Exception) {
                _error.value = "Calculation failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logMeal(proteinG: Float, carbsG: Float) {
        viewModelScope.launch {
            val current = dailyLog.value
            val calories = ((proteinG * 4) + (carbsG * 4)).toInt()
            prefs.saveDailyLog(
                current.copy(
                    proteinGrams     = current.proteinGrams + proteinG,
                    carbGrams        = current.carbGrams + carbsG,
                    caloriesConsumed = current.caloriesConsumed + calories
                )
            )
        }
    }

    fun logWater(ml: Int) {
        viewModelScope.launch {
            prefs.addWater(ml)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
