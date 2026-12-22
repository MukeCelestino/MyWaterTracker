package com.example.mywatertracker

import java.util.Calendar

data class DayTotal(val dayStart: Long, val cups: Int)

/** Pure helpers for the Trends screen. */
object Stats {
    fun startOfDay(timestamp: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun dayStartMinus(now: Long, daysAgo: Int): Long = Calendar.getInstance().apply {
        timeInMillis = startOfDay(now)
        add(Calendar.DAY_OF_YEAR, -daysAgo)
    }.timeInMillis

    private fun totalsByDay(entries: List<Accnt>): Map<Long, Int> =
        entries.groupBy { startOfDay(it.timestamp) }.mapValues { (_, v) -> v.sumOf { it.amountDrank } }

    /** The last [days] days ending today, oldest first. Days with no entries have 0 cups. */
    fun lastDays(entries: List<Accnt>, days: Int, now: Long): List<DayTotal> {
        val totals = totalsByDay(entries)
        return (days - 1 downTo 0).map { ago ->
            val start = dayStartMinus(now, ago)
            DayTotal(start, totals[start] ?: 0)
        }
    }

    fun bestDay(entries: List<Accnt>): Int = totalsByDay(entries).values.maxOrNull() ?: 0

    /**
     * Consecutive days that met [goal]. If today isn't met yet it doesn't break the streak
     * (the day is still in progress); the count then ends yesterday.
     */
    fun streak(entries: List<Accnt>, goal: Int, now: Long): Int {
        if (goal <= 0) return 0
        val totals = totalsByDay(entries)
        var ago = if ((totals[dayStartMinus(now, 0)] ?: 0) >= goal) 0 else 1
        var count = 0
        while ((totals[dayStartMinus(now, ago)] ?: 0) >= goal) {
            count++
            ago++
        }
        return count
    }
}
