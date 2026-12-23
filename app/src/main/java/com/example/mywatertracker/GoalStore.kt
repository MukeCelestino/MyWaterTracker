package com.example.mywatertracker

import android.content.Context

/** Daily goal, stored in millilitres. */
object GoalStore {
    private const val PREFS = "water_prefs"
    private const val KEY_GOAL_ML = "goal_ml"
    private const val KEY_OLD_GOAL_CUPS = "goal_cups"
    const val DEFAULT_GOAL_ML = 1893 // 64 fl oz

    fun getMl(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_GOAL_ML)) return prefs.getInt(KEY_GOAL_ML, DEFAULT_GOAL_ML)
        // Carry over a goal that was saved in cups by an older version.
        if (prefs.contains(KEY_OLD_GOAL_CUPS)) {
            return Volume.cupsToMl(prefs.getInt(KEY_OLD_GOAL_CUPS, 8))
        }
        return DEFAULT_GOAL_ML
    }

    fun setMl(context: Context, ml: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_GOAL_ML, ml).apply()
    }
}
