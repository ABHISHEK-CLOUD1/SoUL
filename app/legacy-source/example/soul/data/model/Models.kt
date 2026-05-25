package com.example.soul.data.model

import kotlinx.serialization.Serializable

// ─── Schedule Categories ───────────────────────────────────────────────────────
enum class ScheduleCategory {
    SLEEP, WORK, MEAL, GYM, FREE, PREP, COMMUTE, FLEX;

    val displayName: String get() = when (this) {
        SLEEP -> "Sleep"
        WORK -> "Work"
        MEAL -> "Meal"
        GYM -> "Gym"
        FREE -> "Free Time"
        PREP -> "Preparation"
        COMMUTE -> "Commute"
        FLEX -> "Flex Slot"
    }

    val emoji: String get() = when (this) {
        SLEEP -> "😴"
        WORK -> "💻"
        MEAL -> "🍽️"
        GYM -> "💪"
        FREE -> "🌿"
        PREP -> "🛁"
        COMMUTE -> "🚶"
        FLEX -> "🔄"
    }
}

// ─── Shift Types ───────────────────────────────────────────────────────────────
enum class ShiftType {
    AM_SHIFT, PM_SHIFT, OFF;

    val displayName: String get() = when (this) {
        AM_SHIFT -> "AM Shift"
        PM_SHIFT -> "PM Shift"
        OFF -> "Day Off"
    }

    val emoji: String get() = when (this) {
        AM_SHIFT -> "🌅"
        PM_SHIFT -> "🌙"
        OFF -> "☀️"
    }
}

// ─── Schedule Block ────────────────────────────────────────────────────────────
@Serializable
data class ScheduleBlock(
    val startHour: Int,
    val startMin: Int,
    val endHour: Int,
    val endMin: Int,
    val category: ScheduleCategory,
    val label: String,
    val waterNote: String = "",
    val suppNote: String = "",
    val isFlex: Boolean = false
) {
    val startTimeStr: String get() = "%02d:%02d".format(startHour, startMin)
    val endTimeStr: String get() = "%02d:%02d".format(endHour, endMin)
    val timeRangeStr: String get() = "$startTimeStr - $endTimeStr"

    /** Returns true if the given hour:minute falls within this block.
     * Handles overnight blocks (e.g. 23:00 to 06:00). */
    fun isActiveAt(hour: Int, minute: Int): Boolean {
        val nowMins = hour * 60 + minute
        val startMins = startHour * 60 + startMin
        val endMins = endHour * 60 + endMin
        return if (startMins <= endMins) {
            nowMins in startMins until endMins
        } else {
            // Overnight block
            nowMins >= startMins || nowMins < endMins
        }
    }
}

// ─── User Profile ──────────────────────────────────────────────────────────────
@Serializable
data class UserProfile(
    val name: String = "Soul",
    val age: Int = 23,
    val heightCm: Float = 172.7f,  // 5'8"
    val weightKg: Float = 96f,
    val targetWeightKg: Float = 75f,
    val geminiApiKey: String = "",
    val eggsPerDay: Int = 8
) {
    val weightLossRemaining: Float get() = weightKg - targetWeightKg
    val bmi: Float get() = weightKg / ((heightCm / 100) * (heightCm / 100))
}

// ─── Macro Targets ─────────────────────────────────────────────────────────────
@Serializable
data class MacroTarget(
    val waterLiters: Float = 3.2f,
    val proteinGrams: Float = 140f,
    val carbGrams: Float = 180f,
    val calorieTarget: Int = 1850,
    val calculatedBy: String = "Static",
    val reasoning: String = ""
)

// ─── Daily Log ────────────────────────────────────────────────────────────────
@Serializable
data class DailyLog(
    val date: String = "",           // "YYYY-MM-DD"
    val waterMl: Int = 0,
    val proteinGrams: Float = 0f,
    val carbGrams: Float = 0f,
    val caloriesLogged: Int = 0
) {
    val waterLiters: Float get() = waterMl / 1000f
}

// ─── Alarm Item ───────────────────────────────────────────────────────────────
@Serializable
data class AlarmItem(
    val id: Int,
    val label: String,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val isLoud: Boolean = false,
    val shiftTypes: List<ShiftType> = ShiftType.entries.toList(),
    val isCustom: Boolean = false
) {
    val timeStr: String get() = "%02d:%02d".format(hour, minute)
    val periodStr: String get() = if (hour < 12) "AM" else "PM"
    val hour12: Int get() = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
}
