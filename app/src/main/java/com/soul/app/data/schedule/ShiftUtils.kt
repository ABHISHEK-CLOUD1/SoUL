package com.soul.app.data.schedule

import com.soul.app.data.model.ScheduleBlock
import com.soul.app.data.model.ShiftType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Utility functions for shift & schedule resolution.
 */
object ShiftUtils {

    /**
     * Returns the ShiftType for a given ISO day-of-week (1=Monday … 7=Sunday).
     */
    fun getShiftTypeForDay(dayOfWeek: Int): ShiftType = when (dayOfWeek) {
        1, 2 -> ShiftType.AM_SHIFT
        3, 4, 5 -> ShiftType.PM_SHIFT
        6, 7 -> ShiftType.OFF
        else -> ShiftType.AM_SHIFT
    }

    /**
     * Returns the ShiftType for today.
     */
    fun getTodayShiftType(): ShiftType {
        val dow = LocalDate.now().dayOfWeek.value // 1=Mon … 7=Sun
        return getShiftTypeForDay(dow)
    }

    /**
     * Returns the full schedule for today.
     */
    fun getTodaySchedule(): List<ScheduleBlock> {
        val dow = LocalDate.now().dayOfWeek.value
        return SoulSchedule.getScheduleForDay(dow)
    }

    /**
     * Returns the currently active ScheduleBlock based on current wall-clock time.
     * Handles overnight blocks (e.g. SLEEP 23:00 → 06:00) by checking wrap-around.
     */
    fun getCurrentBlock(schedule: List<ScheduleBlock>): ScheduleBlock? {
        val now = LocalTime.now()
        val nowMin = now.hour * 60 + now.minute

        return schedule.firstOrNull { block ->
            val start = block.startTotalMin
            val end   = block.endTotalMin

            if (end <= start) {
                // Overnight: start → midnight → end
                nowMin >= start || nowMin < end
            } else {
                nowMin in start until end
            }
        }
    }

    /**
     * Returns the next ScheduleBlock after the current one.
     */
    fun getNextBlock(schedule: List<ScheduleBlock>): ScheduleBlock? {
        val current = getCurrentBlock(schedule) ?: return schedule.firstOrNull()
        val idx = schedule.indexOf(current)
        return if (idx >= 0 && idx + 1 < schedule.size) schedule[idx + 1] else schedule.firstOrNull()
    }

    /**
     * Returns minutes until the start of the given block from now.
     */
    fun minutesUntilBlock(block: ScheduleBlock): Long {
        val now = LocalTime.now()
        val nowMin = now.hour * 60 + now.minute
        val blockMin = block.startTotalMin
        return if (blockMin >= nowMin) {
            (blockMin - nowMin).toLong()
        } else {
            (24 * 60 - nowMin + blockMin).toLong()
        }
    }

    /**
     * Returns a human-readable day-of-week label for a given ISO day number (1–7).
     */
    fun dayLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> "???"
    }

    /**
     * Returns the ISO day-of-week for today (1=Monday … 7=Sunday).
     */
    fun todayDayOfWeek(): Int = LocalDate.now().dayOfWeek.value
}
