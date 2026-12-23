package com.example.mywatertracker

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/** How much of a container was drunk: 1/2, 1/3, 0.75, 1 1/2, 2 ... */
object Quantity {
    const val MAX = 50.0

    /** Accepts "2", "0.5", "1/2", "1 1/2". Returns null if it isn't a positive number up to [MAX]. */
    fun parse(text: String): Double? {
        val tokens = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val value = when (tokens.size) {
            1 -> parseToken(tokens[0])
            2 -> {
                // "1 1/2": a whole number followed by a proper fraction
                val whole = tokens[0].toIntOrNull()
                val frac = if ('/' in tokens[1]) parseToken(tokens[1]) else null
                if (whole != null && frac != null) whole + frac else null
            }
            else -> null
        } ?: return null
        return if (value > 0 && value <= MAX) value else null
    }

    private fun parseToken(token: String): Double? {
        val parts = token.split('/')
        return when (parts.size) {
            1 -> token.toDoubleOrNull()?.takeIf { it.isFinite() }
            2 -> {
                val a = parts[0].toIntOrNull()
                val b = parts[1].toIntOrNull()
                if (a != null && b != null && b != 0) a.toDouble() / b else null
            }
            else -> null
        }
    }

    // ¼ ½ ¾ ⅓ ⅔
    private val glyphs = listOf(
        0.25 to "\u00BC", 1.0 / 3 to "\u2153", 0.5 to "\u00BD", 2.0 / 3 to "\u2154", 0.75 to "\u00BE"
    )

    /** "½", "1½", "2", "0.4" - uses fraction glyphs when the value is close to a common fraction. */
    fun format(q: Double): String {
        val whole = floor(q + 0.01).toInt()
        val rest = q - whole
        if (abs(rest) < 0.01) return whole.toString()
        glyphs.firstOrNull { abs(it.first - rest) < 0.01 }?.let {
            return (if (whole > 0) whole.toString() else "") + it.second
        }
        val rounded = (q * 100).roundToInt() / 100.0
        return String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
    }
}
