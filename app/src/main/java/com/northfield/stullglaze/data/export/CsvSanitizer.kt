package com.northfield.stullglaze.data.export

object CsvSanitizer {
    private val formulaTriggers = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val cleaned = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        val trimmedLead = cleaned.trimStart(' ')
        val trimmedTrigger = trimmedLead.firstOrNull()?.let { it in formulaTriggers } == true
        val rawTrigger = cleaned.firstOrNull()?.let { it in formulaTriggers } == true
        val safeValue = if (trimmedTrigger || rawTrigger) "'$cleaned" else cleaned
        val needsQuoting = safeValue.contains(',') || safeValue.contains('"') || safeValue.contains('\t')
        return if (needsQuoting) {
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
