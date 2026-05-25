package com.example.soul.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soul.data.model.MacroTarget
import com.example.soul.data.schedule.ShiftUtils
import com.example.soul.theme.*
import com.example.soul.ui.components.*
import com.example.soul.viewmodel.MacroViewModel

@Composable
fun MacrosScreen(viewModel: MacroViewModel = viewModel()) {
    val macroTarget by viewModel.macroTarget.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val dailyLog by viewModel.dailyLog.collectAsStateWithLifecycle(
        initialValue = com.example.soul.data.model.DailyLog()
    )
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle(
        initialValue = com.example.soul.data.model.UserProfile()
    )

    var showLogMealDialog by remember { mutableStateOf(false) }
    val shiftType = ShiftUtils.getTodayShiftType()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoulNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ─── Header ──────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🥗 Nutrition",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoulTextPrimary
                    )
                    Text(
                        text = "${shiftType.emoji} ${shiftType.displayName} targets",
                        fontSize = 13.sp,
                        color = SoulTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (macroTarget.calculatedBy == "Gemini AI") SoulAccentGreen.copy(0.15f) else SoulCardSurface)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (macroTarget.calculatedBy == "Gemini AI") "✨ AI" else "📊 Static",
                        fontSize = 11.sp,
                        color = if (macroTarget.calculatedBy == "Gemini AI") SoulAccentGreen else SoulTextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ─── Macro Rings ──────────────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Today's Targets",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoulTextPrimary
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CircularMacroRing(
                        label = "Water",
                        current = dailyLog.waterLiters,
                        target = macroTarget.waterLiters,
                        color = WaterColor,
                        unit = "L",
                        size = 90.dp
                    )
                    CircularMacroRing(
                        label = "Protein",
                        current = dailyLog.proteinGrams,
                        target = macroTarget.proteinGrams,
                        color = ProteinColor,
                        unit = "g",
                        size = 90.dp
                    )
                    CircularMacroRing(
                        label = "Carbs",
                        current = dailyLog.carbGrams,
                        target = macroTarget.carbGrams,
                        color = CarbColor,
                        unit = "g",
                        size = 90.dp
                    )
                }
            }

            // ─── Calorie Target ───────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CalorieColor.copy(0.2f), SoulCardSurface)
                        )
                    )
                    .border(1.dp, CalorieColor.copy(0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("🔥 Daily Calorie Target", fontSize = 14.sp, color = SoulTextSecondary)
                        Text(
                            "${macroTarget.calorieTarget} kcal",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = CalorieColor
                        )
                        Text(
                            "Deficit for fat loss",
                            fontSize = 11.sp,
                            color = SoulTextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Logged", fontSize = 11.sp, color = SoulTextSecondary)
                        Text(
                            "${dailyLog.caloriesLogged} kcal",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SoulTextPrimary
                        )
                        Text(
                            "${macroTarget.calorieTarget - dailyLog.caloriesLogged} left",
                            fontSize = 12.sp,
                            color = SoulAccentGreen
                        )
                    }
                }
            }

            // ─── AI Context Info ─────────────────────────────────────────────
            if (macroTarget.reasoning.isNotEmpty()) {
                SoulCard(modifier = Modifier.fillMaxWidth()) {
                    Text("ℹ️ Calculation Basis", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SoulTextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(macroTarget.reasoning, fontSize = 12.sp, color = SoulTextSecondary, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Calculated by: ${macroTarget.calculatedBy}", fontSize = 11.sp, color = SoulAccentGreen)
                }
            }

            // ─── Supplement Reminders ────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                Text("💊 Supplement Schedule", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SoulTextPrimary)
                Spacer(Modifier.height(8.dp))
                SupplementRow(emoji = "💊", label = "Multivitamin", timing = "With breakfast")
                Spacer(Modifier.height(6.dp))
                SupplementRow(emoji = "🥤", label = "Whey Protein", timing = "Immediately after gym")
                Spacer(Modifier.height(6.dp))
                SupplementRow(emoji = "🥚", label = "Boiled Eggs (${userProfile.eggsPerDay})", timing = "With breakfast / dinner")
            }

            // ─── Action Buttons ───────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Log Meal button
                Button(
                    onClick = { showLogMealDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProteinColor.copy(alpha = 0.15f),
                        contentColor = ProteinColor
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🍽️ Log Meal", fontWeight = FontWeight.SemiBold)
                }

                // AI Recalculate button
                Button(
                    onClick = { viewModel.recalculateMacros() },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoulAccentGreen.copy(alpha = 0.2f),
                        contentColor = SoulAccentGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = SoulAccentGreen,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        if (isLoading) "Calculating..." else "✨ Recalculate",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ─── Water Rule Reminder ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WaterBlue.copy(0.07f))
                    .border(1.dp, WaterBlue.copy(0.2f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "💧 Water Rule: Avoid large intake 30 min before or 45 min after heavy meals to aid digestion.",
                    fontSize = 12.sp,
                    color = WaterBlue.copy(0.9f),
                    lineHeight = 18.sp
                )
            }

            // Error state
            error?.let {
                Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("Dismiss")
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }

    // ─── Log Meal Dialog ──────────────────────────────────────────────────────
    if (showLogMealDialog) {
        LogMealDialog(
            onDismiss = { showLogMealDialog = false },
            onLog = { protein, carbs ->
                viewModel.logMeal(protein, carbs)
                showLogMealDialog = false
            }
        )
    }
}

@Composable
private fun SupplementRow(emoji: String, label: String, timing: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SoulNavy)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(emoji, fontSize = 20.sp)
        Column {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SoulTextPrimary)
            Text(timing, fontSize = 11.sp, color = SoulTextSecondary)
        }
    }
}

@Composable
private fun LogMealDialog(onDismiss: () -> Unit, onLog: (Float, Float) -> Unit) {
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SoulDarkSurface,
        title = {
            Text("🍽️ Log Meal", color = SoulTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = proteinText,
                    onValueChange = { proteinText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Protein (g)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ProteinColor,
                        focusedLabelColor = ProteinColor,
                        unfocusedBorderColor = SoulDivider,
                        cursorColor = ProteinColor,
                        focusedTextColor = SoulTextPrimary,
                        unfocusedTextColor = SoulTextPrimary
                    )
                )
                OutlinedTextField(
                    value = carbsText,
                    onValueChange = { carbsText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Carbs (g)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CarbColor,
                        focusedLabelColor = CarbColor,
                        unfocusedBorderColor = SoulDivider,
                        cursorColor = CarbColor,
                        focusedTextColor = SoulTextPrimary,
                        unfocusedTextColor = SoulTextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val protein = proteinText.toFloatOrNull() ?: 0f
                    val carbs = carbsText.toFloatOrNull() ?: 0f
                    onLog(protein, carbs)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SoulAccentGreen)
            ) {
                Text("Log", color = SoulNavy, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoulTextSecondary)
            }
        }
    )
}
