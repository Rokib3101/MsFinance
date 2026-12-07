package com.rokib3101.msfinance.core.utils

object MathEvaluator {

    fun evaluate(input: String, baseValue: Double? = null): Double? {
        var clean = input.trim()
        if (clean.isEmpty()) return 0.0

        clean = BanglaUtils.toEnglish(clean)
            .replace(",", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")

        if (baseValue != null) {
            val noSpaces = clean.replace(" ", "")
            if (noSpaces.startsWith("+") || noSpaces.startsWith("-")) {
                clean = "${formatNumber(baseValue)}$noSpaces"
            }
        }

        val simpleVal = clean.toDoubleOrNull()
        if (simpleVal != null) {
            return simpleVal
        }

        return try {
            evalSimpleExpression(clean)
        } catch (_: Exception) {
            null
        }
    }

    private fun evalSimpleExpression(expr: String): Double {
        // Simple evaluation for expressions containing +, -, *, /
        val tokens = mutableListOf<String>()
        var currentToken = StringBuilder()

        for (ch in expr) {
            if (ch in listOf('+', '-', '*', '/')) {
                if (currentToken.isNotEmpty()) {
                    tokens.add(currentToken.toString().trim())
                    currentToken = StringBuilder()
                }
                tokens.add(ch.toString())
            } else if (!ch.isWhitespace()) {
                currentToken.append(ch)
            }
        }
        if (currentToken.isNotEmpty()) {
            tokens.add(currentToken.toString().trim())
        }

        if (tokens.isEmpty()) return 0.0

        // Perform multiplication and division first
        var i = 0
        while (i < tokens.size) {
            if (tokens[i] == "*" || tokens[i] == "/") {
                val op = tokens[i]
                val left = tokens.getOrNull(i - 1)?.toDoubleOrNull() ?: 0.0
                val right = tokens.getOrNull(i + 1)?.toDoubleOrNull() ?: 1.0
                val res = if (op == "*") left * right else left / right
                tokens[i - 1] = res.toString()
                tokens.removeAt(i)
                tokens.removeAt(i)
                i--
            }
            i++
        }

        // Perform addition and subtraction
        var result = tokens.getOrNull(0)?.toDoubleOrNull() ?: 0.0
        i = 1
        while (i < tokens.size) {
            val op = tokens[i]
            val nextVal = tokens.getOrNull(i + 1)?.toDoubleOrNull() ?: 0.0
            if (op == "+") {
                result += nextVal
            } else if (op == "-") {
                result -= nextVal
            }
            i += 2
        }

        return result
    }

    fun isExpression(input: String): Boolean {
        val clean = BanglaUtils.toEnglish(input.trim())
        return clean.contains('+') || clean.contains('-') ||
                clean.contains('*') || clean.contains('/') ||
                clean.contains('×') || clean.contains('÷')
    }

    fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            val str = String.format("%.2f", value)
            if (str.endsWith(".00")) {
                str.substring(0, str.length - 3)
            } else if (str.endsWith("0")) {
                str.substring(0, str.length - 1)
            } else {
                str
            }
        }
    }
}
