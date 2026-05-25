package com.example.soul.ai

import com.example.soul.data.model.MacroTarget
import com.example.soul.data.model.ShiftType
import com.example.soul.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private const val GEMINI_BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent"

        private const val SYSTEM_PROMPT_TEMPLATE = """
You are a sports nutrition and hydration expert AI for a fitness-focused shift worker.

User Profile:
- Age: %d years old
- Weight: %.1f kg | Target: %.1f kg (Goal: lose %.1f kg)
- Height: %.0f cm
- Diet: Vegetarian + %d boiled eggs per day (whey protein supplement post-gym)
- Caloric target: 1800–1900 kcal/day (deficit for fat loss)
- Protein target: 130–140g/day (high protein to preserve muscle)
- Key rule: No large water intake 30 minutes before or 45 minutes after heavy meals

Today's shift: %s

Based on the above profile and today's shift type, calculate:
1. Daily water intake in liters (accounting for shift activity, gym session)
2. Protein target in grams
3. Net carbohydrate target in grams
4. Total calorie target

IMPORTANT: Return ONLY a valid JSON object with exactly these fields:
{
  "water_liters": <float>,
  "protein_grams": <float>,
  "carb_grams": <float>,
  "calorie_target": <int>,
  "reasoning": "<one sentence explanation>"
}
No markdown, no extra text. Only the JSON object.
"""
    }

    suspend fun calculateMacros(profile: UserProfile, shiftType: ShiftType): MacroTarget {
        // If no API key, use static calculation
        if (profile.geminiApiKey.isBlank()) {
            return calculateStaticMacros(profile, shiftType)
        }

        return try {
            calculateWithGemini(profile, shiftType)
        } catch (e: Exception) {
            calculateStaticMacros(profile, shiftType)
        }
    }

    private suspend fun calculateWithGemini(
        profile: UserProfile,
        shiftType: ShiftType
    ): MacroTarget = withContext(Dispatchers.IO) {
        val systemPrompt = SYSTEM_PROMPT_TEMPLATE.format(
            profile.age,
            profile.weightKg,
            profile.targetWeightKg,
            profile.weightLossRemaining,
            profile.heightCm,
            profile.eggsPerDay,
            shiftType.displayName
        )

        val requestBody = """
{
  "contents": [
    {
      "parts": [
        {"text": "$systemPrompt"}
      ]
    }
  ],
  "generationConfig": {
    "temperature": 0.2,
    "maxOutputTokens": 256
  }
}
""".trimIndent()

        val request = Request.Builder()
            .url("$GEMINI_BASE_URL?key=${profile.geminiApiKey}")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Empty response")

        // Parse the Gemini response
        val responseJson = json.parseToJsonElement(responseBody).jsonObject
        val candidates = responseJson["candidates"]?.let {
            it.jsonObject["content"]?.jsonObject?.get("parts")
        }

        val textContent = candidates?.let {
            it.jsonObject["text"]?.jsonPrimitive?.content
        } ?: throw Exception("Could not extract text")

        // Parse the inner JSON
        val macroJson = json.parseToJsonElement(textContent.trim()).jsonObject
        MacroTarget(
            waterLiters = macroJson["water_liters"]?.jsonPrimitive?.float ?: 3.2f,
            proteinGrams = macroJson["protein_grams"]?.jsonPrimitive?.float ?: 140f,
            carbGrams = macroJson["carb_grams"]?.jsonPrimitive?.float ?: 180f,
            calorieTarget = macroJson["calorie_target"]?.jsonPrimitive?.int ?: 1850,
            calculatedBy = "Gemini AI",
            reasoning = macroJson["reasoning"]?.jsonPrimitive?.content ?: ""
        )
    }

    /** Static macro calculation when no API key is available */
    fun calculateStaticMacros(profile: UserProfile, shiftType: ShiftType): MacroTarget {
        // Base water: 33ml per kg bodyweight
        val baseWater = profile.weightKg * 0.033f

        // Adjust for shift activity
        val waterAdjust = when (shiftType) {
            ShiftType.AM_SHIFT -> 0.5f   // Gym session + commute
            ShiftType.PM_SHIFT -> 0.3f   // Gym possible + late shift
            ShiftType.OFF -> 0.4f        // Weekend gym
        }
        val totalWater = (baseWater + waterAdjust).coerceIn(3.0f, 4.5f)

        // Protein: ~1.5g/kg for weight loss + muscle retention
        val protein = (profile.weightKg * 1.5f).coerceIn(130f, 150f)

        // Carbs and calories based on shift
        val calories = when (shiftType) {
            ShiftType.AM_SHIFT -> 1900   // More active
            ShiftType.PM_SHIFT -> 1850   // Moderate
            ShiftType.OFF -> 1800        // Less structured
        }

        val carbs = ((calories - protein * 4) * 0.45f / 4f).coerceIn(150f, 220f)

        val reasoning = "Based on ${profile.weightKg}kg bodyweight, ${shiftType.displayName} pattern, " +
                "and ${profile.eggsPerDay} eggs/day diet. No AI key configured."

        return MacroTarget(
            waterLiters = totalWater,
            proteinGrams = protein,
            carbGrams = carbs,
            calorieTarget = calories,
            calculatedBy = "Static Formula",
            reasoning = reasoning
        )
    }
}
