package com.example.mywatertracker

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.ColorUtils
import com.google.android.material.color.MaterialColors
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

/** Simple bar chart: one bar per day, a dashed line at the daily goal. */
class BarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density = resources.displayMetrics.density
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 12 * resources.displayMetrics.scaledDensity
    }
    private val goalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        pathEffect = DashPathEffect(floatArrayOf(10 * density, 6 * density), 0f)
    }
    private val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    private val bar = RectF()

    private var days: List<DayTotal> = emptyList()
    private var goal: Int = 0

    fun setData(days: List<DayTotal>, goal: Int) {
        this.days = days
        this.goal = goal
        contentDescription = days.joinToString("; ") {
            "${dayFormat.format(it.dayStart)}: ${Volume.format(it.ml)}"
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (days.isEmpty()) return
        val primary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary)
        val onSurface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface)
        textPaint.color = onSurface
        goalPaint.color = ColorUtils.setAlphaComponent(onSurface, 120)

        val topPad = 22 * density
        val bottomPad = 26 * density
        val plotH = height - topPad - bottomPad
        val maxVal = maxOf(goal, days.maxOf { it.ml }, 1).toFloat()
        val slot = width.toFloat() / days.size
        val barW = slot * 0.55f
        val baseline = topPad + plotH

        days.forEachIndexed { i, d ->
            val cx = slot * i + slot / 2
            val h = plotH * d.ml / maxVal
            val isToday = i == days.lastIndex
            barPaint.color = if (isToday) primary else ColorUtils.setAlphaComponent(primary, 110)
            if (d.ml > 0) {
                bar.set(cx - barW / 2, baseline - h, cx + barW / 2, baseline)
                canvas.drawRoundRect(bar, 8 * density, 8 * density, barPaint)
                canvas.drawText(Volume.toDisplay(d.ml).roundToInt().toString(), cx, baseline - h - 6 * density, textPaint)
            }
            canvas.drawText(dayFormat.format(d.dayStart), cx, height - 6 * density, textPaint)
        }

        if (goal > 0) {
            val y = baseline - plotH * goal / maxVal
            canvas.drawLine(0f, y, width.toFloat(), y, goalPaint)
        }
    }
}
