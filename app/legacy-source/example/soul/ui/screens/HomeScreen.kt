package com.example.soul.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soul.data.model.ScheduleBlock
import com.example.soul.data.model.ShiftType
import com.example.soul.theme.*
import com.example.soul.ui.components.*
import com.example.soul.viewmodel.HomeViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val hour by viewModel.currentHour.collectAsStateWithLifecycle()
    val minute by viewModel.currentMinute.collectAsStateWithLifecycle()
    val second by viewModel.currentSecond.collectAsStateWithLifecycle()
    val currentBlock by viewModel.currentBlock.collectAsStateWithLifecycle()
    val nextBlock by viewModel.nextBlock.collectAsStateWithLifecycle()
    val shiftType by viewModel.shiftType.collectAsStateWithLifecycle()
    val greeting by viewModel.greeting.collectAsStateWithLifecycle()
    val dailyLog by viewModel.dailyLog.collectAsStateWithLifecycle(
        initialValue = com.example.soul.data.model.DailyLog()
    )
    val schedule by viewModel.todaySchedule.collectAsStateWithLifecycle()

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
                        text = "$greeting, Soul 🌱",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoulTextPrimary
                    )
                    Text(
                        text = "Let's make today count",
                        fontSize = 13.sp,
                        color = SoulTextSecondary
                    )
                }

                // Shift type badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when (shiftType) {
                                ShiftType.AM_SHIFT -> Color(0xFF2D3347)
                                ShiftType.PM_SHIFT -> PrepBackgroundDark
                                ShiftType.OFF -> FreeBackgroundDark
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${shiftType.emoji} ${shiftType.displayName}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = when (shiftType) {
                            ShiftType.AM_SHIFT -> SoulAccentBlue
                            ShiftType.PM_SHIFT -> PrepText
                            ShiftType.OFF -> FreeText
                        }
                    )
                }
            }

            // ─── Live Clock ───────────────────────────────────────────────────
            LiveClockCard(hour = hour, minute = minute, second = second)

            // ─── Current Active Block ─────────────────────────────────────────
            currentBlock?.let { block ->
                CurrentBlockCard(block = block)
            }

            // ─── Next Event ───────────────────────────────────────────────────
            NextEventCard(
                nextBlock = nextBlock,
                minutesUntil = viewModel.getMinutesUntilNext()
            )

            // ─── Water Tracker ────────────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                WaterProgressBar(
                    consumedMl = dailyLog.waterMl,
                    targetMl = 3200
                )
                Spacer(Modifier.height(12.dp))
                // Quick-add water buttons
                Text(
                    text = "Quick Add",
                    fontSize = 12.sp,
                    color = SoulTextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(250, 500, 750).forEach { ml ->
                        Button(
                            onClick = { viewModel.addWater(ml) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WaterBlue.copy(alpha = 0.15f),
                                contentColor = WaterBlue
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(
                                text = "+${ml}ml",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ─── Today's Mini Timeline ────────────────────────────────────────
            SoulCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "📅 Today's Schedule",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoulTextPrimary
                )
                Spacer(Modifier.height(8.dp))
                schedule.forEach { block ->
                    val isActive = currentBlock == block
                    TimelineBlockRow(block = block, isActive = isActive)
                    if (block != schedule.last()) {
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            Spacer(Modifier.height(80.dp)) // Bottom nav clearance
        }
    }
}

@Composable
private fun LiveClockCard(hour: Int, minute: Int, second: Int) {
    val is24Hour = true
    val hourStr = if (is24Hour) "%02d".format(hour) else {
        val h = if (hour % 12 == 0) 12 else hour % 12
        "%02d".format(h)
    }
    val colonVisible by remember {
        derivedStateOf { second % 2 == 0 }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SoulCardSurface,
                        Color(0xFF1E2A3B)
                    )
                )
            )
            .border(1.dp, SoulDivider, RoundedCornerShape(20.dp))
            .padding(vertical = 20.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = hourStr,
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Black,
                    color = SoulTextPrimary,
                    letterSpacing = (-2).sp
                )
                Text(
                    text = if (colonVisible) ":" else " ",
                    fontSize = 50.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoulAccentGreen,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Text(
                    text = "%02d".format(minute),
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Black,
                    color = SoulTextPrimary,
                    letterSpacing = (-2).sp
                )
            }
            Text(
                text = ":%02d".format(second),
                fontSize = 18.sp,
                color = SoulTextSecondary.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CurrentBlockCard(block: ScheduleBlock) {
    val accentColor = categoryAccentColor(block.category)
    val bgColor = categoryBgColor(block.category)

    // Pulse animation for active block
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(2.dp, accentColor.copy(alpha = pulseAlpha), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = pulseAlpha))
                    )
                    Text(
                        text = "RIGHT NOW",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor,
                        letterSpacing = 1.sp
                    )
                }
                CategoryChip(category = block.category)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${block.category.emoji} ${block.label}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SoulTextPrimary
            )

            Text(
                text = block.timeRangeStr,
                fontSize = 12.sp,
                color = accentColor
            )

            if (block.waterNote.isNotEmpty() || block.suppNote.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (block.waterNote.isNotEmpty()) {
                        Text(
                            text = block.waterNote,
                            fontSize = 12.sp,
                            color = WaterBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (block.suppNote.isNotEmpty()) {
                        Text(
                            text = block.suppNote,
                            fontSize = 12.sp,
                            color = SupplementRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
