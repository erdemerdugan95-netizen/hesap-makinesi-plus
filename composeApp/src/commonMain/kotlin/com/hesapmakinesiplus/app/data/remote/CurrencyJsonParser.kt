package com.hesapmakinesiplus.app.data.remote

/**
 * Dependency-free Kotlin Multiplatform JSON helper for flat currency rate objects and
 * upstream responses (`open.er-api.com` and `api.frankfurter.app`).
 */
object CurrencyJsonParser {

    fun encodeRatesMap(rates: Map<String, Double>): String {
        val sb = StringBuilder("{")
        var first = true
        for ((k, v) in rates) {
            if (!v.isFinite()) continue
            if (!first) sb.append(',')
            first = false
            sb.append('"').append(escapeKey(k)).append("\":").append(v)
        }
        sb.append('}')
        return sb.toString()
    }

    fun decodeRatesMap(rawJson: String): Map<String, Double> {
        val start = rawJson.indexOf('{')
        val end = rawJson.lastIndexOf('}')
        if (start < 0 || end <= start) return emptyMap()
        return parseFlatNumericObject(rawJson.substring(start, end + 1))
    }

    fun extractRatesFromApiResponse(body: String, requireSuccessResult: Boolean): Map<String, Double>? {
        if (requireSuccessResult) {
            val resultMatch = Regex("\"result\"\\s*:\\s*\"([^\"]+)\"").find(body)
            if (resultMatch?.groupValues?.getOrNull(1) != "success") return null
        }
        val ratesKeyMatch = Regex("\"rates\"\\s*:\\s*\\{").find(body) ?: return null
        val openBraceIdx = body.indexOf('{', ratesKeyMatch.range.first)
        if (openBraceIdx < 0) return null
        val closeBraceIdx = findMatchingBrace(body, openBraceIdx)
        if (closeBraceIdx <= openBraceIdx) return null
        val parsed = parseFlatNumericObject(body.substring(openBraceIdx, closeBraceIdx + 1))
        return parsed.takeIf { it.isNotEmpty() }
    }

    private fun parseFlatNumericObject(objText: String): Map<String, Double> {
        val result = linkedMapOf<String, Double>()
        val pairRegex = Regex("\"([A-Za-z0-9_\\-]+)\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?)")
        for (match in pairRegex.findAll(objText)) {
            val code = match.groupValues[1]
            val value = match.groupValues[2].toDoubleOrNull() ?: continue
            if (!value.isNaN() && !value.isInfinite() && value > 0.0) {
                result[code] = value
            }
        }
        return result
    }

    private fun findMatchingBrace(text: String, openIdx: Int): Int {
        var depth = 0
        var inString = false
        var escaped = false
        for (i in openIdx until text.length) {
            val c = text[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (c == '\\' && inString) {
                escaped = true
                continue
            }
            if (c == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (c == '{') depth++
                else if (c == '}') {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    private fun escapeKey(key: String): String =
        key.replace("\\", "\\\\").replace("\"", "\\\"")
}
