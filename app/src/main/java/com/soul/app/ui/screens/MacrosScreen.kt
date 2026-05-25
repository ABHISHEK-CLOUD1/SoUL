package com.soul.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soul.app.data.model.MacroTarget
import com.soul.app.data.model.ShiftType
import com.soul.app.data.schedule.ShiftUtils
import com.soul.app.ui.components.*
import com.soul.app.ui.theme.*
import com.soul.app.viewmodel.MacroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MacrosScreen(vm: MacroViewModel = viewModel()) {
    val macroTarget by vm.macroTarget.collectAsState()
    val isLoading   by vm.isLoading.collectAsState()
    val error       by vm.error.collectAsState()
    val dailyLog    by vm.dailyLog.collectAsState()
    val userProfile by vm.userProfile.collectAsState()
    val shiftType   = vm.shiftType

    var showLogDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier            = Modifier
            .fillMaxSize()
            .background(BackgroundNavy)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding      = PaddingValues(vertical = 20.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        item {
            Column {
                Text(
                    text  = "🥗 Today's Nutrition",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground
                )
                Text(
                    text  = "Context: ${shiftType.displayName()}${if (shiftType != ShiftType.OFF) " · Gym day" else " · Rest day"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentGreen
                )
            }
        }

        // ── Macro Rings ───────────────────────────────────────────────────────
        item {
            SoulCard {
                Text(
                    text  = "Macro Progress",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CircularMacroRing(
                        label   = "Water",
                        current = dailyLog.waterMl / 1000f,
                        target  = macroTarget.waterLiters,
                        color   = WaterBlue,
                        unit    = "L"
                    )
                    CircularMacroRing(
                        label   = "Protein",
                        current = dailyLog.proteinGrams,
                        target  = macroTarget.proteinGrams,
                        color   = ProteinOrange,
                        unit    = "g"
                    )
                    CircularMacroRing(
                        label   = "Carbs",
                        current = dailyLog.carbGrams,
                        target  = macroTarget.carbGrams,
                        color   = CarbsGreen,
                        unit    = "g"
                    )
                }
                Spacer(Modifier.height(12.dp))
                // Calorie summary
                HorizontalDivider(color = OutlineColor)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("🔥 Calories", style = MaterialTheme.typography.bodySmall, color = SubtleGray)
                    Text(
                        text  = "${dailyLog.caloriesConsumed} / ${macroTarget.calorieTarget} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnBackground,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            SoulCard {
                Text(
                    text = "AI Meal Plan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground
                )
                Spacer(Modifier.height(12.dp))
                MealPlanRow("Breakfast", macroTarget.breakfastPlan, MealBg)
                Spacer(Modifier.height(8.dp))
                MealPlanRow("Lunch", macroTarget.lunchPlan, FreeBg)
                Spacer(Modifier.height(8.dp))
                MealPlanRow("Dinner", macroTarget.dinnerPlan, PrepBg)
            }
        }

        // ── AI Recalculate Button ─────────────────────────────────────────────
        item {
            Button(
                onClick  = { vm.recalculateMacros() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape   = RoundedCornerShape(14.dp),
                colors  = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen,
                    contentColor   = White
                ),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color  = White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Calculating…", fontWeight = FontWeight.SemiBold)
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = "Recalculate", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("✨ AI Recalculate Macros", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ── Error ─────────────────────────────────────────────────────────────
        error?.let { err ->
            item {
                Surface(
                    color  = ErrorRed.copy(alpha = 0.1f),
                    shape  = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, ErrorRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚠️ $err", style = MaterialTheme.typography.bodySmall, color = ErrorRed, modifier = Modifier.weight(1f))
                        TextButton(onClick = { vm.clearError() }) {
                            Text("Dismiss", color = ErrorRed, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // ── Quick Log Meal ────────────────────────────────────────────────────
        item {
            SoulCard {
                Text(
                    text  = "🍽️ Log a Meal",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick  = { showLogDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = ProteinOrange.copy(alpha = 0.2f),
                        contentColor   = ProteinOrange
                    )
                ) {
                    Text("+ Log Protein & Carbs", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ── Context Info Card ─────────────────────────────────────────────────
        item {
            SoulCard {
                Text(
                    text  = "ℹ️ Calculation Basis",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground
                )
                Spacer(Modifier.height(12.dp))
                listOf(
                    "⚖️ ${userProfile.weightKg.toInt()} kg bodyweight → ${userProfile.targetWeightKg.toInt()} kg goal",
                    "🏋️ Shift: ${shiftType.displayName()}",
                    "🥚 Diet: Vegetarian + 8–9 boiled eggs/day",
                    "🥤 Whey protein post-gym",
                    "🔥 Caloric target: 1800–1900 kcal"
                ).forEach { line ->
                    Text(
                        text  = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
        }

        // ── Supplement Reminders ──────────────────────────────────────────────
        item {
            SoulCard {
                Text(
                    text  = "💊 Supplement Reminders",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground
                )
                Spacer(Modifier.height(12.dp))
                SupplementRow("💊 MULTIVITAMIN", "At breakfast (first meal)")
                Spacer(Modifier.height(8.dp))
                SupplementRow("🥤 WHEY PROTEIN",  "Within 30 min after gym")
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = OutlineColor)
                Spacer(Modifier.height(8.dp))
                Text(
                    text  = "💧 No water 30 min before or 45 min after heavy meals",
                    style = MaterialTheme.typography.bodySmall,
                    color = WaterBlue.copy(alpha = 0.8f)
                )
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    // ── Log Meal Dialog ───────────────────────────────────────────────────────
    if (showLogDialog) {
        LogMealDialog(
            onDismiss = { showLogDialog = false },
            onLog     = { p, c -> vm.logMeal(p, c); showLogDialog = false }
        )
    }
}

@Composable
private fun SupplementRow(name: String, timing: String) {
    Row(
        modifier          = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name,   style = MaterialTheme.typography.bodySmall, color = OnBackground, fontWeight = FontWeight.Medium)
        Text(timing, style = MaterialTheme.typography.labelSmall, color = SubtleGray)
    }
}

@Composable
private fun MealPlanRow(label: String, plan: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
            Text(plan, style = MaterialTheme.typography.bodySmall, color = OnSurface)
        }
    }
}

@Composable
private fun LogMealDialog(onDismiss: () -> Unit, onLog: (Float, Float) -> Unit) {
    var proteinStr by remember { mutableStateOf("") }
    var carbsStr   by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest  = onDismiss,
        containerColor    = SurfaceVariant,
        titleContentColor = OnBackground,
        textContentColor  = OnSurface,
        title = { Text("Log Meal", fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value         = proteinStr,
                    onValueChange = { proteinStr = it },
                    label         = { Text("Protein (g)") },
                    singleLine    = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = ProteinOrange,
                        focusedLabelColor    = ProteinOrange,
                        cursorColor          = ProteinOrange,
                        unfocusedBorderColor = OutlineColor,
                        unfocusedLabelColor  = SubtleGray,
                        focusedTextColor     = OnBackground,
                        unfocusedTextColor   = OnBackground
                    )
                )
                OutlinedTextField(
                    value         = carbsStr,
                    onValueChange = { carbsStr = it },
                    label         = { Text("Carbs (g)") },
                    singleLine    = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = CarbsGreen,
                        focusedLabelColor    = CarbsGreen,
                        cursorColor          = CarbsGreen,
                        unfocusedBorderColor = OutlineColor,
                        unfocusedLabelColor  = SubtleGray,
                        focusedTextColor     = OnBackground,
                        unfocusedTextColor   = OnBackground
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = proteinStr.toFloatOrNull() ?: 0f
                    val c = carbsStr.toFloatOrNull()   ?: 0f
                    onLog(p, c)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
            ) { Text("Log Meal") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SubtleGray) }
        }
    )
}
