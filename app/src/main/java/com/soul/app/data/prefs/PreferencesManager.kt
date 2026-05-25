package com.soul.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.soul.app.data.model.ActivityLevel
import com.soul.app.data.model.AiChatMessage
import com.soul.app.data.model.DailyLog
import com.soul.app.data.model.DietType
import com.soul.app.data.model.MacroTarget
import com.soul.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "soul_prefs")

/**
 * DataStore-backed preferences manager for Soul.
 * Handles UserProfile, DailyLog, and alarm enabled states.
 */
class PreferencesManager(private val context: Context) {

    companion object {
        // UserProfile keys
        private val KEY_PROFILE_NAME          = stringPreferencesKey("profile_name")
        private val KEY_PROFILE_AGE           = intPreferencesKey("profile_age")
        private val KEY_PROFILE_HEIGHT_CM     = floatPreferencesKey("profile_height_cm")
        private val KEY_PROFILE_WEIGHT_KG     = floatPreferencesKey("profile_weight_kg")
        private val KEY_PROFILE_TARGET_WEIGHT = floatPreferencesKey("profile_target_weight")
        private val KEY_WORK_START            = stringPreferencesKey("work_start")
        private val KEY_WORK_END              = stringPreferencesKey("work_end")
        private val KEY_SLEEP_START           = stringPreferencesKey("sleep_start")
        private val KEY_SLEEP_END             = stringPreferencesKey("sleep_end")
        private val KEY_ACTIVITY_LEVEL        = stringPreferencesKey("activity_level")
        private val KEY_MEALS_PER_DAY         = intPreferencesKey("meals_per_day")
        private val KEY_DIET_TYPE             = stringPreferencesKey("diet_type")
        private val KEY_SMOKING_FREQUENCY     = stringPreferencesKey("smoking_frequency")
        private val KEY_ALCOHOL_FREQUENCY     = stringPreferencesKey("alcohol_frequency")
        private val KEY_ONBOARDING_COMPLETE   = booleanPreferencesKey("onboarding_complete")
        private val KEY_GEMINI_API_KEY        = stringPreferencesKey("gemini_api_key")

        private val KEY_MACRO_TARGET          = stringPreferencesKey("macro_target")
        private val KEY_AI_MEMORY             = stringPreferencesKey("ai_memory")

        // DailyLog keys (keyed by today's date)
        private val KEY_LOG_DATE              = stringPreferencesKey("log_date")
        private val KEY_LOG_WATER_ML          = intPreferencesKey("log_water_ml")
        private val KEY_LOG_PROTEIN_G         = floatPreferencesKey("log_protein_g")
        private val KEY_LOG_CARBS_G           = floatPreferencesKey("log_carbs_g")
        private val KEY_LOG_CALORIES          = intPreferencesKey("log_calories")

        // Alarm states stored as a JSON string: { "id": enabled }
        private val KEY_ALARM_STATES          = stringPreferencesKey("alarm_states")
    }

    // ─── UserProfile ──────────────────────────────────────────────────────────

