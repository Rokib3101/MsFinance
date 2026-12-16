package com.rokib3101.msfinance.data.backup

/** Minimal RFC 4180 CSV reader/writer (quoted fields, doubled quotes, commas/newlines in fields). */
object Csv {

    fun escape(value: String): String = "\"" + value.replace("\"", "\"\"") + "\""

    fun row(vararg fields: Any?): String = fields.joinToString(",") { f ->
        when (f) {
            null -> ""
            is Number, is Boolean -> f.toString()
            else -> escape(f.toString())
        }
    }

    /** Parses [text] into rows of fields. Blank lines become empty rows. */
    fun parse(text: String): List<List<String>> {
        val rows = ArrayList<List<String>>()
        var fields = ArrayList<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        val src = text.removePrefix("\uFEFF")
        fun endField() { fields.add(sb.toString()); sb.setLength(0) }
        fun endRow() { endField(); rows.add(fields); fields = ArrayList() }
        while (i < src.length) {
            val c = src[i]
            when {
                inQuotes -> when {
                    c == '"' && src.getOrNull(i + 1) == '"' -> { sb.append('"'); i++ }
                    c == '"' -> inQuotes = false
                    else -> sb.append(c)
                }
                c == '"' -> inQuotes = true
                c == ',' -> endField()
                c == '\r' -> { if (src.getOrNull(i + 1) == '\n') i++; endRow() }
                c == '\n' -> endRow()
                else -> sb.append(c)
            }
            i++
        }
        if (sb.isNotEmpty() || fields.isNotEmpty()) endRow()
        return rows
    }
}
