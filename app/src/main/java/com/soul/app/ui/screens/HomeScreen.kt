package com.soul.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soul.app.data.model.ScheduleBlock
import com.soul.app.data.model.ShiftType
import com.soul.app.data.schedule.ShiftUtils
import com.soul.app.ui.components.*
import com.soul.app.ui.theme.*
import com.soul.app.viewmodel.HomeViewModel
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val currentTime    by viewModel.currentTime.collectAsState()
    val greeting       by viewModel.greeting.collectAsState()
    val todaySchedule  by viewModel.todaySchedule.collectAsState()
    val currentBlock   by viewModel.currentBlock.collectAsState()
    val nextBlock      by viewModel.nextBlock.collectAsState()
    val minutesUntilNext by viewModel.minutesUntilNext.collectAsState()
    val dailyLog       by viewModel.dailyLog.collectAsState()
    val macroTarget    by viewModel.macroTarget.collectAsState()
    val aiMemory       by viewModel.aiMemory.collectAsState()
    val aiAnswer       by viewModel.aiAnswer.collectAsState()
    val isAiLoading    by viewModel.isAiLoading.collectAsState()
    val shiftType      = viewModel.shiftType

    val listState = rememberLazyListState()

    LazyColumn(
        state   = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundNavy)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        // ── Greeting & Live Clock ──────────────────────────────────────────────
        item {
            HomeHeaderSection(
                greeting   = greeting,
                time       = currentTime,
                shiftType  = shiftType
            )
        }

        item {
            SoulAiBox(
                answer = aiAnswer,
                isLoading = isAiLoading,
                memoryCount = aiMemory.size,
                onAsk = viewModel::askSoul
            )
        }

        item {
            MacroSnapshot(
                protein = macroTarget.proteinGrams,
                carbs = macroTarget.carbGrams,
                water = macroTarget.waterLiters
            )
        }

        // ── Current Block ──────────────────────────────────────────────────────
        currentBlock?.let { block ->
            item {
                CurrentBlockCard(block = block)
            }
        }

        // ── Next Event Card ────────────────────────────────────────────────────
        nextBlock?.let { block ->
            item {
                NextEventCard(block = block, minutesUntil = minutesUntilNext)
            }
        }

        // ── Water Intake ───────────────────────────────────────────────────────
        item {
            WaterSection(
                waterMl       = dailyLog.waterMl,
                targetMl      = 3200,
                onAddWater    = { ml -> viewModel.addWater(ml) }
            )
        }

        // ── Today's Schedule Mini-Timeline ────────────────────────────────────
        item {
            Text(
                text  = "Today's Schedule",
                style = MaterialTheme.typography.titleSmall,
                color = OnBackground,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(todaySchedule) { block ->
            val isActive = currentBlock?.label == block.label &&
                           currentBlock?.startHour == block.startHour
            TimelineBlock(
                block    = block,
                isActive = isActive,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun SoulAiBox(
    answer: String,
    isLoading: Boolean,
    memoryCount: Int,
    onAsk: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    SoulCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, contentDescription = null, tint = AccentGreen)
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Ask S.O.U.L.", style = MaterialTheme.typography.titleSmall, color = OnBackground, fontWeight = FontWeight.SemiBold)
                Text("$memoryCount memory items saved locally", style = MaterialTheme.typography.labelSmall, color = SubtleGray)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Ask about food, sleep, workouts, cravings...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            minLines = 1,
            maxLines = 3,
            trailingIcon = {
                IconButton(
                    onClick = {
                        onAsk(query)
                        query = ""
                    },
                    enabled = query.isNotBlank() && !isLoading
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Ask S.O.U.L.", tint = AccentGreen)
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentGreen,
                unfocusedBorderColor = OutlineColor,
                focusedTextColor = OnBackground,
                unfocusedTextColor = OnBackground,
                cursorColor = AccentGreen
            )
        )
        if (isLoading || answer.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                color = SurfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isLoading) "Thinking with your profile and memory..." else answer,
                    color = OnSurface,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun MacroSnapshot(protein: Float, carbs: Float, water: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SnapshotPill("Protein", "${protein.toInt()}g", ProteinOrange, Modifier.weight(1f))
        SnapshotPill("Carbs", "${carbs.toInt()}g", CarbsGreen, Modifier.weight(1f))
        SnapshotPill("Water", "${"%.1f".format(water)}L", WaterBlue, Modifier.weight(1f))
    }
}

@Composable
private fun SnapshotPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.13f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.32f))
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, color = SubtleGray, style = MaterialTheme.typography.labelSmall)
        }
    }
}

// ─── Header Section ───────────────────────────────────────────────────────────

@Composable
private fun HomeHeaderSection(
    greeting:  String,
    time:      LocalTime,
    shiftType: ShiftType
) {
    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    val pulsate by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue   = 0.85f,
        targetValue    = 1f,
        animationSpec  = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label          = "pulse_alpha"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text  = greeting,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurface
        )
        Spacer(Modifier.height(8.dp))
        // Giant Clock
        Text(
            text       = time.format(formatter),
            style      = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color      = OnBackground,
            modifier   = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        // Shift Badge
        val (badgeText, badgeColor) = when (shiftType) {
            ShiftType.AM_SHIFT -> "⛅ AM SHIFT" to Color(0xFFFAB1A0)
            ShiftType.PM_SHIFT -> "🌙 PM SHIFT" to Color(0xFFA29BFE)
            ShiftType.OFF      -> "🌴 DAY OFF"  to Color(0xFF55EFC4)
        }
        Surface(
            color  = badgeColor.copy(alpha = 0.15f),
            shape  = RoundedCornerShape(20.dp),
            modifier = Modifier.border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
        ) {
            Text(
                text  = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = badgeColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

// ─── Current Block Card ───────────────────────────────────────────────────────

@Composable
private fun CurrentBlockCard(block: ScheduleBlock) {
    val bg     = categoryBgColor(block.category)
    val accent = categoryTextColor(block.category)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(bg.copy(alpha = 0.25f), bg.copy(alpha = 0.08f))
                )
            )
            .border(1.5.dp, bg.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(categoryEmoji(block.category), fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text  = "Happening Now",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.copy(alpha = 0.8f)
                    )
                    Text(
                        text  = block.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                Spacer(Modifier.weight(1f))
                Surface(
                    color = bg.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text  = "${block.startTimeLabel()} – ${block.endTimeLabel()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (block.waterNote.isNotEmpty() || block.suppNote.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = bg.copy(alpha = 0.3f))
                Spacer(Modifier.height(8.dp))
                if (block.waterNote.isNotEmpty()) {
                    Text(block.waterNote, style = MaterialTheme.typography.labelSmall, color = WaterBlue)
                }
                if (block.suppNote.isNotEmpty()) {
                    Text(block.suppNote, style = MaterialTheme.typography.labelSmall, color = AccentGreen)
                }
            }
        }
    }
}

// ─── Water Section ────────────────────────────────────────────────────────────

@Composable
private fun WaterSection(
    waterMl:    Int,
    targetMl:   Int,
    onAddWater: (Int) -> Unit
) {
    SoulCard {
        Text(
            text  = "💧 Water Intake",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = OnBackground
        )
        Spacer(Modifier.height(12.dp))
        WaterProgressBar(consumed = waterMl, target = targetMl)
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(250, 500, 750).forEach { ml ->
                Button(
                    onClick  = { onAddWater(ml) },
                    modifier = Modifier.weight(1f),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = WaterBlue.copy(alpha = 0.2f),
                        contentColor   = WaterBlue
                    ),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text(
                        text  = "+${ml}ml",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
