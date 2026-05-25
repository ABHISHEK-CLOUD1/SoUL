package com.soul.app.ui.components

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
import androidx.compose.foundation.Canvas
import com.soul.app.data.model.ScheduleBlock
import com.soul.app.data.model.ScheduleCategory
import com.soul.app.ui.theme.*
import kotlin.math.min

// ─── Category Color Helpers ───────────────────────────────────────────────────

fun categoryBgColor(cat: ScheduleCategory): Color = when (cat) {
    ScheduleCategory.SLEEP   -> SleepBg
    ScheduleCategory.WORK    -> WorkBg
    ScheduleCategory.MEAL    -> MealBg
    ScheduleCategory.GYM     -> GymBg
    ScheduleCategory.FREE    -> FreeBg
    ScheduleCategory.PREP    -> PrepBg
    ScheduleCategory.COMMUTE -> CommuteBg
    ScheduleCategory.FLEX    -> FlexBg
}

fun categoryTextColor(cat: ScheduleCategory): Color = when (cat) {
    ScheduleCategory.SLEEP   -> SleepText
    ScheduleCategory.WORK    -> WorkText
    ScheduleCategory.MEAL    -> MealText
    ScheduleCategory.GYM     -> GymText
    ScheduleCategory.FREE    -> FreeText
    ScheduleCategory.PREP    -> PrepText
    ScheduleCategory.COMMUTE -> CommuteText
    ScheduleCategory.FLEX    -> FlexText
}

fun categoryEmoji(cat: ScheduleCategory): String = when (cat) {
    ScheduleCategory.SLEEP   -> "😴"
    ScheduleCategory.WORK    -> "💼"
    ScheduleCategory.MEAL    -> "🍳"
    ScheduleCategory.GYM     -> "💪"
    ScheduleCategory.FREE    -> "🎯"
    ScheduleCategory.PREP    -> "🛁"
    ScheduleCategory.COMMUTE -> "🚌"
    ScheduleCategory.FLEX    -> "⚡"
}

// ─── CategoryChip ─────────────────────────────────────────────────────────────

@Composable
fun CategoryChip(category: ScheduleCategory, label: String, modifier: Modifier = Modifier) {
    val bg   = categoryBgColor(category)
    val text = categoryTextColor(category)

    Surface(
        color  = bg,
        shape  = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text  = categoryEmoji(category),
                fontSize = 12.sp
            )
            Text(
                text  = label,
                color = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─── WaterProgressBar ─────────────────────────────────────────────────────────

@Composable
fun WaterProgressBar(consumed: Int, target: Int, modifier: Modifier = Modifier) {
    val progress = (consumed.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue     = progress,
        animationSpec   = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label           = "water_progress"
    )
    val consumedL = consumed / 1000f
    val targetL   = target  / 1000f

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text  = "💧 Water",
                style = MaterialTheme.typography.labelMedium,
                color = WaterBlue
            )
            Text(
                text  = "${"%.1f".format(consumedL)} / ${"%.1f".format(targetL)} L",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurface
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(SurfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.horizontalGradient(listOf(WaterBlue, Color(0xFF74B9FF)))
                    )
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text  = "${(animatedProgress * 100).toInt()}% of daily goal",
            style = MaterialTheme.typography.labelSmall,
            color = SubtleGray
        )
    }
}

// ─── CircularMacroRing ────────────────────────────────────────────────────────

