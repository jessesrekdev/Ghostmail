package com.jessedev.ghostmail.data.provider

object OtpExtractor {
    private val OTP_PATTERNS = listOf(
        Regex("""(?i)(?:code|otp|pin|verification\s+code|verify\s+code|security\s+code|confirmation\s+code)[:\s]*([0-9]{4,8})\b"""),
        Regex("""\b([0-9]{6})\b"""),
        Regex("""\b([0-9]{4})\b""")
    )

    fun extract(subject: String, body: String): String? {
        val combined = "$subject\n$body"
        for (pattern in OTP_PATTERNS) {
            val match = pattern.find(combined)
            if (match != null) {
                val candidate = match.groupValues.lastOrNull { it.isNotBlank() } ?: match.value
                val digitsOnly = candidate.filter { it.isDigit() }
                if (digitsOnly.length in 4..8) {
                    return digitsOnly
                }
            }
        }
        return null
    }

    private val URL_PATTERN = Regex("""https?://[^\s<>"'{}|\\^`]+""")

    fun extractLinks(text: String): List<String> {
        return URL_PATTERN.findAll(text)
            .map { it.value }
            .distinct()
            .take(5)
            .toList()
    }
}
