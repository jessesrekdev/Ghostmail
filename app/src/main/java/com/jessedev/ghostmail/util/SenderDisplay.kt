package com.jessedev.ghostmail.util

/** Display only: never modify the original sender value used by providers. */
object SenderDisplay {
    private fun clean(value: String): String = value.trim().trim('"', '<', '>').trim()
    fun email(sender: String): String {
        val candidate = if (sender.contains('<') && sender.contains('>')) sender.substringAfterLast('<').substringBefore('>') else sender
        return clean(candidate).takeIf { it.contains('@') && it.none(Char::isWhitespace) }.orEmpty()
    }
    fun name(sender: String): String {
        val label = clean(sender.substringBefore('<'))
        return label.ifBlank { email(sender).ifBlank { "Unknown sender" } }
    }
}
