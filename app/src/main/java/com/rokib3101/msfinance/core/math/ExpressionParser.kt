package com.rokib3101.msfinance.core.math

import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money

/**
 * Tiny arithmetic evaluator used by every amount field, so people can type "250+120*2".
 * Supports + - * / (also × ÷ −), parentheses, decimals, unary +/-, Bangla digits and commas.
 */
object ExpressionParser {

    private class ParseError : Exception()

    private fun normalize(input: String): String =
        Bangla.toAscii(input)
            .replace(",", "")
            .replace(Money.SYMBOL, "")
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace('–', '-')
            .filterNot { it.isWhitespace() }

    /** True if the text contains an operator that actually needs evaluating (not just a sign). */
    fun isExpression(input: String): Boolean {
        val s = normalize(input)
        if (s.isEmpty()) return false
        return s.drop(1).any { it in "+-*/()" } || s.startsWith("(")
    }

    /**
     * Evaluates [input]. Blank input is 0. Returns null when the text is not a valid expression
     * or the result is not finite (e.g. division by zero).
     *
     * If [base] is given and the expression starts with + or -, the expression is relative to
     * [base] ("+500" with base 1000 gives 1500). Used by the asset calculator.
     */
    fun evaluate(input: String, base: Double? = null): Double? {
        var s = normalize(input)
        if (s.isEmpty()) return 0.0
        if (base != null && (s[0] == '+' || s[0] == '-')) {
            s = formatBase(base) + s
        }
        return try {
            val p = Parser(s)
            val v = p.parseExpression()
            if (!p.atEnd()) throw ParseError()
            if (v.isFinite()) v else null
        } catch (_: ParseError) {
            null
        }
    }

    private fun formatBase(base: Double): String =
        java.math.BigDecimal.valueOf(base).toPlainString()

    private class Parser(private val s: String) {
        private var pos = 0

        fun atEnd() = pos >= s.length

        private fun peek(): Char? = s.getOrNull(pos)

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> { pos++; left += parseTerm() }
                    '-' -> { pos++; left -= parseTerm() }
                    else -> return left
                }
            }
        }

        private fun parseTerm(): Double {
            var left = parseFactor()
            while (true) {
                when (peek()) {
                    '*' -> { pos++; left *= parseFactor() }
                    '/' -> {
                        pos++
                        val right = parseFactor()
                        if (right == 0.0) throw ParseError()
                        left /= right
                    }
                    else -> return left
                }
            }
        }

        private fun parseFactor(): Double {
            when (peek()) {
                '+' -> { pos++; return parseFactor() }
                '-' -> { pos++; return -parseFactor() }
                '(' -> {
                    pos++
                    val v = parseExpression()
                    if (peek() != ')') throw ParseError()
                    pos++
                    return v
                }
            }
            return parseNumber()
        }

        private fun parseNumber(): Double {
            val start = pos
            var seenDot = false
            while (pos < s.length) {
                val c = s[pos]
                if (c in '0'..'9') pos++
                else if (c == '.' && !seenDot) { seenDot = true; pos++ }
                else break
            }
            if (pos == start || (pos - start == 1 && seenDot)) throw ParseError()
            return s.substring(start, pos).toDouble()
        }
    }
}
