package com.example.soul.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.soul.ai.GeminiService
import com.example.soul.data.model.MacroTarget
import com.example.soul.data.prefs.PreferencesManager
import com.example.soul.data.schedule.ShiftUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MacroViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)
    private val geminiService = GeminiService()

    private val _macroTarget = MutableStateFlow(MacroTarget())
    val macroTarget: StateFlow<MacroTarget> = _macroTarget.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val dailyLog = prefs.dailyLogFlow
    val userProfile = prefs.userProfileFlow

    init {
        // Calculate initial static macros on load
        viewModelScope.launch {
            val profile = prefs.userProfileFlow.first()
            val shiftType = ShiftUtils.getTodayShiftType()
            _macroTarget.value = geminiService.calculateStaticMacros(profile, shiftType)
        }
    }

    fun recalculateMacros() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val profile = prefs.userProfileFlow.first()
                val shiftType = ShiftUtils.getTodayShiftType()
                _macroTarget.value = geminiService.calculateMacros(profile, shiftType)
            } catch (e: Exception) {
                _error.value = "Recalculation failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logMeal(proteinG: Float, carbsG: Float) {
        viewModelScope.launch {
            prefs.logMacros(proteinG, carbsG)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
