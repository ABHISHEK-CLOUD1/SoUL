package com.soul.app.data.model

// ─── Enumerations ─────────────────────────────────────────────────────────────

enum class ScheduleCategory {
    SLEEP, WORK, MEAL, GYM, FREE, PREP, COMMUTE, FLEX
}

enum class ShiftType {
    AM_SHIFT, PM_SHIFT, OFF;

    fun displayName(): String = when (this) {
        AM_SHIFT -> "AM Shift"
        PM_SHIFT -> "PM Shift"
        OFF      -> "Day Off"
    }
}

enum class ActivityLevel(val label: String) {
    SEDENTARY("Sedentary"),
    LIGHT("1-3 days/week"),
    MODERATE("4-5 days/week"),
    ACTIVE("6+ days/week")
}

enum class DietType(val label: String) {
    VEGETARIAN("Vegetarian"),
    EGGITARIAN("Eggitarian"),
    NON_VEG("Non-veg")
}

// ─── Schedule ─────────────────────────────────────────────────────────────────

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
    val startTotalMin: Int get() = startHour * 60 + startMin
    val endTotalMin: Int   get() = endHour * 60 + endMin

    fun startTimeLabel(): String =
        "%02d:%02d".format(startHour, startMin)

    fun endTimeLabel(): String =
        "%02d:%02d".format(endHour, endMin)

    fun durationMinutes(): Int {
        val end = if (endTotalMin < startTotalMin) endTotalMin + 24 * 60 else endTotalMin
        return end - startTotalMin
    }
}

// ─── User Profile ─────────────────────────────────────────────────────────────

data class UserProfile(
    val name: String = "Abhishek",
    val age: Int = 23,
    val heightCm: Float = 172f,          // 5'8" ≈ 172 cm
    val weightKg: Float = 96f,
    val targetWeightKg: Float = 75f,
    val workStart: String = "17:30",
    val workEnd: String = "03:00",
    val sleepStart: String = "05:00",
    val sleepEnd: String = "13:00",
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val mealsPerDay: Int = 3,
    val dietType: DietType = DietType.EGGITARIAN,
    val smokingFrequency: String = "None",
    val alcoholFrequency: String = "None",
    val onboardingComplete: Boolean = false,
    val geminiApiKey: String = ""
) {
    fun heightFeetInches(): String {
        val totalInches = (heightCm / 2.54).toInt()
        val feet   = totalInches / 12
        val inches = totalInches % 12
        return "$feet'$inches\""
    }

    fun weightToLose(): Float = (weightKg - targetWeightKg).coerceAtLeast(0f)

    fun bmi(): Float {
        val heightM = heightCm / 100f
        return if (heightM > 0f) weightKg / (heightM * heightM) else 0f
    }

    fun bmiLabel(): String = when {
        bmi() < 18.5f -> "Underweight"
        bmi() < 25f -> "Normal"
        bmi() < 30f -> "Overweight"
        else -> "Obese"
    }
}

// ─── Macro Targets ────────────────────────────────────────────────────────────

data class MacroTarget(
    val waterLiters: Float = 3.2f,
    val proteinGrams: Float = 140f,
    val carbGrams: Float = 180f,
    val calorieTarget: Int = 1850,
    val breakfastPlan: String = "Eggs or paneer with poha/upma and fruit.",
    val lunchPlan: String = "Dal/rajma/chole, rice or roti, curd, and salad.",
    val dinnerPlan: String = "High-protein mess meal with eggs/paneer and controlled carbs."
)

data class AiChatMessage(
    val role: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Daily Log ────────────────────────────────────────────────────────────────

data class DailyLog(
    val date: String,                     // ISO date string yyyy-MM-dd
    val waterMl: Int = 0,
    val proteinGrams: Float = 0f,
    val carbGrams: Float = 0f,
    val caloriesConsumed: Int = 0
)

// ─── Alarm Item ───────────────────────────────────────────────────────────────

data class AlarmItem(
    val id: Int,
    val label: String,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val isLoud: Boolean = false,
    val shiftTypes: List<ShiftType> = ShiftType.entries.toList()
) {
    fun timeLabel(): String = "%02d:%02d".format(hour, minute)
}
