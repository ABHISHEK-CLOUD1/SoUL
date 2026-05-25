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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soul.data.model.AlarmItem
import com.example.soul.data.model.ShiftType
import com.example.soul.theme.*
import com.example.soul.viewmodel.AlarmsViewModel

@Composable
fun AlarmsScreen(viewModel: AlarmsViewModel = viewModel()) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val shiftType by viewModel.todayShiftType.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        text = "⏰ Alarms",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoulTextPrimary
                    )
                    Text(
                        text = "Smart alarms for ${shiftType.displayName}",
                        fontSize = 13.sp,
                        color = SoulTextSecondary
                    )
                }

                // Add custom alarm FAB
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SoulAccentGreen)
                        .clickable { showAddDialog = true }
                        .padding(10.dp)
                ) {
                    Text("+", fontSize = 20.sp, fontWeight = FontWeight.Black, color = SoulNavy)
                }
            }

            // ─── Info Banner ──────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoulAccentGreen.copy(0.08f))
                    .border(1.dp, SoulAccentGreen.copy(0.2f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "🔔 Alarms are auto-scheduled based on your shift pattern. Critical alarms (🔔) ring loud, reminders (🔕) are silent.",
                    fontSize = 12.sp,
                    color = SoulAccentGreen.copy(0.9f),
                    lineHeight = 18.sp
                )
            }

            // ─── Active alarm count ───────────────────────────────────────────
            val enabledCount = alarms.count { it.isEnabled }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Alarms (${alarms.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoulTextPrimary
                )
                Text(
                    text = "$enabledCount active",
                    fontSize = 12.sp,
                    color = SoulAccentGreen
                )
            }

            // ─── Alarm Cards ──────────────────────────────────────────────────
            alarms.forEach { alarm ->
                AlarmCard(
                    alarm = alarm,
                    onToggle = { enabled -> viewModel.toggleAlarm(alarm.id, enabled) }
                )
            }

            // ─── Shift schedule note ───────────────────────────────────────────
            SoulCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SoulCardSurface
            ) {
                Text("📋 Your Shift Pattern", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SoulTextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ShiftDayBadge("Mon", ShiftType.AM_SHIFT)
                    ShiftDayBadge("Tue", ShiftType.AM_SHIFT)
                    ShiftDayBadge("Wed", ShiftType.PM_SHIFT)
                    ShiftDayBadge("Thu", ShiftType.PM_SHIFT)
                    ShiftDayBadge("Fri", ShiftType.PM_SHIFT)
                    ShiftDayBadge("Sat", ShiftType.OFF)
                    ShiftDayBadge("Sun", ShiftType.OFF)
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }

    if (showAddDialog) {
        AddAlarmDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { label, hour, minute, isLoud ->
                viewModel.addCustomAlarm(label, hour, minute, isLoud)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AlarmCard(alarm: AlarmItem, onToggle: (Boolean) -> Unit) {
    val isLoud = alarm.isLoud
    val notifColor = if (isLoud) WorkText else SoulAccentGreen

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SoulCardSurface)
            .border(1.dp, SoulDivider, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Loud/silent indicator
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(notifColor.copy(0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(if (isLoud) "🔔" else "🔕", fontSize = 18.sp)
        }

        Column(modifier = Modifier.weight(1f)) {
            // Time display
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "%02d:%02d".format(alarm.hour, alarm.minute),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alarm.isEnabled) SoulTextPrimary else SoulTextSecondary
                )
                Text(
                    text = if (alarm.hour < 12) "AM" else "PM",
                    fontSize = 13.sp,
                    color = SoulTextSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            Text(
                text = alarm.label,
                fontSize = 13.sp,
                color = if (alarm.isEnabled) SoulTextSecondary else SoulTextSecondary.copy(0.4f)
            )

            if (alarm.isCustom) {
                Text("Custom alarm", fontSize = 10.sp, color = SoulAccentGreen)
            }
        }

        Switch(
            checked = alarm.isEnabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SoulNavy,
                checkedTrackColor = SoulAccentGreen,
                uncheckedThumbColor = SoulTextSecondary,
                uncheckedTrackColor = SoulDivider
            )
        )
    }
}

@Composable
private fun ShiftDayBadge(day: String, shiftType: ShiftType) {
    val (bg, text) = when (shiftType) {
        ShiftType.AM_SHIFT -> SoulAccentBlue.copy(0.15f) to SoulAccentBlue
        ShiftType.PM_SHIFT -> PrepText.copy(0.15f) to PrepText
        ShiftType.OFF -> FreeText.copy(0.15f) to FreeText
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(day, fontSize = 10.sp, color = SoulTextSecondary)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(bg)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = shiftType.emoji,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun AddAlarmDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Int, Boolean) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var hourText by remember { mutableStateOf("") }
    var minuteText by remember { mutableStateOf("") }
    var isLoud by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SoulDarkSurface,
        title = {
            Text("➕ Add Custom Alarm", color = SoulTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label (e.g. 'Medication')") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoulAccentGreen,
                        focusedLabelColor = SoulAccentGreen,
                        unfocusedBorderColor = SoulDivider,
                        focusedTextColor = SoulTextPrimary,
                        unfocusedTextColor = SoulTextPrimary
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { if (it.length <= 2) hourText = it.filter { c -> c.isDigit() } },
                        label = { Text("Hour (0-23)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SoulAccentGreen,
                            focusedLabelColor = SoulAccentGreen,
                            unfocusedBorderColor = SoulDivider,
                            focusedTextColor = SoulTextPrimary,
                            unfocusedTextColor = SoulTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { if (it.length <= 2) minuteText = it.filter { c -> c.isDigit() } },
                        label = { Text("Minute (0-59)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SoulAccentGreen,
                            focusedLabelColor = SoulAccentGreen,
                            unfocusedBorderColor = SoulDivider,
                            focusedTextColor = SoulTextPrimary,
                            unfocusedTextColor = SoulTextPrimary
                        )
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isLoud) "🔔 Loud alarm" else "🔕 Silent reminder",
                        fontSize = 13.sp,
                        color = SoulTextPrimary
                    )
                    Switch(
                        checked = isLoud,
                        onCheckedChange = { isLoud = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = WorkText,
                            checkedThumbColor = SoulNavy,
                            uncheckedTrackColor = SoulDivider
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = hourText.toIntOrNull()?.coerceIn(0, 23) ?: 0
                    val m = minuteText.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    if (label.isNotBlank()) onAdd(label, h, m, isLoud)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SoulAccentGreen),
                enabled = label.isNotBlank() && hourText.isNotBlank() && minuteText.isNotBlank()
            ) {
                Text("Add Alarm", color = SoulNavy, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoulTextSecondary)
            }
        }
    )
}
