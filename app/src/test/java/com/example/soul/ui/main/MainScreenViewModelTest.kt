package com.soul.app.schedule

import com.soul.app.data.model.ShiftType
import com.soul.app.data.schedule.ShiftUtils
import com.soul.app.data.schedule.SoulSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoulScheduleTest {
    @Test
    fun shiftPattern_matchesPlannedWeek() {
        assertEquals(ShiftType.AM_SHIFT, ShiftUtils.getShiftTypeForDay(1))
        assertEquals(ShiftType.AM_SHIFT, ShiftUtils.getShiftTypeForDay(2))
        assertEquals(ShiftType.PM_SHIFT, ShiftUtils.getShiftTypeForDay(3))
        assertEquals(ShiftType.PM_SHIFT, ShiftUtils.getShiftTypeForDay(4))
        assertEquals(ShiftType.PM_SHIFT, ShiftUtils.getShiftTypeForDay(5))
        assertEquals(ShiftType.OFF, ShiftUtils.getShiftTypeForDay(6))
        assertEquals(ShiftType.OFF, ShiftUtils.getShiftTypeForDay(7))
    }

    @Test
    fun weeklySchedule_hasBlocksForEveryDay() {
        (1..7).forEach { day ->
            assertTrue(SoulSchedule.getScheduleForDay(day).isNotEmpty())
        }
    }
}
