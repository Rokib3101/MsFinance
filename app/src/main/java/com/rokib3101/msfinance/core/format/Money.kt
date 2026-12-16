package com.rokib3101.msfinance.core.format

import java.util.Locale
import kotlin.math.abs

/** Currency helpers. All amounts in the app are Bangladeshi Taka (৳). */
object Money {
    const val SYMBOL = "৳"

    /**
     * Plain ASCII representation without grouping: whole numbers have no decimals,
     * everything else is rounded to 2 places with trailing zeros removed.
     */
    fun plain(value: Double): String {
        if (!value.isFinite()) return "0"
        val rounded = Math.round(value * 100.0) / 100.0
        if (rounded == 0.0) return "0"
        if (rounded == Math.rint(rounded) && abs(rounded) < 1e15) return rounded.toLong().toString()
        return String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
    }

    /** "৳ ১,২৩,৪৫৬" – the sign goes in front of the symbol: "-৳ ৫০০". */
    fun format(value: Double): String {
        val sign = if (value < 0 && Math.round(abs(value) * 100.0) > 0) "-" else ""
        return "$sign$SYMBOL ${Bangla.number(abs(value))}"
    }

    /** "+৳ ১০০" / "-৳ ১০০" for transaction rows. */
    fun signed(value: Double, positive: Boolean): String =
        (if (positive) "+" else "-") + SYMBOL + " " + Bangla.number(abs(value))
}
