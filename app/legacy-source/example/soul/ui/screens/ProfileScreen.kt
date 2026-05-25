package com.example.soul.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soul.data.model.UserProfile
import com.example.soul.data.model.ShiftType
import com.example.soul.theme.*
import com.example.soul.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel()) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle(
        initialValue = UserProfile()
    )

    var editedProfile by remember(profile) { mutableStateOf(profile) }
    var showApiKey by remember { mutableStateOf(false) }
    var hasChanges by remember { mutableStateOf(false) }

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
            Text(
                text = "👤 Profile",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = SoulTextPrimary
            )

            // ─── Avatar Card ──────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SoulCardSurface)
                    .border(1.dp, SoulDivider, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Avatar circle
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SoulAccentGreen.copy(0.2f))
                        .border(2.dp, SoulAccentGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🌱",
                        fontSize = 28.sp
                    )
                }

                Column {
                    Text(
                        text = editedProfile.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoulTextPrimary
                    )
                    Text(
                        text = "Age ${editedProfile.age} · IT Professional",
                        fontSize = 13.sp,
                        color = SoulTextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    // Weight loss progress
                    val lossRemaining = editedProfile.weightLossRemaining
                    val lossProgress = ((editedProfile.weightKg - profile.targetWeightKg) /
                            (96f - profile.targetWeightKg)).coerceIn(0f, 1f)
                    Text(
                        text = "🎯 ${lossRemaining.toInt()}kg to goal",
                        fontSize = 12.sp,
                        color = SoulAccentGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // ─── Body Stats ───────────────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                Text("📊 Body Stats", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SoulTextPrimary)
                Spacer(Modifier.height(12.dp))

                // Weight progress visualization
                val weightLossTarget = 21f  // kg
                val lossAchieved = 96f - editedProfile.weightKg
                val lossProgress = (lossAchieved / weightLossTarget).coerceIn(0f, 1f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("96 kg", fontSize = 11.sp, color = WorkText)
                    Text("Current: ${editedProfile.weightKg.toInt()} kg", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoulTextPrimary)
                    Text("75 kg", fontSize = 11.sp, color = SoulAccentGreen)
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(WorkText.copy(0.15f))
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(lossProgress).fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp)).background(SoulAccentGreen)
                    )
                }
                Spacer(Modifier.height(12.dp))

                // Weight slider
                Text("Current Weight: ${editedProfile.weightKg.toInt()} kg", fontSize = 13.sp, color = SoulTextSecondary)
                Slider(
                    value = editedProfile.weightKg,
                    onValueChange = {
                        editedProfile = editedProfile.copy(weightKg = it)
                        hasChanges = true
                    },
                    valueRange = 60f..120f,
                    steps = 59,
                    colors = SliderDefaults.colors(
                        thumbColor = SoulAccentGreen,
                        activeTrackColor = SoulAccentGreen,
                        inactiveTrackColor = SoulDivider
                    )
                )

                Spacer(Modifier.height(8.dp))

                // Stats grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem("Height", "${editedProfile.heightCm.toInt()} cm", "📏")
                    StatItem("Target", "${editedProfile.targetWeightKg.toInt()} kg", "🎯")
                    StatItem("BMI", "%.1f".format(editedProfile.bmi), "⚖️")
                    StatItem("Age", "${editedProfile.age}y", "🎂")
                }
            }

            // ─── Shift Pattern ────────────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                Text("📅 Shift Pattern", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SoulTextPrimary)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your schedule is semi-fixed. Default pattern shown below. Tap any day to override.",
                    fontSize = 12.sp,
                    color = SoulTextSecondary,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val shiftDays = listOf(
                        "Mon" to ShiftType.AM_SHIFT,
                        "Tue" to ShiftType.AM_SHIFT,
                        "Wed" to ShiftType.PM_SHIFT,
                        "Thu" to ShiftType.PM_SHIFT,
                        "Fri" to ShiftType.PM_SHIFT,
                        "Sat" to ShiftType.OFF,
                        "Sun" to ShiftType.OFF
                    )
                    shiftDays.forEach { (day, shift) ->
                        val (bg, tc) = when (shift) {
                            ShiftType.AM_SHIFT -> SoulAccentBlue.copy(0.15f) to SoulAccentBlue
                            ShiftType.PM_SHIFT -> PrepText.copy(0.15f) to PrepText
                            ShiftType.OFF -> FreeText.copy(0.15f) to FreeText
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(day, fontSize = 10.sp, color = SoulTextSecondary)
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(bg).padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(shift.emoji, fontSize = 14.sp)
                            }
                            Text(
                                when (shift) {
                                    ShiftType.AM_SHIFT -> "AM"
                                    ShiftType.PM_SHIFT -> "PM"
                                    ShiftType.OFF -> "OFF"
                                },
                                fontSize = 9.sp,
                                color = tc,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ─── Diet Preferences ─────────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                Text("🥗 Diet & Nutrition", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SoulTextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrefChip("🌿 Vegetarian")
                    PrefChip("🥚 Eggs")
                    PrefChip("💊 Supplements")
                }
                Spacer(Modifier.height(8.dp))
                Text("Daily eggs: ${editedProfile.eggsPerDay} boiled", fontSize = 13.sp, color = SoulTextSecondary)
                Text("Caloric target: 1800–1900 kcal", fontSize = 12.sp, color = SoulTextSecondary)
                Text("Protein target: 130–140g/day", fontSize = 12.sp, color = ProteinColor)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(WaterBlue.copy(0.07f))
                        .padding(8.dp)
                ) {
                    Text(
                        "💧 No water 30 min before or 45 min after heavy meals",
                        fontSize = 11.sp,
                        color = WaterBlue.copy(0.9f),
                        lineHeight = 16.sp
                    )
                }
            }

            // ─── Gemini API Key ───────────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                Text("✨ AI Integration", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SoulTextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Connect Google Gemini AI for personalized macro and hydration targets.",
                    fontSize = 12.sp,
                    color = SoulTextSecondary,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = editedProfile.geminiApiKey,
                    onValueChange = {
                        editedProfile = editedProfile.copy(geminiApiKey = it)
                        hasChanges = true
                    },
                    label = { Text("Gemini API Key") },
                    placeholder = { Text("Paste your API key here") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showApiKey = !showApiKey }) {
                            Text(if (showApiKey) "Hide" else "Show", fontSize = 11.sp, color = SoulAccentGreen)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoulAccentGreen,
                        focusedLabelColor = SoulAccentGreen,
                        unfocusedBorderColor = SoulDivider,
                        focusedTextColor = SoulTextPrimary,
                        unfocusedTextColor = SoulTextPrimary
                    )
                )
                Spacer(Modifier.height(4.dp))
                if (editedProfile.geminiApiKey.isBlank()) {
                    Text(
                        "⚠️ Placeholder mode: Static macro calculations active",
                        fontSize = 11.sp,
                        color = MealText
                    )
                } else {
                    Text(
                        "✅ Gemini API key configured",
                        fontSize = 11.sp,
                        color = SoulAccentGreen
                    )
                }
            }

            // ─── Save Button ──────────────────────────────────────────────────
            if (hasChanges) {
                Button(
                    onClick = {
                        viewModel.saveProfile(editedProfile)
                        hasChanges = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SoulAccentGreen),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "💾 Save Profile",
                        color = SoulNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(emoji, fontSize = 18.sp)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoulTextPrimary)
        Text(label, fontSize = 10.sp, color = SoulTextSecondary)
    }
}

@Composable
private fun PrefChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SoulAccentGreen.copy(0.12f))
            .border(1.dp, SoulAccentGreen.copy(0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(label, fontSize = 11.sp, color = SoulAccentGreen, fontWeight = FontWeight.Medium)
    }
}
