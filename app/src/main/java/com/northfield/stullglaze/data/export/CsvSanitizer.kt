package com.northfield.stullglaze.data.export

object CsvSanitizer {
    private val formulaTriggers = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val cleaned = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        val trimmedLead = cleaned.trimStart(' ')
        val firstChar: Char? = trimmedLead.firstOrNull()
        val rawFirst: Char? = cleaned.firstOrNull()
        val safeValue =
            if ((firstChar != null && firstChar in formulaTriggers) ||
                (rawFirst != null && rawFirst in formulaTriggers)
            ) {
                "'$cleaned"
            } else {
                cleaned
            }
        return if (safeValue.contains(',') || safeValue.contains('"') || safeValue.contains('\t')) {
            "\"${safeValue.replace("\"", "\"\"")}\""
        } else {
            safeValue
        }
    }

    fun splitCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var idx = 0
        while (idx < line.length) {
            val ch = line[idx]
            when {
                ch == '"' && inQuotes && idx + 1 < line.length && line[idx + 1] == '"' -> {
                    current.append('"')
                    idx++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    out.add(current.toString().trim())
                    current.clear()
                }
                else -> current.append(ch)
            }
            idx++
        }
        out.add(current.toString().trim())
        return out
    }
}
