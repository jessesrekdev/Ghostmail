package com.jessedev.ghostmail.data.provider

import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailAttachment
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.data.model.ProviderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class MailTmProvider : EmailProvider {
    override val id: String = "mailtm"
    override val displayName: String = "Mail.tm"
    override val description: String = "High-tier temporary email engine with full MIME and custom domain support"
    override val priority: Int = 2

    private val baseUrl = "https://api.mail.tm"

    override suspend fun createInbox(): EmailAddress = withContext(Dispatchers.IO) {
        // 1. Fetch available domains
        val domainResp = NetworkClient.get("$baseUrl/domains")
        if (!domainResp.isSuccessful) {
            throw IOException("Failed to fetch Mail.tm domains: HTTP ${domainResp.code}")
        }
        val domainJson = JSONObject(domainResp.body?.string() ?: throw IOException("Empty domains response"))
        val members = domainJson.getJSONArray("hydra:member")
        if (members.length() == 0) {
            throw IOException("No active domains returned by Mail.tm")
        }
        val domain = members.getJSONObject(0).getString("domain")

        // 2. Generate credentials
        val username = "ghost_" + UUID.randomUUID().toString().take(8)
        val email = "$username@$domain"
        val password = "SecPass_${UUID.randomUUID().toString().take(10)}!"

        val accountBody = JSONObject().apply {
            put("address", email)
            put("password", password)
        }.toString()

        val accResp = NetworkClient.post("$baseUrl/accounts", accountBody)
        if (!accResp.isSuccessful && accResp.code != 201) {
            throw IOException("Failed to create Mail.tm account: HTTP ${accResp.code}")
        }

        // 3. Get JWT token
        val tokenResp = NetworkClient.post("$baseUrl/token", accountBody)
        if (!tokenResp.isSuccessful) {
            throw IOException("Failed to obtain Mail.tm JWT token: HTTP ${tokenResp.code}")
        }
        val tokenJson = JSONObject(tokenResp.body?.string() ?: throw IOException("Empty token response"))
        val token = tokenJson.getString("token")

        EmailAddress(
            address = email,
            providerId = id,
            providerName = displayName,
            tokenOrSid = token,
            createdAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + (24 * 3600_000L), // 24 hours
            customData = mapOf("password" to password, "domain" to domain)
        )
    }

    override suspend fun fetchMessages(address: EmailAddress): List<EmailMessage> = withContext(Dispatchers.IO) {
        val headers = mapOf("Authorization" to "Bearer ${address.tokenOrSid}")
        val response = NetworkClient.get("$baseUrl/messages", headers)
        if (!response.isSuccessful) {
            throw IOException("Mail.tm fetch messages failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: return@withContext emptyList()
        val json = JSONObject(jsonStr)
        val members = json.optJSONArray("hydra:member") ?: return@withContext emptyList()

        val results = mutableListOf<EmailMessage>()
        for (i in 0 until members.length()) {
            val item = members.getJSONObject(i)
            val id = item.getString("id")
            val fromObj = item.optJSONObject("from")
            val senderAddress = fromObj?.optString("address") ?: "Unknown"
            val senderName = fromObj?.optString("name") ?: ""
            val fullSender = if (senderName.isNotBlank()) "$senderName <$senderAddress>" else senderAddress
            val subject = item.optString("subject", "No Subject")
            val intro = item.optString("intro", "")
            val seen = item.optBoolean("seen", false)
            val createdAtStr = item.optString("createdAt", "")
            val ts = parseIsoTimestamp(createdAtStr)
            val otp = OtpExtractor.extract(subject, intro)

            results.add(
                EmailMessage(
                    id = id,
                    sender = fullSender,
                    recipient = address.address,
                    subject = subject,
                    excerpt = intro.ifBlank { "No preview text" },
                    timestamp = ts,
                    isRead = seen,
                    providerId = this@MailTmProvider.id,
                    otpCode = otp
                )
            )
        }
        results
    }

    override suspend fun fetchMessageDetail(address: EmailAddress, messageId: String): EmailDetail = withContext(Dispatchers.IO) {
        val headers = mapOf("Authorization" to "Bearer ${address.tokenOrSid}")
        val response = NetworkClient.get("$baseUrl/messages/$messageId", headers)
        if (!response.isSuccessful) {
            throw IOException("Mail.tm fetch detail failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: throw IOException("Empty detail response")
        val json = JSONObject(jsonStr)

        val id = json.getString("id")
        val fromObj = json.optJSONObject("from")
        val senderAddress = fromObj?.optString("address") ?: "Unknown"
        val senderName = fromObj?.optString("name") ?: ""
        val fullSender = if (senderName.isNotBlank()) "$senderName <$senderAddress>" else senderAddress
        val subject = json.optString("subject", "No Subject")
        val text = json.optString("text", "")

        val htmlArray = json.optJSONArray("html")
        val html = if (htmlArray != null && htmlArray.length() > 0) {
            (0 until htmlArray.length()).joinToString("\n") { htmlArray.optString(it) }
        } else if (json.has("html") && !json.isNull("html")) {
            json.getString("html")
        } else {
            null
        }

        val ts = parseIsoTimestamp(json.optString("createdAt", ""))
        val combinedContent = "$subject\n$text\n${html ?: ""}"
        val otp = OtpExtractor.extract(subject, text.ifBlank { html ?: "" })
        val links = OtpExtractor.extractLinks(combinedContent)

        EmailDetail(
            id = id,
            sender = fullSender,
            recipient = address.address,
            subject = subject,
            textBody = text.ifBlank { (html ?: "").replace(Regex("<[^>]*>"), " ").trim() },
            htmlBody = html,
            timestamp = ts,
            providerId = this@MailTmProvider.id,
            extractedOtp = otp,
            extractedLinks = links,
            attachments = json.optJSONArray("attachments")?.let { array ->
                (0 until array.length()).mapNotNull { index ->
                    val item = array.optJSONObject(index) ?: return@mapNotNull null
                    val url = item.optString("downloadUrl")
                    if (url.isBlank()) return@mapNotNull null
                    EmailAttachment(item.optString("id"), item.optString("filename", "Attachment").ifBlank { "Attachment" }, item.optString("contentType", "application/octet-stream"), item.optLong("size", -1L), url)
                }
            }.orEmpty()
        )
    }

    override suspend fun deleteMessage(address: EmailAddress, messageId: String): Boolean = withContext(Dispatchers.IO) {
        val headers = mapOf("Authorization" to "Bearer ${address.tokenOrSid}")
        val response = NetworkClient.delete("$baseUrl/messages/$messageId", headers)
        response.isSuccessful
    }

    override suspend fun pingHealth(): ProviderStatus = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val response = NetworkClient.get("$baseUrl/domains")
            val latency = System.currentTimeMillis() - start
            if (response.isSuccessful) {
                val jsonStr = response.body?.string() ?: "{}"
                val json = JSONObject(jsonStr)
                val members = json.optJSONArray("hydra:member")
                val domainNames = mutableListOf<String>()
                if (members != null) {
                    for (i in 0 until members.length()) {
                        domainNames.add(members.getJSONObject(i).optString("domain"))
                    }
                }
                ProviderStatus(
                    providerId = id,
                    name = displayName,
                    isHealthy = true,
                    lastLatencyMs = latency,
                    lastChecked = System.currentTimeMillis(),
                    domainsSummary = domainNames.joinToString(", ").ifBlank { "api.mail.tm" }
                )
            } else {
                ProviderStatus(
                    providerId = id,
                    name = displayName,
                    isHealthy = false,
                    lastLatencyMs = latency,
                    lastChecked = System.currentTimeMillis(),
                    lastError = "HTTP ${response.code}"
                )
            }
        } catch (e: Exception) {
            ProviderStatus(
                providerId = id,
                name = displayName,
                isHealthy = false,
                lastLatencyMs = System.currentTimeMillis() - start,
                lastChecked = System.currentTimeMillis(),
                lastError = e.message ?: "Connection failed"
            )
        }
    }

    private fun parseIsoTimestamp(isoString: String): Long {
        if (isoString.isBlank()) return System.currentTimeMillis()
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.parse(isoString)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            try {
                val fallbackFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                fallbackFormat.timeZone = TimeZone.getTimeZone("UTC")
                fallbackFormat.parse(isoString)?.time ?: System.currentTimeMillis()
            } catch (e2: Exception) {
                System.currentTimeMillis()
            }
        }
    }
}
