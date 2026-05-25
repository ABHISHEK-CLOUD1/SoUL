package com.example.soul.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.soul.data.model.DailyLog
import com.example.soul.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "soul_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        private val KEY_USER_PROFILE = stringPreferencesKey("user_profile")
        private val KEY_DAILY_LOG = stringPreferencesKey("daily_log")
        private val KEY_ALARM_STATES = stringPreferencesKey("alarm_states")
        private val KEY_WATER_ML = intPreferencesKey("water_ml_today")
        private val KEY_PROTEIN_TODAY = floatPreferencesKey("protein_today")
        private val KEY_CARBS_TODAY = floatPreferencesKey("carbs_today")
        private val KEY_LOG_DATE = stringPreferencesKey("log_date")
    }

    // ─── User Profile ──────────────────────────────────────────────────────────

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_USER_PROFILE]
        if (json != null) {
            try { Json.decodeFromString<UserProfile>(json) } catch (e: Exception) { UserProfile() }
        } else {
            UserProfile()
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_PROFILE] = Json.encodeToString(profile)
        }
    }

    // ─── Daily Water / Macro Log ───────────────────────────────────────────────

    val dailyLogFlow: Flow<DailyLog> = context.dataStore.data.map { prefs ->
        val savedDate = prefs[KEY_LOG_DATE] ?: ""
        val today = com.example.soul.data.schedule.ShiftUtils.todayDateString()
        if (savedDate == today) {
            DailyLog(
                date = today,
                waterMl = prefs[KEY_WATER_ML] ?: 0,
                proteinGrams = prefs[KEY_PROTEIN_TODAY] ?: 0f,
                carbGrams = prefs[KEY_CARBS_TODAY] ?: 0f
            )
        } else {
            // New day — reset
            DailyLog(date = today)
        }
    }

    suspend fun addWater(ml: Int) {
        context.dataStore.edit { prefs ->
            val today = com.example.soul.data.schedule.ShiftUtils.todayDateString()
            val savedDate = prefs[KEY_LOG_DATE] ?: ""
            val currentMl = if (savedDate == today) (prefs[KEY_WATER_ML] ?: 0) else 0
            prefs[KEY_WATER_ML] = currentMl + ml
            prefs[KEY_LOG_DATE] = today
        }
    }

    suspend fun logMacros(proteinG: Float, carbsG: Float) {
        context.dataStore.edit { prefs ->
            val today = com.example.soul.data.schedule.ShiftUtils.todayDateString()
            val savedDate = prefs[KEY_LOG_DATE] ?: ""
            val currentProtein = if (savedDate == today) (prefs[KEY_PROTEIN_TODAY] ?: 0f) else 0f
            val currentCarbs = if (savedDate == today) (prefs[KEY_CARBS_TODAY] ?: 0f) else 0f
            prefs[KEY_PROTEIN_TODAY] = currentProtein + proteinG
            prefs[KEY_CARBS_TODAY] = currentCarbs + carbsG
            prefs[KEY_LOG_DATE] = today
        }
    }

    // ─── Alarm States ──────────────────────────────────────────────────────────

    val alarmStatesFlow: Flow<Map<Int, Boolean>> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_ALARM_STATES] ?: "{}"
        try {
            Json.decodeFromString<Map<String, Boolean>>(json).mapKeys { it.key.toInt() }
        } catch (e: Exception) { emptyMap() }
    }

    suspend fun setAlarmEnabled(alarmId: Int, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_ALARM_STATES] ?: "{}"
            val current = try {
                Json.decodeFromString<MutableMap<String, Boolean>>(json)
            } catch (e: Exception) { mutableMapOf() }
            current[alarmId.toString()] = enabled
            prefs[KEY_ALARM_STATES] = Json.encodeToString(current)
        }
    }
}
