package com.example.soul.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soul.data.model.ScheduleBlock
import com.example.soul.data.model.ScheduleCategory
import com.example.soul.data.model.ShiftType
import com.example.soul.data.schedule.SoulSchedule
import com.example.soul.theme.*
import com.example.soul.ui.components.*
import com.example.soul.viewmodel.HomeViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(viewModel: HomeViewModel = viewModel()) {
    val cal = Calendar.getInstance()
    val todayCalDay = cal.get(Calendar.DAY_OF_WEEK)
    val todayIso = when (todayCalDay) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDayIndex by remember { mutableIntStateOf(todayIso) }

    val selectedDayBlocks = remember(selectedDayIndex) {
        SoulSchedule.getScheduleForDay(selectedDayIndex + 1)
    }

    val selectedShiftType = remember(selectedDayIndex) {
        SoulSchedule.getShiftTypeForDay(selectedDayIndex + 1)
    }

    val currentBlock by viewModel.currentBlock.collectAsStateWithLifecycle()

    // Bottom sheet state for block details
    var selectedBlock by remember { mutableStateOf<ScheduleBlock?>(null) }
    val sheetState = rememberModalBottomSheetState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoulNavy)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ─── Header ───────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoulDarkSurface)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "📅 Timetable",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoulTextPrimary
                )
                Text(
                    text = "${selectedShiftType.emoji} ${selectedShiftType.displayName}",
                    fontSize = 13.sp,
                    color = when (selectedShiftType) {
                        ShiftType.AM_SHIFT -> SoulAccentBlue
                        ShiftType.PM_SHIFT -> PrepText
                        ShiftType.OFF -> FreeText
                    }
                )

                Spacer(Modifier.height(12.dp))

                // Day tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    days.forEachIndexed { idx, day ->
                        val isToday = idx == todayIso
                        val isSelected = idx == selectedDayIndex
                        val shiftForDay = SoulSchedule.getShiftTypeForDay(idx + 1)

                        val dotColor = when (shiftForDay) {
                            ShiftType.AM_SHIFT -> SoulAccentBlue
                            ShiftType.PM_SHIFT -> PrepText
                            ShiftType.OFF -> FreeText
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isSelected -> SoulAccentGreen.copy(alpha = 0.15f)
                                        isToday -> SoulCardSurface
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else if (isToday) 1.dp else 0.dp,
                                    color = when {
                                        isSelected -> SoulAccentGreen
                                        isToday -> SoulDivider
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedDayIndex = idx }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) SoulAccentGreen else SoulTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(dotColor.copy(alpha = if (isSelected) 1f else 0.4f))
                            )
                        }
                    }
                }
            }

            // ─── Schedule List ─────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                selectedDayBlocks.forEach { block ->
                    val isActive = (selectedDayIndex == todayIso) && (currentBlock == block)
                    ScheduleBlockCard(
                        block = block,
                        isActive = isActive,
                        onClick = { selectedBlock = block }
                    )
                }

                // Legend
                Spacer(Modifier.height(8.dp))
                TimetableLegend()
                Spacer(Modifier.height(80.dp))
            }
        }

        // ─── Bottom Sheet for Block Details ───────────────────────────────────
        selectedBlock?.let { block ->
            ModalBottomSheet(
                onDismissRequest = { selectedBlock = null },
                sheetState = sheetState,
                containerColor = SoulDarkSurface
            ) {
                BlockDetailSheet(block = block)
            }
        }
    }
}

@Composable
private fun ScheduleBlockCard(
    block: ScheduleBlock,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val accentColor = categoryAccentColor(block.category)
    val bgColor = if (isActive) categoryBgColor(block.category) else SoulCardSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(
                if (isActive) Modifier.border(1.5.dp, accentColor.copy(0.6f), RoundedCornerShape(12.dp))
                else Modifier.border(1.dp, SoulDivider, RoundedCornerShape(12.dp))
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left color stripe
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accentColor)
        )

        // Time
        Column(modifier = Modifier.width(52.dp)) {
            Text(
                text = block.startTimeStr,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) accentColor else SoulTextSecondary
            )
            Text(
                text = block.endTimeStr,
                fontSize = 10.sp,
                color = SoulTextSecondary.copy(alpha = 0.6f)
            )
        }

        // Content
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = block.category.emoji, fontSize = 15.sp)
                Text(
                    text = block.label,
                    fontSize = 13.sp,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isActive) accentColor else SoulTextPrimary,
                    maxLines = 1
                )
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(accentColor.copy(0.2f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text("NOW", fontSize = 9.sp, fontWeight = FontWeight.Black, color = accentColor)
                    }
                }
                if (block.isFlex) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(FlexText.copy(0.15f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text("FLEX", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = FlexText)
                    }
                }
            }
            if (block.waterNote.isNotEmpty() || block.suppNote.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (block.waterNote.isNotEmpty()) {
                        Text(block.waterNote, fontSize = 10.sp, color = WaterBlue.copy(0.9f))
                    }
                    if (block.suppNote.isNotEmpty()) {
                        Text(block.suppNote, fontSize = 10.sp, color = SupplementRed.copy(0.9f))
                    }
                }
            }
        }

        // Arrow indicator
        Text("›", fontSize = 18.sp, color = SoulTextSecondary.copy(0.4f))
    }
}

@Composable
private fun BlockDetailSheet(block: ScheduleBlock) {
    val accentColor = categoryAccentColor(block.category)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Category chip + label
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = block.category.emoji, fontSize = 32.sp)
            Column {
                CategoryChip(block.category)
                Spacer(Modifier.height(4.dp))
                Text(block.label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SoulTextPrimary)
            }
        }

        // Time range
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SoulCardSurface)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Start", fontSize = 11.sp, color = SoulTextSecondary)
                Text(block.startTimeStr, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = accentColor)
            }
            Text("→", fontSize = 20.sp, color = SoulTextSecondary)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("End", fontSize = 11.sp, color = SoulTextSecondary)
                Text(block.endTimeStr, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = accentColor)
            }
        }

        // Water & Supplement notes
        if (block.waterNote.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(WaterBlue.copy(0.08f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💧", fontSize = 20.sp)
                Column {
                    Text("Hydration Note", fontSize = 11.sp, color = WaterBlue.copy(0.7f))
                    Text(block.waterNote, fontSize = 14.sp, color = WaterBlue, fontWeight = FontWeight.Medium)
                }
            }
        }

        if (block.suppNote.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SupplementRed.copy(0.08f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💊", fontSize = 20.sp)
                Column {
                    Text("Supplement", fontSize = 11.sp, color = SupplementRed.copy(0.7f))
                    Text(block.suppNote, fontSize = 14.sp, color = SupplementRed, fontWeight = FontWeight.Medium)
                }
            }
        }

        if (block.isFlex) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(FlexBackgroundDark)
                    .padding(12.dp)
            ) {
                Text(
                    text = "🔄 FLEX Slot: This slot has two options depending on your work load. Refer to the FLEX guidance in your timetable.",
                    fontSize = 13.sp,
                    color = FlexText,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun TimetableLegend() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SoulCardSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("Legend", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SoulTextSecondary)
        ScheduleCategory.entries.forEach { cat ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(categoryAccentColor(cat))
                )
                Text("${cat.emoji} ${cat.displayName}", fontSize = 12.sp, color = SoulTextSecondary)
            }
        }
    }
}
