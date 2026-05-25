package com.soul.app.data.schedule

import com.soul.app.data.model.ScheduleBlock
import com.soul.app.data.model.ScheduleCategory.*

/**
 * Hardcoded weekly schedule for Soul.
 * All 7 days with complete time-blocks, labels, water notes, supplement notes.
 */
object SoulSchedule {

    // ─── MON & TUE — AM_SHIFT ─────────────────────────────────────────────────

    private val amShiftBlocks: List<ScheduleBlock> = listOf(
        ScheduleBlock(23, 0, 6, 0,  SLEEP,   "Sleep",                         waterNote = ""),
        ScheduleBlock(6,  0, 6, 40, PREP,    "Wake Up / Bathe",               waterNote = "💧 500ml Flush"),
        ScheduleBlock(6,  40,7, 0,  COMMUTE, "Commute to Work",               waterNote = ""),
        ScheduleBlock(7,  0, 9, 0,  WORK,    "Work Session",                  waterNote = "💧 Sip 500ml"),
        ScheduleBlock(9,  0, 9, 30, MEAL,    "Breakfast",                     waterNote = "", suppNote = "💊 MULTIVITAMIN"),
        ScheduleBlock(9,  30,14,15, WORK,    "Work Session",                  waterNote = "💧 Sip 1L–1.5L"),
        ScheduleBlock(14, 15,15, 0, MEAL,    "Light Meal – Poha/Curd/Snacks", waterNote = ""),
        ScheduleBlock(15, 0, 16, 0, WORK,    "Work Session",                  waterNote = "💧 Sip 500ml"),
        ScheduleBlock(16, 0, 17, 0, COMMUTE, "Commute Home",                  waterNote = ""),
        ScheduleBlock(17, 0, 18, 0, FREE,    "Learning Window – IT Certs/AI Tools", waterNote = "💧 500ml"),
        ScheduleBlock(18, 0, 19, 30, GYM,   "Gym Session",                   waterNote = "💧 Sip 750ml"),
        ScheduleBlock(19, 30,20, 0, PREP,    "Shower",                        waterNote = "", suppNote = "🥤 WHEY PROTEIN"),
        ScheduleBlock(20, 0, 21, 0, MEAL,    "Dinner – Mess + 4 Eggs",        waterNote = ""),
        ScheduleBlock(21, 0, 22, 0, FREE,    "Wind Down / Personal Projects", waterNote = ""),
        ScheduleBlock(22, 0, 23, 0, PREP,    "Prepare for Sleep",             waterNote = "💧 500ml Buffer")
    )

    // ─── WED / THU / FRI — PM_SHIFT ───────────────────────────────────────────

    private val pmShiftBlocks: List<ScheduleBlock> = listOf(
        ScheduleBlock(3,  0,  4,  0,  PREP,    "Wind Down / Prepare for Sleep",    waterNote = ""),
        ScheduleBlock(4,  0,  13, 0,  SLEEP,   "Sleep",                            waterNote = ""),
        ScheduleBlock(13, 0,  13, 30, PREP,    "Wake Up / Bathroom",               waterNote = "💧 500ml Flush"),
        ScheduleBlock(13, 30, 14, 15, PREP,    "Cook Breakfast",                   waterNote = ""),
        ScheduleBlock(14, 15, 15, 0,  MEAL,    "Heavy Breakfast",                  waterNote = "", suppNote = "💊 MULTIVITAMIN"),
        ScheduleBlock(15, 0,  16, 45, FREE,    "Learning Window",                  waterNote = "💧 Sip 1L"),
        ScheduleBlock(16, 45, 17, 0,  PREP,    "Bathe",                            waterNote = ""),
        ScheduleBlock(17, 0,  17, 30, PREP,    "Work Call Prep",                   waterNote = ""),
        ScheduleBlock(17, 30, 18, 15, WORK,    "Work Call (5:30–6:15 PM)",         waterNote = ""),
        ScheduleBlock(18, 15, 19, 0,  FLEX,    "FLEX – Gym or Work Start",         waterNote = "", isFlex = true),
        ScheduleBlock(19, 0,  20, 0,  GYM,     "FLEX Gym Session",                 waterNote = "💧 Sip 750ml", isFlex = true),
        ScheduleBlock(20, 0,  21, 0,  WORK,    "Work + Dinner at 8:45 PM (FLEX)",  waterNote = "", isFlex = true),
        ScheduleBlock(21, 0,  22, 0,  WORK,    "Work Session",                     waterNote = "", suppNote = "🥤 WHEY PROTEIN (FLEX)", isFlex = true),
        ScheduleBlock(22, 0,  3,  0,  WORK,    "Work Session – Shift Ends 3:00 AM", waterNote = "💧 Sip 1.5L–2L")
    )

    // ─── SAT & SUN — OFF ──────────────────────────────────────────────────────

    private val offBlocks: List<ScheduleBlock> = listOf(
        ScheduleBlock(3,  0,  4,  0,  FREE,    "Free Time / Relax",                waterNote = ""),
        ScheduleBlock(4,  0,  13, 0,  SLEEP,   "Sleep",                            waterNote = ""),
        ScheduleBlock(13, 0,  13, 30, PREP,    "Wake Up",                          waterNote = "💧 500ml Flush"),
        ScheduleBlock(13, 30, 14, 15, PREP,    "Prep Breakfast",                   waterNote = ""),
        ScheduleBlock(14, 15, 15, 0,  MEAL,    "Heavy Breakfast",                  waterNote = "", suppNote = "💊 MULTIVITAMIN"),
        ScheduleBlock(15, 0,  18, 0,  FREE,    "Project Window 1 – Educational App", waterNote = "💧 Sip 1L"),
        ScheduleBlock(18, 0,  19, 30, GYM,     "Gym (FLEX)",                       waterNote = "💧 Sip 750ml", isFlex = true),
        ScheduleBlock(19, 30, 20, 0,  PREP,    "Shower",                           waterNote = "", suppNote = "🥤 WHEY PROTEIN"),
        ScheduleBlock(20, 0,  21, 0,  MEAL,    "Dinner (Heavy – FLEX)",            waterNote = "", isFlex = true),
        ScheduleBlock(21, 0,  23, 0,  FREE,    "Project Window 2 / Social",        waterNote = ""),
        ScheduleBlock(23, 0,  3,  0,  FREE,    "Free Time / Relax / Prepare for Week", waterNote = "")
    )

    /**
     * Returns schedule blocks for a given ISO day-of-week:
     * 1 = Monday … 7 = Sunday
     */
    fun getScheduleForDay(dayOfWeek: Int): List<ScheduleBlock> = when (dayOfWeek) {
        1, 2 -> amShiftBlocks   // Mon, Tue
        3, 4, 5 -> pmShiftBlocks // Wed, Thu, Fri
        6, 7 -> offBlocks        // Sat, Sun
        else -> amShiftBlocks
    }

    fun getAllBlocks(): Map<String, List<ScheduleBlock>> = mapOf(
        "Monday"    to amShiftBlocks,
        "Tuesday"   to amShiftBlocks,
        "Wednesday" to pmShiftBlocks,
        "Thursday"  to pmShiftBlocks,
        "Friday"    to pmShiftBlocks,
        "Saturday"  to offBlocks,
        "Sunday"    to offBlocks
    )
}
