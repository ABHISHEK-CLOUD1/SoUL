package com.soul.app.ai

import com.soul.app.data.model.AiChatMessage
import com.soul.app.data.model.MacroTarget
import com.soul.app.data.model.ShiftType
import com.soul.app.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Gemini-powered macro calculation service.
 * Falls back to static calculation when no API key is set.
 */
class GeminiService {

    companion object {
        private const val GEMINI_API_BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models"

        private val GEMINI_MODEL_CANDIDATES = listOf(
            "gemini-2.5-flash",
            "gemini-2.0-flash"
        )

        private val SYSTEM_PROMPT_TEMPLATE = """
You are a precision nutrition assistant for a fitness-focused individual.
Given the user's biometric data and daily schedule, calculate optimal macro targets.
Return ONLY a JSON object with exactly these fields:
{
  "waterLiters": <float>,
  "proteinGrams": <float>,
  "carbGrams": <float>,
  "calorieTarget": <int>,
  "breakfastPlan": <string>,
  "lunchPlan": <string>,
  "dinnerPlan": <string>
}

Guidelines:
- Weight loss goal: 1800–1900 kcal/day (vegetarian + eggs diet)
- Protein: 130–140g/day (8–9 boiled eggs, whey protein, mess food)
- Water: base 0.033 * bodyweight, +500ml on gym days, +250ml on long shift days
- Carbs: adjust for activity level
- AM Shift + Gym = highest water and protein needs
- OFF day = moderate activity, slightly lower targets
""".trimIndent()
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Calculates macro targets. Uses Gemini API if key is set, else static calculation.
     */
    suspend fun calculateMacros(profile: UserProfile, shiftType: ShiftType): MacroTarget =
        withContext(Dispatchers.IO) {
            if (profile.geminiApiKey.isBlank()) {
                staticCalculation(profile, shiftType)
            } else {
                try {
                    geminiCalculation(profile, shiftType, profile.geminiApiKey)
                } catch (e: Exception) {
                    // Graceful fallback on API failure
                    staticCalculation(profile, shiftType)
                }
            }
        }

    // ─── Static Calculation ───────────────────────────────────────────────────

    private fun staticCalculation(profile: UserProfile, shiftType: ShiftType): MacroTarget {
        val baseWater = (profile.weightKg * 0.033f).coerceAtLeast(3.0f)
        val gymBonus  = if (shiftType != ShiftType.OFF) 0.5f else 0f
        val shiftBonus = when (shiftType) {
            ShiftType.AM_SHIFT -> 0.25f
            ShiftType.PM_SHIFT -> 0.5f   // Long night shift
            ShiftType.OFF      -> 0f
        }
        val water = (baseWater + gymBonus + shiftBonus).coerceAtMost(5.0f)

        val activityBonus = when (profile.activityLevel.name) {
            "SEDENTARY" -> -10f
            "LIGHT" -> 0f
            "MODERATE" -> 8f
            else -> 14f
        }
        val dietAdjustment = if (profile.dietType.name == "VEGETARIAN") -5f else 0f

        val protein = (profile.weightKg * 1.45f + activityBonus + dietAdjustment)
            .coerceIn(95f, 170f)

        val carbs = when (shiftType) {
            ShiftType.AM_SHIFT -> 190f
            ShiftType.PM_SHIFT -> 180f
            ShiftType.OFF      -> 160f
        }

        return MacroTarget(
            waterLiters    = water,
            proteinGrams   = protein,
            carbGrams      = carbs,
            calorieTarget  = 1850,
            breakfastPlan  = breakfastFor(profile),
            lunchPlan      = lunchFor(profile),
            dinnerPlan     = dinnerFor(profile)
        )
    }

    // ─── Gemini API Calculation ───────────────────────────────────────────────

    private fun geminiCalculation(
        profile: UserProfile,
        shiftType: ShiftType,
        apiKey: String
    ): MacroTarget {
        val userPrompt = """
Calculate daily macro targets for:
- Age: ${profile.age} years
- Height: ${profile.heightCm} cm
- Current weight: ${profile.weightKg} kg
- Target weight: ${profile.targetWeightKg} kg
- BMI: ${"%.1f".format(profile.bmi())} (${profile.bmiLabel()})
- Work: ${profile.workStart} to ${profile.workEnd}
- Sleep: ${profile.sleepStart} to ${profile.sleepEnd}
- Activity: ${profile.activityLevel.label}
- Diet: ${profile.dietType.label}
- Meals/day: ${profile.mealsPerDay}
- Smoking: ${profile.smokingFrequency}
- Alcohol: ${profile.alcoholFrequency}
- Today's shift: ${shiftType.displayName()}
- Gym: ${if (shiftType != ShiftType.OFF) "Yes" else "Maybe (FLEX)"}
- Caloric goal: 1800-1900 kcal for weight loss

Return ONLY the JSON object, no other text.
""".trimIndent()

        val parts = JSONArray().apply {
            put(JSONObject().apply {
                put("text", "$SYSTEM_PROMPT_TEMPLATE\n\n$userPrompt")
            })
        }
        val contents = JSONArray().apply {
            put(JSONObject().apply {
                put("parts", parts)
            })
        }
        val body = JSONObject().apply {
            put("contents", contents)
        }.toString()

        val responseBody = executeGeminiRequest(apiKey, body)
        return parseGeminiResponse(responseBody)
    }

    suspend fun answerSoulQuestion(
        profile: UserProfile,
        target: MacroTarget,
        history: List<AiChatMessage>,
        query: String
    ): String = withContext(Dispatchers.IO) {
        if (profile.geminiApiKey.isBlank()) {
            staticSoulAnswer(profile, target, history, query)
        } else {
            try {
                geminiSoulAnswer(profile, target, history, query, profile.geminiApiKey)
            } catch (e: Exception) {
                staticSoulAnswer(profile, target, history, query)
            }
        }
    }

    suspend fun validateApiKey(apiKey: String): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext Result.failure(Exception("Paste a Gemini API key first."))
        try {
            val body = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", "Reply with exactly: SOUL_OK") })
                        })
                    })
                })
            }.toString()

            val responseBody = executeGeminiRequest(apiKey, body)

            val text = JSONObject(responseBody)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()

            if (text.contains("SOUL_OK", ignoreCase = true)) {
                Result.success("Gemini connected successfully.")
            } else {
                Result.success("Gemini responded successfully.")
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Could not validate Gemini key."))
        }
    }

    private fun geminiSoulAnswer(
        profile: UserProfile,
        target: MacroTarget,
        history: List<AiChatMessage>,
        query: String,
        apiKey: String
    ): String {
        val historyText = history.takeLast(12).joinToString("\n") { "${it.role}: ${it.content}" }
        val prompt = """
You are S.O.U.L. (Systematized Optimization of User Lifestyle), a concise lifestyle AI.
Use the user's profile, macro targets, meal plan, and chat history. Give practical answers.
Do not provide medical diagnosis. If smoking/alcohol is relevant, gently suggest reduction and hydration/recovery.

Profile:
- Username: ${profile.name}
- Age/Height/Weight/BMI: ${profile.age}, ${profile.heightCm} cm, ${profile.weightKg} kg, ${"%.1f".format(profile.bmi())} ${profile.bmiLabel()}
- Routine: work ${profile.workStart}-${profile.workEnd}, sleep ${profile.sleepStart}-${profile.sleepEnd}
- Activity: ${profile.activityLevel.label}
- Diet: ${profile.dietType.label}, ${profile.mealsPerDay} meals/day
- Smoking: ${profile.smokingFrequency}; Alcohol: ${profile.alcoholFrequency}
- Targets: protein ${target.proteinGrams.toInt()}g, carbs ${target.carbGrams.toInt()}g, water ${"%.1f".format(target.waterLiters)}L, calories ${target.calorieTarget}
- Meal plan: breakfast ${target.breakfastPlan}; lunch ${target.lunchPlan}; dinner ${target.dinnerPlan}

Recent memory:
$historyText

Current user question:
$query
""".trimIndent()

        val body = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                    })
                })
            })
        }.toString()

        val responseBody = executeGeminiRequest(apiKey, body)

        return JSONObject(responseBody)
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
            .trim()
    }

    private fun executeGeminiRequest(apiKey: String, body: String): String {
        var lastError = "Gemini request failed."

        GEMINI_MODEL_CANDIDATES.forEach { model ->
            val request = Request.Builder()
                .url("$GEMINI_API_BASE_URL/$model:generateContent?key=$apiKey")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (response.isSuccessful && responseBody.isNotBlank()) {
                    return responseBody
                }

                val apiMessage = runCatching {
                    JSONObject(responseBody)
                        .getJSONObject("error")
                        .optString("message")
                }.getOrNull()

                lastError = when {
                    !apiMessage.isNullOrBlank() -> "Gemini rejected $model (${response.code}): $apiMessage"
                    response.code == 404 -> "Gemini model $model was not found for this API version."
                    response.code == 400 -> "Gemini rejected the request. Check that the API key is from Google AI Studio."
                    response.code == 403 -> "Gemini key is invalid, restricted, or not allowed for this API."
                    else -> "Gemini request failed on $model (${response.code})."
                }
            }
        }

        throw Exception(lastError)
    }

    private fun parseGeminiResponse(responseBody: String): MacroTarget {
        val root = JSONObject(responseBody)
        val candidates = root.getJSONArray("candidates")
        val content = candidates.getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")

        // Extract JSON from the text (may be wrapped in markdown code blocks)
        val jsonStr = content
            .replace("```json", "")
            .replace("```", "")
            .trim()

        val json = JSONObject(jsonStr)
        return MacroTarget(
            waterLiters   = json.getDouble("waterLiters").toFloat(),
            proteinGrams  = json.getDouble("proteinGrams").toFloat(),
            carbGrams     = json.getDouble("carbGrams").toFloat(),
            calorieTarget = json.getInt("calorieTarget"),
            breakfastPlan = json.optString("breakfastPlan", MacroTarget().breakfastPlan),
            lunchPlan     = json.optString("lunchPlan", MacroTarget().lunchPlan),
            dinnerPlan    = json.optString("dinnerPlan", MacroTarget().dinnerPlan)
        )
    }

    private fun breakfastFor(profile: UserProfile): String = when (profile.dietType.name) {
        "NON_VEG" -> "Eggs or chicken sandwich with oats/poha and fruit."
        "VEGETARIAN" -> "Paneer/tofu bhurji with poha/upma and curd."
        else -> "3-4 boiled eggs with poha/upma, fruit, and curd."
    }

    private fun lunchFor(profile: UserProfile): String = when (profile.dietType.name) {
        "NON_VEG" -> "Chicken/fish, rice or roti, dal, salad, and curd."
        "VEGETARIAN" -> "Dal/rajma/chole, paneer/tofu, rice or roti, salad."
        else -> "Dal/rajma/chole, 2-3 eggs or paneer, rice or roti, salad."
    }

    private fun dinnerFor(profile: UserProfile): String = when (profile.dietType.name) {
        "NON_VEG" -> "Lean chicken/fish with vegetables and controlled rice/roti."
        "VEGETARIAN" -> "Paneer/tofu plus dal, vegetables, and controlled carbs."
        else -> "Eggs or paneer with mess dinner, vegetables, and controlled carbs."
    }

    private fun staticSoulAnswer(
        profile: UserProfile,
        target: MacroTarget,
        history: List<AiChatMessage>,
        query: String
    ): String {
        val lower = query.lowercase()
        val memoryHint = history.lastOrNull { it.role == "user" }?.content?.take(80)
        return when {
            "pizza" in lower || "paneer" in lower -> {
                "Yes, you can fit it in if you keep the portion controlled. For your ${target.proteinGrams.toInt()}g protein and ${target.carbGrams.toInt()}g carb target, keep pizza to 2 slices, add curd/eggs/paneer for protein, and keep dinner carbs lighter. ${memoryHint?.let { "I also remember: \"$it\"." } ?: ""}"
            }
            "protein" in lower -> {
                "Your current protein target is about ${target.proteinGrams.toInt()}g/day. Split it across ${profile.mealsPerDay} meals: roughly ${(target.proteinGrams / profile.mealsPerDay).toInt()}g per meal, with whey or eggs/paneer filling any gap."
            }
            "water" in lower || "hydration" in lower -> {
                "Aim for ${"%.1f".format(target.waterLiters)}L water today. Since smoking/alcohol frequency is ${profile.smokingFrequency}/${profile.alcoholFrequency}, add an extra 300-500ml on those days and avoid heavy water intake 30 min before or 45 min after meals."
            }
            "bmi" in lower || "weight" in lower -> {
                "Your BMI is ${"%.1f".format(profile.bmi())}, which is in the ${profile.bmiLabel()} range. The practical target is steady fat loss: high protein, controlled carbs, consistent sleep, and 3-5 training days if recovery allows."
            }
            else -> {
                "Based on your profile (${profile.dietType.label}, work ${profile.workStart}-${profile.workEnd}, BMI ${"%.1f".format(profile.bmi())}), keep today simple: protein ${target.proteinGrams.toInt()}g, carbs ${target.carbGrams.toInt()}g, water ${"%.1f".format(target.waterLiters)}L. Ask me about a specific food, workout, sleep, or shift-day adjustment and I will tailor it."
            }
        }
    }
}
