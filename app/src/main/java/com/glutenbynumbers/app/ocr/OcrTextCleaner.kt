package com.glutenbynumbers.app.ocr

/**
 * Normalises common OCR misreads on tiny printed ingredient labels
 * (such as 'l422' -> '1422', '15Od' -> '150d', 'E-l400' -> 'E1400')
 * while leaving regular English ingredient words untouched.
 */
object OcrTextCleaner {

    // Matches candidate additive-like tokens: optional E/INS prefix + 3-4 chars of digits/O/o/I/l + optional a-f suffix.
    private val candidateTokenRegex = Regex(
        pattern = """(?<![A-Za-z0-9])((?:(?:INS|ins|E|e)[\s-]?)?)([0-9OoIl]{3,4})([a-fA-F]?)(?![A-Za-z0-9])"""
    )

    fun clean(rawText: String): String {
        if (rawText.isBlank()) return ""

        val singleSpaced = rawText
            .replace("\r\n", "\n")
            .replace(Regex("[ \t]+"), " ")
            .replace(Regex("\n{2,}"), "\n")
            .trim()

        return candidateTokenRegex.replace(singleSpaced) { match ->
            val prefix = match.groupValues[1]
            val body = match.groupValues[2]
            val suffix = match.groupValues[3]

            // Require at least 1 genuine digit so ordinary words (like "OIL", "LOO", "ILL") are never altered,
            // while multi-character OCR confusions like "I4OO" -> "1400" or "2OO" -> "200" are still repaired.
            val digitCount = body.count { it.isDigit() }
            if (digitCount < 1) {
                return@replace match.value
            }

            val fixedBody = body
                .replace('O', '0')
                .replace('o', '0')
                .replace('I', '1')
                .replace('l', '1')

            val numeric = fixedBody.toIntOrNull()
            if (numeric != null && numeric in 100..1599) {
                "$prefix$fixedBody$suffix"
            } else {
                match.value
            }
        }
    }
}
