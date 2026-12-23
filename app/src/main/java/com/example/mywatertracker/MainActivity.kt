package com.example.mywatertracker

import android.accounts.Account
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import android.text.InputType
import androidx.appcompat.app.AlertDialog
import java.util.Calendar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mywatertracker.databinding.ActivityMainBinding

import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch

private const val TAG = "MainActivity/"

class MainActivity : AppCompatActivity() {
    private val accounts = mutableListOf<Accnt>()
    private lateinit var accountsRecyclerView: RecyclerView
    private lateinit var binding: ActivityMainBinding
    private var goalMl: Int
        get() = GoalStore.getMl(this)
        set(value) = GoalStore.setMl(this, value)
    private var todayMl = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        accountsRecyclerView = findViewById(R.id.records)
        val articleAdapter = AccountAdapter(this, accounts)

        binding.toolbar.inflateMenu(R.menu.menu_main)
        updateUnitItem()
        binding.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_trends -> {
                    startActivity(Intent(this, StatsActivity::class.java)); true
                }
                R.id.action_unit -> {
                    Volume.toggleUnit(this)
                    updateUnitItem()
                    updateSummary()
                    articleAdapter.notifyDataSetChanged()
                    true
                }
                R.id.action_containers -> {
                    startActivity(Intent(this, ContainersActivity::class.java)); true
                }
                else -> false
            }
        }

        val record = binding.record
        record.setOnClickListener{
            val intent = Intent(this@MainActivity, RecordsActivity::class.java)
                startActivity(intent)
        }

        accountsRecyclerView.adapter = articleAdapter
        accountsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.summary.setOnClickListener { showGoalDialog() }
        updateSummary()

        lifecycleScope.launch {
            (application as WaterApplication).db.accountDao().getAll().collect { databaseList ->
                databaseList.map { entity ->
                    Accnt(
                        entity.timestamp,
                        entity.amountMl,
                        entity.containerName
                    )
                }.also { mappedList ->
                    accounts.clear()
                    accounts.addAll(mappedList)
                    binding.emptyState.visibility = if (mappedList.isEmpty()) View.VISIBLE else View.GONE
                    todayMl = mappedList.filter { it.timestamp >= startOfToday() }
                        .sumOf { it.amountMl }
                    updateSummary()
                    articleAdapter.notifyDataSetChanged()
                }
            }
        }

    }

    private fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun updateSummary() {
        val goal = goalMl
        binding.todayTotal.text = "${Volume.number(todayMl)} / ${Volume.format(goal)}"
        binding.goalEquivalents.text = "Goal: ${Volume.allUnits(goal)}"
        binding.goalProgress.setProgressCompat((todayMl * 100 / goal).coerceAtMost(100), true)
        binding.goalHint.text =
            if (todayMl >= goal) "Goal reached!" else "Tap to change your daily goal"
    }

    /** The toolbar button shows the unit in use; tapping it switches to the other one. */
    private fun updateUnitItem() {
        binding.toolbar.menu.findItem(R.id.action_unit)?.title = Volume.unit.label
    }

    override fun onResume() {
        super.onResume()
        updateSummary()
    }

    private fun showGoalDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(Volume.number(goalMl))
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Daily goal (${Volume.unit.label})")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val value = input.text.toString().toDoubleOrNull()
                if (value != null && value > 0) {
                    goalMl = Volume.toMl(value)
                    updateSummary()
                } else {
                    Toast.makeText(this, "Enter a number above 0", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

}
