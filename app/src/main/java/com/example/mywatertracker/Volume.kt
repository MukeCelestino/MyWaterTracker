package com.example.mywatertracker

import android.content.Context
import java.util.Locale
import kotlin.math.roundToInt

/** Amounts are stored in millilitres and shown in US fluid ounces. */
enum class VolumeUnit(val label: String) { OZ("oz"), ML("ml") }

object Volume {
    private const val PREFS = "water_prefs"
    private const val KEY_UNIT = "unit"

    /** The unit amounts are shown and typed in. Stored amounts are always millilitres. */
    var unit: VolumeUnit = VolumeUnit.OZ
        private set

    fun loadUnit(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_UNIT, null)
        unit = VolumeUnit.values().firstOrNull { it.name == saved } ?: VolumeUnit.OZ
    }

    fun setUnit(context: Context, value: VolumeUnit) {
        unit = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_UNIT, value.name).apply()
    }

    fun toggleUnit(context: Context) =
        setUnit(context, if (unit == VolumeUnit.OZ) VolumeUnit.ML else VolumeUnit.OZ)

    const val ML_PER_OZ = 29.5735
    /** A US cup is 8 fl oz. Old "cups" entries and goals are converted with this. */
    const val ML_PER_CUP = ML_PER_OZ * 8

    fun cupsToMl(cups: Int): Int = (cups * ML_PER_CUP).roundToInt()

    fun mlToOz(ml: Int): Double = ml / ML_PER_OZ

    fun ozToMl(oz: Double): Int = (oz * ML_PER_OZ).roundToInt()

    /** "24", "23.5" - no unit, trailing ".0" dropped. */
    fun ozNumber(ml: Int): String {
        val rounded = (mlToOz(ml) * 10).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString()
        else String.format(Locale.getDefault(), "%.1f", rounded)
    }

    /** A number typed in the current unit, converted to millilitres. */
    fun toMl(value: Double): Int =
        if (unit == VolumeUnit.OZ) ozToMl(value) else value.roundToInt()

    /** The amount as a number in the current unit (for charts). */
    fun toDisplay(ml: Int): Double = if (unit == VolumeUnit.OZ) mlToOz(ml) else ml.toDouble()

    /** "24" or "710" - no unit label, in the current unit. */
    fun number(ml: Int): String = if (unit == VolumeUnit.OZ) ozNumber(ml) else ml.toString()

    /** "24 oz" or "710 ml", in the current unit. */
    fun format(ml: Int): String = "${number(ml)} ${unit.label}"

    private fun cupsNumber(ml: Int): String {
        val rounded = (ml / ML_PER_CUP * 10).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString()
        else String.format(Locale.getDefault(), "%.1f", rounded)
    }

    /** "64 oz \u00B7 1,893 ml \u00B7 8 cups" - the same amount in every unit, for a quick glance. */
    fun allUnits(ml: Int): String {
        val cups = cupsNumber(ml)
        return "${ozNumber(ml)} oz \u00B7 ${String.format(Locale.getDefault(), "%,d", ml)} ml \u00B7 " +
            "$cups ${if (cups == "1") "cup" else "cups"}"
    }

    fun formatOz(ml: Int): String = "${ozNumber(ml)} oz"

    /** "Pink Owala" for one, "Pink Owala \u00D72" or "Pink Owala \u00D7\u00BD" for other amounts. */
    fun label(name: String, quantity: Double): String =
        if (kotlin.math.abs(quantity - 1.0) < 0.001) name else "$name \u00D7${Quantity.format(quantity)}"
}
