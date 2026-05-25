package com.example.soul.data.schedule

import com.example.soul.data.model.ScheduleBlock
import com.example.soul.data.model.ShiftType
import java.util.Calendar

object ShiftUtils {

    /** Returns the shift type for the given Calendar.DAY_OF_WEEK value (1=Sun, 2=Mon...7=Sat) */
    fun getShiftTypeForCalendarDay(calendarDay: Int): ShiftType {
        // Calendar: 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri, 7=Sat
        return when (calendarDay) {
            Calendar.MONDAY, Calendar.TUESDAY -> ShiftType.AM_SHIFT
            Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY -> ShiftType.PM_SHIFT
            Calendar.SATURDAY, Calendar.SUNDAY -> ShiftType.OFF
            else -> ShiftType.AM_SHIFT
        }
    }

    /** Returns today's day-of-week as 1=Mon ... 7=Sun (ISO 8601 style) */
    fun todayIsoDayOfWeek(): Int {
        val cal = Calendar.getInstance()
        val calDay = cal.get(Calendar.DAY_OF_WEEK)
        // Convert from Calendar (Sun=1) to ISO (Mon=1)
        return when (calDay) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun getTodayShiftType(): ShiftType {
        val cal = Calendar.getInstance()
        return getShiftTypeForCalendarDay(cal.get(Calendar.DAY_OF_WEEK))
    }

    fun getTodaySchedule(): List<ScheduleBlock> {
        return SoulSchedule.getScheduleForDay(todayIsoDayOfWeek())
    }

    fun getCurrentBlock(schedule: List<ScheduleBlock>): ScheduleBlock? {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val min = cal.get(Calendar.MINUTE)
        return schedule.find { it.isActiveAt(hour, min) }
    }

    fun getNextBlock(schedule: List<ScheduleBlock>): ScheduleBlock? {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val min = cal.get(Calendar.MINUTE)
        val nowMins = hour * 60 + min
        return schedule
            .filter { block ->
                val startMins = block.startHour * 60 + block.startMin
                startMins > nowMins
            }
            .minByOrNull { it.startHour * 60 + it.startMin }
    }

    fun minutesUntilBlock(block: ScheduleBlock): Long {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val min = cal.get(Calendar.MINUTE)
        val nowMins = hour * 60 + min
        val startMins = block.startHour * 60 + block.startMin
        return if (startMins >= nowMins) {
            (startMins - nowMins).toLong()
        } else {
            // Next day
            (24 * 60 - nowMins + startMins).toLong()
        }
    }

    fun getGreeting(): String {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 5 -> "Good night"
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            hour < 21 -> "Good evening"
            else -> "Good night"
        }
    }

    /** Returns today's date as "YYYY-MM-DD" string for log keys */
    fun todayDateString(): String {
        val cal = Calendar.getInstance()
        return "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }
}
