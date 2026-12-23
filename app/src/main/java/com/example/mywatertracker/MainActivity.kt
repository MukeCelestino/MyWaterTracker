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
    private var goalCups: Int
        get() = GoalStore.get(this)
        set(value) = GoalStore.set(this, value)
    private var todayCups = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        binding.toolbar.inflateMenu(R.menu.menu_main)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_trends) {
                startActivity(Intent(this, StatsActivity::class.java))
                true
            } else false
        }

        val record = binding.record
        record.setOnClickListener{
            val intent = Intent(this@MainActivity, RecordsActivity::class.java)
                startActivity(intent)
        }

        accountsRecyclerView = findViewById(R.id.records)
        val articleAdapter = AccountAdapter(this, accounts)
        accountsRecyclerView.adapter = articleAdapter
        accountsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.summary.setOnClickListener { showGoalDialog() }
        updateSummary()

        lifecycleScope.launch {
            (application as WaterApplication).db.accountDao().getAll().collect { databaseList ->
                databaseList.map { entity ->
                    Accnt(
                        entity.timestamp,
                        entity.amountDrank
                    )
                }.also { mappedList ->
                    accounts.clear()
                    accounts.addAll(mappedList)
                    binding.emptyState.visibility = if (mappedList.isEmpty()) View.VISIBLE else View.GONE
                    todayCups = mappedList.filter { it.timestamp >= startOfToday() }
                        .sumOf { it.amountDrank }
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
        val goal = goalCups
        binding.todayTotal.text = "$todayCups / $goal cups"
        binding.goalProgress.setProgressCompat((todayCups * 100 / goal).coerceAtMost(100), true)
        binding.goalHint.text =
            if (todayCups >= goal) "Goal reached!" else "Tap to change your daily goal"
    }

    private fun showGoalDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(goalCups.toString())
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Daily goal (cups)")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val value = input.text.toString().toIntOrNull()
                if (value != null && value > 0) {
                    goalCups = value
                    updateSummary()
                } else {
                    Toast.makeText(this, "Enter a number above 0", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

}
