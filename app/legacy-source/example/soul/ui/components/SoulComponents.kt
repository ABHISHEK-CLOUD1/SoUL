package com.example.soul.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soul.data.model.ScheduleBlock
import com.example.soul.data.model.ScheduleCategory
import com.example.soul.theme.*
import androidx.compose.foundation.Canvas

// ─── Category Color Mapping ────────────────────────────────────────────────────

fun categoryBgColor(category: ScheduleCategory): Color = when (category) {
    ScheduleCategory.SLEEP -> SleepBackgroundDark
    ScheduleCategory.WORK -> WorkBackgroundDark
    ScheduleCategory.MEAL -> MealBackgroundDark
    ScheduleCategory.GYM -> GymBackgroundDark
    ScheduleCategory.FREE -> FreeBackgroundDark
    ScheduleCategory.PREP -> PrepBackgroundDark
    ScheduleCategory.COMMUTE -> CommuteBackgroundDark
    ScheduleCategory.FLEX -> FlexBackgroundDark
}

fun categoryAccentColor(category: ScheduleCategory): Color = when (category) {
    ScheduleCategory.SLEEP -> SleepBackground
    ScheduleCategory.WORK -> WorkBackground
    ScheduleCategory.MEAL -> MealBackground
    ScheduleCategory.GYM -> GymBackground
    ScheduleCategory.FREE -> FreeBackground
    ScheduleCategory.PREP -> PrepBackground
    ScheduleCategory.COMMUTE -> CommuteBackground
    ScheduleCategory.FLEX -> FlexBackground
}

fun categoryTextColor(category: ScheduleCategory): Color = when (category) {
    ScheduleCategory.SLEEP -> SleepText
    ScheduleCategory.WORK -> WorkText
    ScheduleCategory.MEAL -> MealText
    ScheduleCategory.GYM -> GymText
    ScheduleCategory.FREE -> FreeText
    ScheduleCategory.PREP -> PrepText
    ScheduleCategory.COMMUTE -> CommuteText
    ScheduleCategory.FLEX -> FlexText
}

// ─── Soul Card (glassmorphism-style) ──────────────────────────────────────────

@Composable
fun SoulCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SoulCardSurface,
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = SoulDivider,
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(16.dp),
        content = content
    )
}

// ─── Category Chip ────────────────────────────────────────────────────────────

@Composable
fun CategoryChip(category: ScheduleCategory, modifier: Modifier = Modifier) {
    val bgColor = categoryAccentColor(category)
    val textColor = categoryTextColor(category)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${category.emoji} ${category.displayName}",
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

// ─── Circular Macro Ring ──────────────────────────────────────────────────────

@Composable
fun CircularMacroRing(
    label: String,
    current: Float,
    target: Float,
    color: Color,
    unit: String,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp
) {
    val progress = if (target > 0) (current / target).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "macroRing"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                val radius = (this.size.minDimension - strokeWidth) / 2f
                val center = this.center

                // Background track
                drawCircle(
                    color = color.copy(alpha = 0.15f),
                    radius = radius,
                    style = Stroke(width = strokeWidth)
                )

                // Progress arc
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (unit == "L") "%.1f".format(current) else "%.0f".format(current),
                    fontSize = if (size >= 100.dp) 18.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = unit,
                    fontSize = 10.sp,
                    color = SoulTextSecondary
                )
            }
        }

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = SoulTextSecondary
        )
        Text(
            text = "${if (unit == "L") "%.1f".format(current) else "%.0f".format(current)} / ${if (unit == "L") "%.1f".format(target) else "%.0f".format(target)} $unit",
            fontSize = 11.sp,
            color = color.copy(alpha = 0.8f)
        )
    }
}

// ─── Water Progress Bar ───────────────────────────────────────────────────────

@Composable
fun WaterProgressBar(
    consumedMl: Int,
    targetMl: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (targetMl > 0) (consumedMl.toFloat() / targetMl).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800),
        label = "waterBar"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "💧 Water Intake",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SoulTextPrimary
            )
            Text(
                text = "%.1fL / %.1fL".format(consumedMl / 1000f, targetMl / 1000f),
                fontSize = 13.sp,
                color = WaterBlue,
                fontWeight = FontWeight.SemiBold
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(WaterBlue.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(WaterBlue.copy(alpha = 0.7f), WaterBlue)
                        )
                    )
            )
        }

        Text(
            text = if (progress >= 1f) "✅ Daily goal achieved!" else "${((1f - progress) * targetMl / 1000f).let { "%.1f".format(it) }}L remaining",
            fontSize = 11.sp,
            color = if (progress >= 1f) SoulAccentGreen else SoulTextSecondary
        )
    }
}

// ─── Schedule Block Row (Timeline Item) ───────────────────────────────────────

@Composable
fun TimelineBlockRow(
    block: ScheduleBlock,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val accentColor = categoryAccentColor(block.category)
    val bgColor = if (isActive) categoryBgColor(block.category) else Color.Transparent

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(if (isActive) Modifier.border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)) else Modifier)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Time column
        Column(
            modifier = Modifier.width(54.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = block.startTimeStr,
                fontSize = 12.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color = if (isActive) accentColor else SoulTextSecondary
            )
            Text(
                text = block.endTimeStr,
                fontSize = 10.sp,
                color = SoulTextSecondary.copy(alpha = 0.7f)
            )
        }

        // Vertical line + dot
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (isActive) accentColor else SoulDivider)
            )
        }

        // Content column
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = block.category.emoji,
                    fontSize = 14.sp
                )
                Text(
                    text = block.label,
                    fontSize = 13.sp,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isActive) accentColor else SoulTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(accentColor.copy(alpha = 0.2f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "NOW",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor
                        )
                    }
                }
            }

            if (block.waterNote.isNotEmpty() || block.suppNote.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (block.waterNote.isNotEmpty()) {
                        Text(
                            text = block.waterNote,
                            fontSize = 10.sp,
                            color = WaterBlue.copy(alpha = 0.8f)
                        )
                    }
                    if (block.suppNote.isNotEmpty()) {
                        Text(
                            text = block.suppNote,
                            fontSize = 10.sp,
                            color = SupplementRed.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

// ─── Next Event Card ──────────────────────────────────────────────────────────

@Composable
fun NextEventCard(
    nextBlock: ScheduleBlock?,
    minutesUntil: Long,
    modifier: Modifier = Modifier
) {
    val accentColor = nextBlock?.let { categoryAccentColor(it.category) } ?: SoulAccentGreen

    SoulCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = SoulCardSurface
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Next Up",
                    fontSize = 11.sp,
                    color = SoulTextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nextBlock?.label ?: "All done for today!",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoulTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (nextBlock != null) {
                    Text(
                        text = "at ${nextBlock.startTimeStr}",
                        fontSize = 12.sp,
                        color = accentColor
                    )
                }
            }

            if (nextBlock != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (minutesUntil < 60) "${minutesUntil}m" else "${minutesUntil / 60}h ${minutesUntil % 60}m",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = accentColor
                            )
                            Text(
                                text = "away",
                                fontSize = 10.sp,
                                color = SoulTextSecondary
                            )
                        }
                    }
                    Text(
                        text = nextBlock.category.emoji,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
