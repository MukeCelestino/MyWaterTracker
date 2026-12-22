package com.example.mywatertracker

import android.content.Context

object GoalStore {
    private const val PREFS = "water_prefs"
    private const val KEY_GOAL = "goal_cups"
    const val DEFAULT_GOAL = 8

    fun get(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_GOAL, DEFAULT_GOAL)

    fun set(context: Context, cups: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_GOAL, cups).apply()
    }
}
