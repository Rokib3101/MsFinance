package com.rokib3101.msfinance.core.utils

object BanglaUtils {
    private val enToBn = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )

    private val bnToEn = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )

    fun toBangla(input: Any?): String {
        if (input == null) return ""
        var inputStr = input.toString()

        val numberRegex = Regex("^-?\\d+(\\.\\d+)?$")
        if (numberRegex.matches(inputStr)) {
            inputStr = addIndianCommas(inputStr)
        }

        val sb = StringBuilder()
        for (ch in inputStr) {
            sb.append(enToBn[ch] ?: ch)
        }
        return sb.toString()
    }

    private fun addIndianCommas(input: String): String {
        val parts = input.split(".")
        var integerPart = parts[0]
        val decimalPart = if (parts.size > 1) ".${parts[1]}" else ""

        val isNegative = integerPart.startsWith("-")
        if (isNegative) {
            integerPart = integerPart.substring(1)
        }

        if (integerPart.length <= 3) {
            return (if (isNegative) "-" else "") + integerPart + decimalPart
        }

        val lastThree = integerPart.substring(integerPart.length - 3)
        var remaining = integerPart.substring(0, integerPart.length - 3)

        val formattedRemaining = StringBuilder()
        while (remaining.length > 2) {
            formattedRemaining.insert(0, ",${remaining.substring(remaining.length - 2)}")
            remaining = remaining.substring(0, remaining.length - 2)
        }
        formattedRemaining.insert(0, remaining)

        return (if (isNegative) "-" else "") + formattedRemaining.toString() + "," + lastThree + decimalPart
    }

    fun toEnglish(input: String): String {
        val sb = StringBuilder()
        for (ch in input) {
            sb.append(bnToEn[ch] ?: ch)
        }
        return sb.toString()
    }

    fun parseDouble(input: String): Double {
        val english = toEnglish(input).replace(",", "").trim()
        return english.toDoubleOrNull() ?: 0.0
    }
}
