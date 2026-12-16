package com.rokib3101.msfinance.core.format

import java.util.Locale

/** Bangla digit conversion and number formatting (Indian digit grouping, e.g. 12,34,567). */
object Bangla {
    private const val BN_ZERO = '০'

    /** Replaces ASCII digits with Bangla digits. Every other character is left untouched. */
    fun digits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) sb.append(if (ch in '0'..'9') BN_ZERO + (ch - '0') else ch)
        return sb.toString()
    }

    /** Replaces Bangla digits with ASCII digits. Every other character is left untouched. */
    fun toAscii(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) sb.append(if (ch in '০'..'৯') '0' + (ch - BN_ZERO) else ch)
        return sb.toString()
    }

    /** Parses a number typed with Bangla or ASCII digits (commas allowed). Returns null if invalid. */
    fun parseNumber(input: String): Double? =
        toAscii(input).replace(",", "").trim().toDoubleOrNull()

    /** Groups the integer part of a plain number string the Indian way. Keeps sign and decimals. */
    fun groupIndian(plain: String): String {
        val negative = plain.startsWith("-")
        val unsigned = if (negative) plain.substring(1) else plain
        val dot = unsigned.indexOf('.')
        val intPart = if (dot >= 0) unsigned.substring(0, dot) else unsigned
        val fraction = if (dot >= 0) unsigned.substring(dot) else ""
        val grouped = if (intPart.length <= 3) {
            intPart
        } else {
            val head = intPart.substring(0, intPart.length - 3)
            val tail = intPart.substring(intPart.length - 3)
            head.reversed().chunked(2).joinToString(",").reversed() + "," + tail
        }
        return (if (negative) "-" else "") + grouped + fraction
    }

    /** Formats a number with Indian grouping and Bangla digits. Decimals only when needed (max 2). */
    fun number(value: Double): String = digits(groupIndian(Money.plain(value)))

    /** Formats a percentage like "৪৫.৫%". */
    fun percent(value: Double): String =
        digits(String.format(Locale.US, "%.1f", value)) + "%"
}
