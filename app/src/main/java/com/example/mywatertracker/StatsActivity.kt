package com.example.mywatertracker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mywatertracker.databinding.ActivityStatsBinding
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

class StatsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStatsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationOnClickListener { finish() }

        lifecycleScope.launch {
            (application as WaterApplication).db.accountDao().getAll().collect { list ->
                show(list.map { Accnt(it.timestamp, it.amountMl, it.containerName) })
            }
        }
    }

    private fun show(entries: List<Accnt>) {
        val now = System.currentTimeMillis()
        val goal = GoalStore.getMl(this)
        val two = Stats.lastDays(entries, 14, now)
        val previous = two.take(7).sumOf { it.ml }
        val week = two.takeLast(7)
        val thisWeek = week.sumOf { it.ml }

        binding.chart.setData(week, goal)

        binding.statAverage.statValue.text = Volume.formatOz(thisWeek / 7)
        binding.statAverage.statLabel.text = "Daily average"
        binding.statBest.statValue.text = Volume.formatOz(Stats.bestDay(entries))
        binding.statBest.statLabel.text = "Best day"
        val streak = Stats.streak(entries, goal, now)
        binding.statStreak.statValue.text = streak.toString()
        binding.statStreak.statLabel.text = "Day streak"

        binding.trendText.text = when {
            entries.isEmpty() -> "Log some water and your trends will show up here."
            previous == 0 && thisWeek == 0 -> "Nothing logged in the last two weeks."
            previous == 0 -> "You've logged ${Volume.formatOz(thisWeek)} this week. Nice start!"
            else -> {
                val pct = ((thisWeek - previous) * 100.0 / previous).roundToInt()
                when {
                    pct > 0 -> "Up $pct% compared with the previous 7 days (${Volume.formatOz(thisWeek)} vs ${Volume.formatOz(previous)})."
                    pct < 0 -> "Down ${abs(pct)}% compared with the previous 7 days (${Volume.formatOz(thisWeek)} vs ${Volume.formatOz(previous)})."
                    else -> "Same as the previous 7 days (${Volume.formatOz(thisWeek)})."
                }
            }
        }
    }
}
