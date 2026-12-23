package com.example.mywatertracker

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class StatsTest {
    private val now = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 22, 15, 0, 0)
    }.timeInMillis

    private fun at(daysAgo: Int, hour: Int = 9, cups: Int) = Accnt(
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -daysAgo)
            set(Calendar.HOUR_OF_DAY, hour)
        }.timeInMillis, cups, null
    )

    @Test fun lastDaysSumsPerDayAndFillsGaps() {
        val days = Stats.lastDays(listOf(at(0, 8, 2), at(0, 12, 3), at(2, 9, 4)), 7, now)
        assertEquals(7, days.size)
        assertEquals(5, days.last().ml)
        assertEquals(4, days[4].ml)
        assertEquals(0, days[5].ml)
    }

    @Test fun bestDay() {
        assertEquals(6, Stats.bestDay(listOf(at(0, 8, 2), at(0, 9, 4), at(1, 9, 5))))
        assertEquals(0, Stats.bestDay(emptyList()))
    }

    @Test fun streakCountsConsecutiveDaysMeetingGoal() {
        val e = listOf(at(0, 9, 8), at(1, 9, 8), at(2, 9, 9), at(4, 9, 8))
        assertEquals(3, Stats.streak(e, 8, now))
    }

    @Test fun unfinishedTodayDoesNotBreakStreak() {
        val e = listOf(at(0, 9, 2), at(1, 9, 8), at(2, 9, 8))
        assertEquals(2, Stats.streak(e, 8, now))
    }

    @Test fun noStreakWhenYesterdayMissed() {
        assertEquals(0, Stats.streak(listOf(at(0, 9, 2), at(2, 9, 8)), 8, now))
    }
}
