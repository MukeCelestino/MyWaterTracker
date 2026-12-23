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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mywatertracker.databinding.ActivityMainBinding
import com.example.mywatertracker.databinding.DialogGoalBinding
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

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

    /** One way of entering the goal: a typed amount in the current unit, or a number of some container. */
    private class GoalOption(val label: String, val mlEach: Int?) // mlEach == null -> typed amount

    private fun showGoalDialog() {
        lifecycleScope.launch {
            val containers = (application as WaterApplication).db.containerDao().getAll().first()
            val options = mutableListOf(GoalOption("Custom amount (${Volume.unit.label})", null))
            if (containers.none { it.name.equals("Cup", ignoreCase = true) }) {
                options += GoalOption("Cups \u00B7 ${Volume.format(Volume.cupsToMl(1))}", Volume.cupsToMl(1))
            }
            containers.forEach {
                options += GoalOption("${it.name} \u00B7 ${Volume.format(it.volumeMl)}", it.volumeMl)
            }
            showGoalDialog(options)
        }
    }

    private fun showGoalDialog(options: List<GoalOption>) {
        val form = DialogGoalBinding.inflate(layoutInflater)
        var selected = options.first()

        fun parsedMl(): Int? {
            val text = form.goalAmountInput.text.toString()
            val ml = if (selected.mlEach == null) {
                text.trim().toDoubleOrNull()?.takeIf { it > 0 }?.let { Volume.toMl(it) }
            } else {
                Quantity.parse(text)?.let { (selected.mlEach!! * it).roundToInt() }
            }
            return ml?.takeIf { it > 0 }
        }

        fun refresh() {
            form.goalPreview.text = parsedMl()?.let { "Goal: ${Volume.allUnits(it)}" } ?: ""
        }

        fun select(option: GoalOption, prefill: Boolean) {
            selected = option
            form.goalUnitDropdown.setText(option.label, false)
            if (option.mlEach == null) {
                form.goalAmountLayout.hint = "Daily goal (${Volume.unit.label})"
                form.goalAmountInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                if (prefill) form.goalAmountInput.setText(Volume.number(goalMl))
            } else {
                form.goalAmountLayout.hint = "How many? (e.g. 8, 2 1/2)"
                form.goalAmountInput.inputType = InputType.TYPE_CLASS_TEXT
                form.goalAmountInput.setText("1")
            }
            form.goalAmountInput.setSelection(form.goalAmountInput.text?.length ?: 0)
            refresh()
        }

        form.goalUnitDropdown.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, options.map { it.label })
        )
        form.goalUnitDropdown.setOnItemClickListener { _, _, position, _ -> select(options[position], prefill = true) }
        form.goalAmountInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) = refresh()
        })
        select(selected, prefill = true)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Daily goal")
            .setView(form.root)
            .setPositiveButton("Save", null) // set below so a bad value keeps the dialog open
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val ml = parsedMl()
            if (ml == null) {
                form.goalAmountLayout.error = "Enter an amount above 0"
                return@setOnClickListener
            }
            goalMl = ml
            updateSummary()
            dialog.dismiss()
        }
    }

}
