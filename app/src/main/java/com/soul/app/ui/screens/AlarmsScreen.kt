package com.soul.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.soul.app.data.model.AlarmItem
import com.soul.app.data.model.ShiftType
import com.soul.app.ui.components.SoulCard
import com.soul.app.ui.theme.*
import com.soul.app.viewmodel.AlarmsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmsScreen(vm: AlarmsViewModel = viewModel()) {
    val alarms    by vm.alarms.collectAsState()
    val shiftType = vm.shiftType
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundNavy,
        floatingActionButton = {
            FloatingActionButton(
                onClick          = { showAddDialog = true },
                containerColor   = AccentGreen,
                contentColor     = White,
                shape            = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Alarm")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding      = PaddingValues(vertical = 20.dp)
        ) {
            // ── Header ──────────────────────────────────────────────────────
            item {
                Column {
                    Text(
                        text  = "⏰ Smart Alarms",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnBackground
                    )
                    Text(
                        text  = "Tuned for ${shiftType.displayName()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentGreen
                    )
                }
            }

            // ── Info Banner ──────────────────────────────────────────────────
            item {
                Surface(
                    color    = AccentGreen.copy(alpha = 0.1f),
                    shape    = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, AccentGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier          = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ℹ️", fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text  = "Alarms auto-schedule based on your shift pattern (Mon/Tue AM · Wed–Fri PM · Sat/Sun Off)",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentGreen.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // ── Alarm Cards ──────────────────────────────────────────────────
            items(alarms, key = { it.id }) { alarm ->
                AlarmCard(
                    alarm    = alarm,
                    onToggle = { enabled -> vm.toggleAlarm(alarm.id, enabled) }
                )
            }

            if (alarms.isEmpty()) {
                item {
                    Box(
                        modifier            = Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment    = Alignment.Center
                    ) {
                        Text(
                            text  = "No alarms set.\nTap + to add one.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SubtleGray
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddAlarmDialog(
            onDismiss = { showAddDialog = false },
            onAdd     = { label, hour, min, loud ->
                vm.addCustomAlarm(label, hour, min, loud)
                showAddDialog = false
            }
        )
    }
}

// ─── Alarm Card ───────────────────────────────────────────────────────────────

@Composable
private fun AlarmCard(alarm: AlarmItem, onToggle: (Boolean) -> Unit) {
    val isLoud = alarm.isLoud
    val trackColor = if (alarm.isEnabled) AccentGreen else SubtleGray

    Surface(
        color    = SurfaceDark,
        shape    = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (alarm.isEnabled) AccentGreen.copy(0.25f) else OutlineColor, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Alarm icon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (alarm.isEnabled) AccentGreen.copy(0.15f)
                        else SubtleGray.copy(0.1f)
                    )
            ) {
                Text(if (isLoud) "🔔" else "🔕", fontSize = 20.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = alarm.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (alarm.isEnabled) OnBackground else SubtleGray
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text  = alarm.timeLabel(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (alarm.isEnabled) AccentGreen else SubtleGray
                    )
                    Text(
                        text  = if (isLoud) "• LOUD" else "• silent",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLoud && alarm.isEnabled) ProteinOrange else SubtleGray
                    )
                }
            }

            Switch(
                checked       = alarm.isEnabled,
                onCheckedChange = onToggle,
                colors        = SwitchDefaults.colors(
                    checkedThumbColor       = White,
                    checkedTrackColor       = AccentGreen,
                    uncheckedThumbColor     = SubtleGray,
                    uncheckedTrackColor     = SurfaceVariant,
                    uncheckedBorderColor    = OutlineColor
                )
            )
        }
    }
}

// ─── Add Alarm Dialog ─────────────────────────────────────────────────────────

@Composable
private fun AddAlarmDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Int, Boolean) -> Unit
) {
    var label    by remember { mutableStateOf("") }
    var hourStr  by remember { mutableStateOf("") }
    var minStr   by remember { mutableStateOf("") }
    var isLoud   by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest  = onDismiss,
        containerColor    = SurfaceVariant,
        titleContentColor = OnBackground,
        textContentColor  = OnSurface,
        title = { Text("Add Custom Alarm", fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value         = label,
                    onValueChange = { label = it },
                    label         = { Text("Alarm Label") },
                    singleLine    = true,
                    colors        = alarmFieldColors()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value         = hourStr,
                        onValueChange = { if (it.length <= 2) hourStr = it },
                        label         = { Text("Hour (0–23)") },
                        singleLine    = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier      = Modifier.weight(1f),
                        colors        = alarmFieldColors()
                    )
                    OutlinedTextField(
                        value         = minStr,
                        onValueChange = { if (it.length <= 2) minStr = it },
                        label         = { Text("Min (0–59)") },
                        singleLine    = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier      = Modifier.weight(1f),
                        colors        = alarmFieldColors()
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked       = isLoud,
                        onCheckedChange = { isLoud = it },
                        colors        = SwitchDefaults.colors(
                            checkedTrackColor = ProteinOrange,
                            checkedThumbColor = White
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text  = if (isLoud) "🔔 Loud Alarm" else "🔕 Silent Reminder",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isLoud) ProteinOrange else SubtleGray
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = hourStr.toIntOrNull()?.coerceIn(0, 23) ?: 8
                    val m = minStr.toIntOrNull()?.coerceIn(0, 59)  ?: 0
                    val l = label.ifBlank { "Custom Alarm" }
                    onAdd(l, h, m, isLoud)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
            ) { Text("Add", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SubtleGray) }
        }
    )
}

@Composable
private fun alarmFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = AccentGreen,
    focusedLabelColor    = AccentGreen,
    cursorColor          = AccentGreen,
    unfocusedBorderColor = OutlineColor,
    unfocusedLabelColor  = SubtleGray,
    focusedTextColor     = OnBackground,
    unfocusedTextColor   = OnBackground
)
