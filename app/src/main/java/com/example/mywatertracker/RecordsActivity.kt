package com.example.mywatertracker

import android.app.TimePickerDialog
import android.os.Bundle
import android.text.format.DateFormat
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.launch
import java.util.Calendar

class RecordsActivity : AppCompatActivity() {
    private val chosen = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_records)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        val timeField = findViewById<EditText>(R.id.time)
        val amountField = findViewById<EditText>(R.id.amountOfWater)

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

        findViewById<Button>(R.id.addRecord).setOnClickListener {
            val amount = amountField.text.toString().trim().toIntOrNull()
            if (amount == null || amount <= 0) {
                amountField.error = "Enter a whole number of cups"
                return@setOnClickListener
            }

            val app = application as WaterApplication
            val entry = AccountEntity(chosen.timeInMillis, amount)
            app.appScope.launch { app.db.accountDao().insert(entry) }
            finish() // back to the existing MainActivity; its Flow shows the new row
        }
    }
}
