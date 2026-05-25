package com.example.soul.data.schedule

import com.example.soul.data.model.ScheduleBlock
import com.example.soul.data.model.ScheduleCategory
import com.example.soul.data.model.ScheduleCategory.*
import com.example.soul.data.model.ShiftType

/**
 * Hardcoded 24x7 master timetable for the Soul user.
 * Derived from the HTML timetable: Mon/Tue = AM_SHIFT, Wed-Fri = PM_SHIFT, Sat/Sun = OFF
 */
object SoulSchedule {

    // ─── AM Shift Schedule (Monday & Tuesday) ──────────────────────────────────
    private val amShiftBlocks: List<ScheduleBlock> = listOf(
        ScheduleBlock(0, 0, 6, 0, SLEEP, "Sleep", waterNote = ""),
        ScheduleBlock(6, 0, 6, 40, PREP, "Wake Up & Bathe", waterNote = "💧 500ml Flush"),
        ScheduleBlock(6, 40, 7, 0, COMMUTE, "Commute to Office"),
        ScheduleBlock(7, 0, 9, 0, WORK, "Work Shift Start", waterNote = "💧 Sip 500ml"),
        ScheduleBlock(9, 0, 9, 30, MEAL, "Breakfast at Desk",
            waterNote = "", suppNote = "💊 Multivitamin"),
        ScheduleBlock(9, 30, 14, 15, WORK, "Work", waterNote = "💧 Sip 1L – 1.5L"),
        ScheduleBlock(14, 15, 15, 0, MEAL, "Light Meal (Poha/Curd/Snacks)"),
        ScheduleBlock(15, 0, 16, 0, WORK, "Work"),
        ScheduleBlock(16, 0, 17, 0, COMMUTE, "Commute Home"),
        ScheduleBlock(17, 0, 18, 0, FREE, "Learning Window 2 (IT Certs / AI Tools)",
            waterNote = "💧 500ml"),
        ScheduleBlock(18, 0, 18, 15, GYM, "Gym – Slot Start"),
        ScheduleBlock(18, 15, 19, 30, GYM, "Gym Session", waterNote = "💧 Sip 750ml"),
        ScheduleBlock(19, 30, 20, 0, PREP, "Post-Gym Shower", suppNote = "🥤 Whey Protein"),
        ScheduleBlock(20, 0, 21, 0, MEAL, "Dinner at Mess + 4 Eggs"),
        ScheduleBlock(21, 0, 22, 0, FREE, "Wind Down / Personal Projects"),
        ScheduleBlock(22, 0, 23, 0, PREP, "Prepare for Sleep", waterNote = "💧 500ml Buffer"),
        ScheduleBlock(23, 0, 24, 0, SLEEP, "Sleep")
    )

    // ─── PM Shift Schedule (Wednesday, Thursday, Friday) ───────────────────────
    private val pmShiftBlocks: List<ScheduleBlock> = listOf(
        ScheduleBlock(0, 0, 3, 0, WORK, "Work Shift (Desk)", waterNote = "💧 Sip 1.5L – 2L"),
        ScheduleBlock(3, 0, 4, 0, PREP, "Wind Down / Prepare for Sleep"),
        ScheduleBlock(4, 0, 13, 0, SLEEP, "Sleep"),
        ScheduleBlock(13, 0, 13, 30, PREP, "Wake Up / Bathroom", waterNote = "💧 500ml Flush"),
        ScheduleBlock(13, 30, 14, 15, PREP, "Cook Breakfast"),
        ScheduleBlock(14, 15, 15, 0, MEAL, "Heavy Breakfast",
            waterNote = "", suppNote = "💊 Multivitamin"),
        ScheduleBlock(15, 0, 16, 45, FREE, "Learning Window 1 (IT Certs / AI Tools)",
            waterNote = "💧 Sip 1L"),
        ScheduleBlock(16, 45, 17, 0, PREP, "Bathe"),
        ScheduleBlock(17, 0, 17, 30, PREP, "Work Call Preparation"),
        ScheduleBlock(17, 30, 18, 15, WORK, "Work Call (5:30–6:15 PM)"),
        ScheduleBlock(18, 15, 19, 30, FLEX, "FLEX: Gym or Commute / Work Start",
            waterNote = "💧 Sip 750ml", isFlex = true),
        ScheduleBlock(19, 30, 20, 0, PREP, "Post-Gym Shower (FLEX)",
            suppNote = "🥤 Whey Protein (FLEX)", isFlex = true),
        ScheduleBlock(20, 0, 21, 0, MEAL, "Dinner at Desk (8:45 PM – FLEX)", isFlex = true),
        ScheduleBlock(21, 0, 22, 0, WORK, "Work", suppNote = "🥤 Whey Protein (FLEX)"),
        ScheduleBlock(22, 0, 24, 0, WORK, "Work Shift (Desk)", waterNote = "💧 Sip 1.5L – 2L")
    )

    // ─── Off Day Schedule (Saturday & Sunday) ──────────────────────────────────
    private val offDayBlocks: List<ScheduleBlock> = listOf(
        ScheduleBlock(0, 0, 3, 0, FREE, "Free Time / Prepare for Week"),
        ScheduleBlock(3, 0, 4, 0, FREE, "Free Time / Relax"),
        ScheduleBlock(4, 0, 13, 0, SLEEP, "Sleep (9 hrs)"),
        ScheduleBlock(13, 0, 13, 30, PREP, "Wake Up / Bathroom", waterNote = "💧 500ml Flush"),
        ScheduleBlock(13, 30, 14, 15, PREP, "Prep Breakfast (Weekend)"),
        ScheduleBlock(14, 15, 15, 0, MEAL, "Heavy Breakfast",
            waterNote = "", suppNote = "💊 Multivitamin"),
        ScheduleBlock(15, 0, 18, 0, FREE, "Project Window 1 (Educational App)",
            waterNote = "💧 Sip 1L"),
        ScheduleBlock(18, 0, 18, 15, GYM, "Gym – Slot Start (FLEX)", isFlex = true),
        ScheduleBlock(18, 15, 19, 30, GYM, "Gym Session (FLEX)",
            waterNote = "💧 Sip 750ml", isFlex = true),
        ScheduleBlock(19, 30, 20, 0, PREP, "Post-Gym Shower", suppNote = "🥤 Whey Protein"),
        ScheduleBlock(20, 0, 21, 0, MEAL, "Dinner (Heavy – FLEX)", isFlex = true),
        ScheduleBlock(21, 0, 23, 0, FREE, "Project Window 2 / Social"),
        ScheduleBlock(23, 0, 24, 0, FREE, "Free Time / Relax / Prepare for Week")
    )

    /**
     * Returns the schedule blocks for a given day of week.
     * @param dayOfWeek 1=Monday, 2=Tuesday, ..., 7=Sunday
     */
    fun getScheduleForDay(dayOfWeek: Int): List<ScheduleBlock> = when (dayOfWeek) {
        1, 2 -> amShiftBlocks  // Monday, Tuesday
        3, 4, 5 -> pmShiftBlocks  // Wednesday, Thursday, Friday
        6, 7 -> offDayBlocks  // Saturday, Sunday
        else -> amShiftBlocks
    }

    fun getShiftTypeForDay(dayOfWeek: Int): ShiftType = when (dayOfWeek) {
        1, 2 -> ShiftType.AM_SHIFT
        3, 4, 5 -> ShiftType.PM_SHIFT
        6, 7 -> ShiftType.OFF
        else -> ShiftType.AM_SHIFT
    }
}