    val userProfile: Flow<UserProfile> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            UserProfile(
                name           = prefs[KEY_PROFILE_NAME]          ?: "Abhishek",
                age            = prefs[KEY_PROFILE_AGE]           ?: 23,
                heightCm       = prefs[KEY_PROFILE_HEIGHT_CM]     ?: 172f,
                weightKg       = prefs[KEY_PROFILE_WEIGHT_KG]     ?: 96f,
                targetWeightKg = prefs[KEY_PROFILE_TARGET_WEIGHT] ?: 75f,
                workStart      = prefs[KEY_WORK_START]            ?: "17:30",
                workEnd        = prefs[KEY_WORK_END]              ?: "03:00",
                sleepStart     = prefs[KEY_SLEEP_START]           ?: "05:00",
                sleepEnd       = prefs[KEY_SLEEP_END]             ?: "13:00",
                activityLevel  = parseEnum(prefs[KEY_ACTIVITY_LEVEL], ActivityLevel.MODERATE),
                mealsPerDay    = prefs[KEY_MEALS_PER_DAY]         ?: 3,
                dietType       = parseEnum(prefs[KEY_DIET_TYPE], DietType.EGGITARIAN),
                smokingFrequency = prefs[KEY_SMOKING_FREQUENCY]   ?: "None",
                alcoholFrequency = prefs[KEY_ALCOHOL_FREQUENCY]   ?: "None",
                onboardingComplete = prefs[KEY_ONBOARDING_COMPLETE] ?: false,
                geminiApiKey   = prefs[KEY_GEMINI_API_KEY]        ?: ""
            )
        }

    suspend fun saveUserProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PROFILE_NAME]          = profile.name
            prefs[KEY_PROFILE_AGE]           = profile.age
            prefs[KEY_PROFILE_HEIGHT_CM]     = profile.heightCm
            prefs[KEY_PROFILE_WEIGHT_KG]     = profile.weightKg
            prefs[KEY_PROFILE_TARGET_WEIGHT] = profile.targetWeightKg
            prefs[KEY_WORK_START]            = profile.workStart
            prefs[KEY_WORK_END]              = profile.workEnd
            prefs[KEY_SLEEP_START]           = profile.sleepStart
            prefs[KEY_SLEEP_END]             = profile.sleepEnd
            prefs[KEY_ACTIVITY_LEVEL]        = profile.activityLevel.name
            prefs[KEY_MEALS_PER_DAY]         = profile.mealsPerDay
            prefs[KEY_DIET_TYPE]             = profile.dietType.name
            prefs[KEY_SMOKING_FREQUENCY]     = profile.smokingFrequency
            prefs[KEY_ALCOHOL_FREQUENCY]     = profile.alcoholFrequency
            prefs[KEY_ONBOARDING_COMPLETE]   = profile.onboardingComplete
            prefs[KEY_GEMINI_API_KEY]        = profile.geminiApiKey
        }
    }

    val macroTarget: Flow<MacroTarget> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> parseMacroTarget(prefs[KEY_MACRO_TARGET]) }

    suspend fun saveMacroTarget(target: MacroTarget) {
        context.dataStore.edit { prefs ->
            prefs[KEY_MACRO_TARGET] = JSONObject().apply {
                put("waterLiters", target.waterLiters)
                put("proteinGrams", target.proteinGrams)
                put("carbGrams", target.carbGrams)
                put("calorieTarget", target.calorieTarget)
                put("breakfastPlan", target.breakfastPlan)
                put("lunchPlan", target.lunchPlan)
                put("dinnerPlan", target.dinnerPlan)
            }.toString()
        }
    }

    val aiMemory: Flow<List<AiChatMessage>> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> parseAiMemory(prefs[KEY_AI_MEMORY]) }

    suspend fun appendAiMemory(userMessage: AiChatMessage, modelMessage: AiChatMessage) {
        context.dataStore.edit { prefs ->
            val messages = (parseAiMemory(prefs[KEY_AI_MEMORY]) + userMessage + modelMessage).takeLast(30)
            prefs[KEY_AI_MEMORY] = JSONArray().apply {
                messages.forEach { msg ->
                    put(JSONObject().apply {
                        put("role", msg.role)
                        put("content", msg.content)
                        put("createdAt", msg.createdAt)
                    })
                }
            }.toString()
        }
    }

    // ─── DailyLog ─────────────────────────────────────────────────────────────

    val dailyLog: Flow<DailyLog> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            val today   = LocalDate.now().toString()
            val logDate = prefs[KEY_LOG_DATE] ?: ""

            // Reset if it's a new day
            if (logDate != today) {
                DailyLog(date = today)
            } else {
                DailyLog(
                    date             = today,
                    waterMl          = prefs[KEY_LOG_WATER_ML]   ?: 0,
                    proteinGrams     = prefs[KEY_LOG_PROTEIN_G]  ?: 0f,
                    carbGrams        = prefs[KEY_LOG_CARBS_G]    ?: 0f,
                    caloriesConsumed = prefs[KEY_LOG_CALORIES]   ?: 0
                )
            }
        }

    suspend fun saveDailyLog(log: DailyLog) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LOG_DATE]      = log.date
            prefs[KEY_LOG_WATER_ML]  = log.waterMl
            prefs[KEY_LOG_PROTEIN_G] = log.proteinGrams
            prefs[KEY_LOG_CARBS_G]   = log.carbGrams
            prefs[KEY_LOG_CALORIES]  = log.caloriesConsumed
        }
    }

    suspend fun addWater(ml: Int) {
        val today = LocalDate.now().toString()
        context.dataStore.edit { prefs ->
            val currentDate = prefs[KEY_LOG_DATE] ?: ""
            val currentWater = if (currentDate == today) prefs[KEY_LOG_WATER_ML] ?: 0 else 0
            prefs[KEY_LOG_DATE]     = today
            prefs[KEY_LOG_WATER_ML] = currentWater + ml
        }
    }

    // ─── Alarm States ─────────────────────────────────────────────────────────

    val alarmStates: Flow<Map<Int, Boolean>> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            val json = prefs[KEY_ALARM_STATES] ?: return@map emptyMap()
            parseAlarmStates(json)
        }

    suspend fun setAlarmEnabled(alarmId: Int, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val existing = parseAlarmStates(prefs[KEY_ALARM_STATES] ?: "{}").toMutableMap()
            existing[alarmId] = enabled
            prefs[KEY_ALARM_STATES] = serializeAlarmStates(existing)
        }
    }

    private fun parseAlarmStates(json: String): Map<Int, Boolean> {
        return try {
            val obj = JSONObject(json)
            obj.keys().asSequence().associate { key -> key.toInt() to obj.getBoolean(key) }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun serializeAlarmStates(map: Map<Int, Boolean>): String {
        val obj = JSONObject()
        map.forEach { (id, enabled) -> obj.put(id.toString(), enabled) }
        return obj.toString()
    }

    private inline fun <reified T : Enum<T>> parseEnum(value: String?, fallback: T): T =
        value?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback

    private fun parseMacroTarget(json: String?): MacroTarget {
        if (json.isNullOrBlank()) return MacroTarget()
        return try {
            val obj = JSONObject(json)
            MacroTarget(
                waterLiters = obj.optDouble("waterLiters", 3.2).toFloat(),
                proteinGrams = obj.optDouble("proteinGrams", 140.0).toFloat(),
                carbGrams = obj.optDouble("carbGrams", 180.0).toFloat(),
                calorieTarget = obj.optInt("calorieTarget", 1850),
                breakfastPlan = obj.optString("breakfastPlan", MacroTarget().breakfastPlan),
                lunchPlan = obj.optString("lunchPlan", MacroTarget().lunchPlan),
                dinnerPlan = obj.optString("dinnerPlan", MacroTarget().dinnerPlan)
            )
        } catch (e: Exception) {
            MacroTarget()
        }
    }

    private fun parseAiMemory(json: String?): List<AiChatMessage> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                AiChatMessage(
                    role = obj.optString("role", "user"),
                    content = obj.optString("content", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }.filter { it.content.isNotBlank() }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