@Composable
fun CircularMacroRing(
    label:   String,
    current: Float,
    target:  Float,
    color:   Color,
    unit:    String,
    size:    Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    val progress = (current / target).coerceIn(0f, 1f)
    val animProg by animateFloatAsState(
        targetValue   = progress,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label         = "macro_ring_$label"
    )

    Column(
        modifier            = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
            Canvas(modifier = Modifier.size(size)) {
                val stroke    = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                val sweepAngle = animProg * 360f
                // Background track
                drawArc(
                    color      = color.copy(alpha = 0.15f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter  = false,
                    style      = stroke
                )
                // Progress arc
                drawArc(
                    color      = color,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter  = false,
                    style      = stroke
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text  = if (unit == "L") "${"%.1f".format(current)}" else "${current.toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text  = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = SubtleGray
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text  = label,
            style = MaterialTheme.typography.labelMedium,
            color = OnSurface,
            fontWeight = FontWeight.Medium
        )
        Text(
            text  = "/ ${ if (unit == "L") "${"%.1f".format(target)} L" else "${target.toInt()} $unit" }",
            style = MaterialTheme.typography.labelSmall,
            color = SubtleGray
        )
    }
}

// ─── TimelineBlock ────────────────────────────────────────────────────────────

@Composable
fun TimelineBlock(
    block:    ScheduleBlock,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val bg      = if (isActive) categoryBgColor(block.category).copy(alpha = 0.18f) else Color.Transparent
    val accent  = categoryBgColor(block.category)
    val textCol = if (isActive) categoryTextColor(block.category) else OnSurface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (isActive) Modifier.border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                else Modifier
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Time column
        Column(
            modifier = Modifier.width(56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text  = block.startTimeLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) accent else SubtleGray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text  = "↓",
                color = SubtleGray,
                fontSize = 10.sp
            )
            Text(
                text  = block.endTimeLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = SubtleGray
            )
        }

        // Category dot
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(accent)
        )

        // Content
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text  = categoryEmoji(block.category) + " " + block.label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = textCol,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (block.isFlex) {
                    Spacer(Modifier.width(4.dp))
                    Text("FLEX", style = MaterialTheme.typography.labelSmall,
                        color = FlexText, fontWeight = FontWeight.Bold)
                }
            }
            if (block.waterNote.isNotEmpty()) {
                Text(
                    text  = block.waterNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = WaterBlue,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (block.suppNote.isNotEmpty()) {
                Text(
                    text  = block.suppNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentGreen,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        if (isActive) {
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent.copy(alpha = 0.2f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text("NOW", style = MaterialTheme.typography.labelSmall,
                    color = accent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ─── SoulCard ─────────────────────────────────────────────────────────────────

@Composable
fun SoulCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier  = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape     = RoundedCornerShape(8.dp),
                ambientColor   = Color.Black.copy(alpha = 0.12f),
                spotColor      = Color.Black.copy(alpha = 0.12f)
            ),
        color     = SurfaceDark.copy(alpha = 0.88f),
        shape     = RoundedCornerShape(8.dp),
        border    = androidx.compose.foundation.BorderStroke(1.dp, OutlineColor.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content  = content
        )
    }
}

// ─── NextEventCard ────────────────────────────────────────────────────────────

@Composable
fun NextEventCard(
    block:        ScheduleBlock,
    minutesUntil: Long,
    modifier:     Modifier = Modifier
) {
    val bg     = categoryBgColor(block.category)
    val accent = categoryTextColor(block.category)

    SoulCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.fillMaxWidth()
        ) {
            // Emoji circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(bg.copy(alpha = 0.2f))
            ) {
                Text(categoryEmoji(block.category), fontSize = 22.sp)
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = "Next Up",
                    style = MaterialTheme.typography.labelSmall,
                    color = SubtleGray
                )
                Text(
                    text  = block.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text  = "${block.startTimeLabel()} – ${block.endTimeLabel()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SubtleGray
                )
            }

            // Countdown badge
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(AccentGreen.copy(alpha = 0.3f), AccentGreen.copy(alpha = 0.1f))
                            )
                        )
                        .border(1.dp, AccentGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text  = "$minutesUntil",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AccentGreen
                        )
                        Text(
                            text  = "min",
                            style = MaterialTheme.typography.labelSmall,
                            color = SubtleGray
                        )
                    }
                }
            }
        }
    }
}
