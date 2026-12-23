package com.example.mywatertracker

import java.util.Locale
import kotlin.math.roundToInt

/** Amounts are stored in millilitres and shown in US fluid ounces. */
object Volume {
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

    fun formatOz(ml: Int): String = "${ozNumber(ml)} oz"

    /** "Pink Owala" for one, "Pink Owala \u00D72" or "Pink Owala \u00D7\u00BD" for other amounts. */
    fun label(name: String, quantity: Double): String =
        if (kotlin.math.abs(quantity - 1.0) < 0.001) name else "$name \u00D7${Quantity.format(quantity)}"
}
