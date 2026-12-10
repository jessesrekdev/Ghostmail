package com.jessedev.ghostmail.util

import java.security.MessageDigest
import java.util.Locale

object SenderAvatars {
    private val pattern = Regex("[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+")
    private val personalDomains = setOf("gmail.com", "outlook.com", "hotmail.com", "yahoo.com", "icloud.com", "aol.com", "proton.me", "protonmail.com", "live.com", "msn.com", "me.com")
    fun address(sender: String): String {
        val candidate = if (sender.contains("<")) sender.substringAfterLast("<").substringBefore(">") else sender
        return pattern.find(candidate)?.value?.lowercase(Locale.ROOT).orEmpty()
    }
    fun urls(email: String): List<String> {
        if (!pattern.matches(email)) return emptyList()
        val domain = email.substringAfter("@")
        val hash = MessageDigest.getInstance("SHA-256").digest(email.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return buildList {
            add("https://gravatar.com/avatar/$hash?s=128&d=404")
            if (domain !in personalDomains) add("https://www.google.com/s2/favicons?domain=$domain&sz=128")
        }
    }
}
