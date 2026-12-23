package com.example.mywatertracker

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

class RecordsActivity : AppCompatActivity() {
    private val chosen = Calendar.getInstance()
    private var containers: List<ContainerEntity> = emptyList()
    private var selected: ContainerEntity? = null

    private lateinit var dropdown: AutoCompleteTextView
    private lateinit var quantityField: EditText
    private lateinit var totalPreview: TextView
    private lateinit var fractionChips: ChipGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_records)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        val timeField = findViewById<EditText>(R.id.time)
        dropdown = findViewById(R.id.containerDropdown)
        quantityField = findViewById(R.id.amountOfWater)
        totalPreview = findViewById(R.id.totalPreview)

        fun showTime() {
            timeField.setText(DateFormat.getTimeFormat(this).format(chosen.time))
        }
        showTime()

        timeField.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    chosen.set(Calendar.HOUR_OF_DAY, hour)
                    chosen.set(Calendar.MINUTE, minute)
                    showTime()
                },
                chosen.get(Calendar.HOUR_OF_DAY),
                chosen.get(Calendar.MINUTE),
                DateFormat.is24HourFormat(this)
            ).show()
        }

        dropdown.setOnItemClickListener { _, _, position, _ ->
            selected = containers.getOrNull(position)
            updateTotal()
        }
        quantityField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                syncChips(s?.toString().orEmpty())
                updateTotal()
            }
        })

        // Quick fractions: tapping one fills the field; editing the field by hand un-selects it.
        fractionChips = findViewById(R.id.fractionChips)
        for (i in 0 until fractionChips.childCount) {
            val chip = fractionChips.getChildAt(i) as Chip
            chip.setOnClickListener { quantityField.setText(chip.tag as String) }
        }
        syncChips(quantityField.text.toString())

        findViewById<TextView>(R.id.manageContainers).setOnClickListener {
            startActivity(Intent(this, ContainersActivity::class.java))
        }

        // Keep the dropdown in sync, so containers added on the other screen show up when you come back.
        lifecycleScope.launch {
            (application as WaterApplication).db.containerDao().getAll().collect { list ->
                containers = list
                // Keep the same container selected if it still exists, otherwise pick the first.
                selected = list.firstOrNull { it.id == selected?.id } ?: list.firstOrNull()
                dropdown.setAdapter(
                    ArrayAdapter(
                        this@RecordsActivity,
                        android.R.layout.simple_dropdown_item_1line,
                        list.map { "${it.name} \u00B7 ${Volume.formatOz(it.volumeMl)}" }
                    )
                )
                dropdown.setText(
                    selected?.let { "${it.name} \u00B7 ${Volume.formatOz(it.volumeMl)}" } ?: "",
                    false
                )
                updateTotal()
            }
        }

        findViewById<Button>(R.id.addRecord).setOnClickListener {
            val container = selected
            if (container == null) {
                Toast.makeText(this, "Add a container first", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ContainersActivity::class.java))
                return@setOnClickListener
            }
            val quantity = Quantity.parse(quantityField.text.toString())
            if (quantity == null) {
                quantityField.error = "Try 1/2, 0.5, 1 1/2 or 2"
                return@setOnClickListener
            }

            val app = application as WaterApplication
            val entry = AccountEntity(
                chosen.timeInMillis,
                (container.volumeMl * quantity).roundToInt(),
                Volume.label(container.name, quantity)
            )
            app.appScope.launch { app.db.accountDao().insert(entry) }
            finish() // back to the existing MainActivity; its Flow shows the new row
        }
    }

    private fun updateTotal() {
        val quantity = Quantity.parse(quantityField.text.toString())
        val container = selected
        totalPreview.text =
            if (container != null && quantity != null)
                "Total: ${Volume.formatOz((container.volumeMl * quantity).roundToInt())}"
            else ""
    }

    private fun syncChips(text: String) {
        val wanted = text.trim()
        var matched = false
        for (i in 0 until fractionChips.childCount) {
            val chip = fractionChips.getChildAt(i) as Chip
            val isMatch = !matched && chip.tag == wanted
            if (isMatch) matched = true
            chip.isChecked = isMatch
        }
    }
}
