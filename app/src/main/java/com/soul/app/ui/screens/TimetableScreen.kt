package com.soul.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soul.app.data.model.ScheduleBlock
import com.soul.app.data.model.ScheduleCategory
import com.soul.app.data.schedule.ShiftUtils
import com.soul.app.data.schedule.SoulSchedule
import com.soul.app.ui.components.*
import com.soul.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen() {
    val todayDow = ShiftUtils.todayDayOfWeek()  // 1=Mon … 7=Sun

    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by remember { mutableIntStateOf(todayDow - 1) } // 0-indexed

    var selectedBlock by remember { mutableStateOf<ScheduleBlock?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }

    val schedule = SoulSchedule.getScheduleForDay(selectedDay + 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundNavy)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(SurfaceDark, BackgroundNavy))
                )
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column {
                Text(
                    text  = "📅 Timetable",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground
                )
                Text(
                    text  = ShiftUtils.getShiftTypeForDay(selectedDay + 1).displayName(),
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentGreen
                )
            }
        }

        // ── Day Tabs ──────────────────────────────────────────────────────────
        ScrollableTabRow(
            selectedTabIndex = selectedDay,
            containerColor   = SurfaceDark,
            contentColor     = AccentGreen,
            edgePadding      = 8.dp,
            indicator        = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedDay]),
                    color    = AccentGreen
                )
            }
        ) {
            days.forEachIndexed { index, day ->
                val isToday = index == (todayDow - 1)
                Tab(
                    selected = selectedDay == index,
                    onClick  = { selectedDay = index },
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text  = day,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selectedDay == index) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                selectedDay == index -> AccentGreen
                                isToday             -> AccentGreen.copy(alpha = 0.6f)
                                else                -> SubtleGray
                            }
                        )
                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(AccentGreen)
                            )
                        }
                    }
                }
            }
        }

        // ── Schedule Blocks ───────────────────────────────────────────────────
        LazyColumn(
            modifier            = Modifier.fillMaxSize(),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                // Legend
                Row(
                    modifier            = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment   = Alignment.CenterVertically
                ) {
                    Text(
                        text  = "Tap a block for details",
                        style = MaterialTheme.typography.labelSmall,
                        color = SubtleGray
                    )
                }
            }

            items(schedule) { block ->
                TimetableBlockRow(
                    block   = block,
                    onClick = {
                        selectedBlock = block
                        showSheet     = true
                    }
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // ── Block Detail Bottom Sheet ──────────────────────────────────────────────
    if (showSheet && selectedBlock != null) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState       = sheetState,
            containerColor   = SurfaceVariant,
            contentColor     = OnBackground
        ) {
            BlockDetailSheet(block = selectedBlock!!, onDismiss = { showSheet = false })
        }
    }
}

// ─── Timetable Block Row ──────────────────────────────────────────────────────

@Composable
private fun TimetableBlockRow(
    block:   ScheduleBlock,
    onClick: () -> Unit
) {
    val bg     = categoryBgColor(block.category)
    val accent = categoryTextColor(block.category)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceDark)
            .border(1.dp, OutlineColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Color bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(bg)
        )

        Spacer(Modifier.width(12.dp))

        // Time range
        Column(
            modifier            = Modifier.width(64.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text  = block.startTimeLabel(),
                style = MaterialTheme.typography.labelMedium,
                color = OnSurface,
                fontWeight = FontWeight.Medium
            )
            Text(
                text  = block.endTimeLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = SubtleGray
            )
            Text(
                text  = "${block.durationMinutes()}m",
                style = MaterialTheme.typography.labelSmall,
                color = SubtleGray.copy(alpha = 0.7f)
            )
        }

        // Category chip + label
        Column(modifier = Modifier.weight(1f)) {
            CategoryChip(
                category = block.category,
                label    = block.category.name
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text  = "${categoryEmoji(block.category)} ${block.label}",
                style = MaterialTheme.typography.bodySmall,
                color = OnBackground,
                fontWeight = FontWeight.Medium
            )
        }

        // Icons
        Column(horizontalAlignment = Alignment.End) {
            if (block.waterNote.isNotEmpty()) {
                Text("💧", fontSize = 14.sp)
            }
            if (block.suppNote.isNotEmpty()) {
                Text("💊", fontSize = 14.sp)
            }
            if (block.isFlex) {
                Text("⚡", fontSize = 14.sp)
            }
        }
    }
}

// ─── Block Detail Sheet ───────────────────────────────────────────────────────

@Composable
private fun BlockDetailSheet(block: ScheduleBlock, onDismiss: () -> Unit) {
    val bg     = categoryBgColor(block.category)
    val accent = categoryTextColor(block.category)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        // Category header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(categoryEmoji(block.category), fontSize = 36.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                CategoryChip(category = block.category, label = block.category.name)
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = block.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = OutlineColor)
        Spacer(Modifier.height(16.dp))

        // Details
        DetailRow("⏰ Time",    "${block.startTimeLabel()} – ${block.endTimeLabel()}")
        DetailRow("⌛ Duration", "${block.durationMinutes()} minutes")
        if (block.waterNote.isNotEmpty()) DetailRow("💧 Water",  block.waterNote)
        if (block.suppNote.isNotEmpty())  DetailRow("💊 Supp",   block.suppNote)
        if (block.isFlex)                 DetailRow("⚡ Flex",   "This block is flexible / optional")

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            shape  = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
        ) {
            Text("Got it", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = SubtleGray)
        Text(value, style = MaterialTheme.typography.bodySmall, color = OnBackground, fontWeight = FontWeight.Medium)
    }
}
