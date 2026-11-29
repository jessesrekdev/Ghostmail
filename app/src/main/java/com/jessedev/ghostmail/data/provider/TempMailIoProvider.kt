package com.jessedev.ghostmail.data.provider

import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.data.model.ProviderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class TempMailIoProvider : EmailProvider {
    override val id: String = "tempmailio"
    override val displayName: String = "Temp-Mail.io"
    override val description: String = "Clean secondary fallback provider with rich HTML email support"
    override val priority: Int = 4

    private val baseUrl = "https://api.internal.temp-mail.io/api/v3"

    private val cachedDetails = mutableMapOf<String, EmailDetail>()

    override suspend fun createInbox(): EmailAddress = withContext(Dispatchers.IO) {
        val body = """{"min_name_length": 10, "max_name_length": 10}"""
        val response = NetworkClient.post("$baseUrl/email/new", body)
        if (!response.isSuccessful) {
            throw IOException("Temp-Mail.io inbox creation failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: throw IOException("Empty response from Temp-Mail.io")
        val json = JSONObject(jsonStr)

        val email = json.getString("email")
        val token = json.getString("token")

        EmailAddress(
            address = email,
            providerId = id,
            providerName = displayName,
            tokenOrSid = token,
            createdAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 3600_000L
        )
    }

    override suspend fun fetchMessages(address: EmailAddress): List<EmailMessage> = withContext(Dispatchers.IO) {
        val url = "$baseUrl/email/${address.address}/messages"
        val response = NetworkClient.get(url)
        if (!response.isSuccessful) {
            throw IOException("Temp-Mail.io fetch messages failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string()?.trim() ?: return@withContext emptyList()
        if (jsonStr.isEmpty() || jsonStr == "[]") return@withContext emptyList()

        val jsonArray = JSONArray(jsonStr)
        val results = mutableListOf<EmailMessage>()

        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            val id = item.optString("id", "tmio_$i")
            val from = item.optString("from", "Unknown")
            val to = item.optString("to", address.address)
            val subject = item.optString("subject", "No Subject")
            val textBody = item.optString("body_text", "")
            val htmlBody = if (item.has("body_html") && !item.isNull("body_html")) item.getString("body_html") else null
            val createdAt = item.optString("created_at", "")
            val ts = parseTimestamp(createdAt)

            val otp = OtpExtractor.extract(subject, textBody.ifBlank { htmlBody ?: "" })
            val links = OtpExtractor.extractLinks("$subject\n$textBody\n${htmlBody ?: ""}")

            cachedDetails[id] = EmailDetail(
                id = id,
                sender = from,
                recipient = to,
                subject = subject,
                textBody = textBody.ifBlank { (htmlBody ?: "").replace(Regex("<[^>]*>"), " ").trim() },
                htmlBody = htmlBody,
                timestamp = ts,
                providerId = this@TempMailIoProvider.id,
                extractedOtp = otp,
                extractedLinks = links
            )

            results.add(
                EmailMessage(
                    id = id,
                    sender = from,
                    recipient = to,
                    subject = subject,
                    excerpt = textBody.take(120).ifBlank { "No preview text" },
                    timestamp = ts,
                    isRead = false,
                    providerId = this@TempMailIoProvider.id,
                    otpCode = otp
                )
            )
        }
        results
    }

    override suspend fun fetchMessageDetail(address: EmailAddress, messageId: String): EmailDetail = withContext(Dispatchers.IO) {
        cachedDetails[messageId] ?: run {
            fetchMessages(address)
            cachedDetails[messageId] ?: throw IOException("Message $messageId not found in Temp-Mail.io cache")
        }
    }

    override suspend fun deleteMessage(address: EmailAddress, messageId: String): Boolean {
        cachedDetails.remove(messageId)
        return true
    }

    override suspend fun pingHealth(): ProviderStatus = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val body = """{"min_name_length": 8, "max_name_length": 8}"""
            val response = NetworkClient.post("$baseUrl/email/new", body)
            val latency = System.currentTimeMillis() - start
            if (response.isSuccessful) {
                val jsonStr = response.body?.string() ?: "{}"
                val json = JSONObject(jsonStr)
                val domain = json.optString("email", "").substringAfter("@", "temp-mail.io")
                ProviderStatus(
                    providerId = id,
                    name = displayName,
                    isHealthy = true,
                    lastLatencyMs = latency,
                    lastChecked = System.currentTimeMillis(),
                    domainsSummary = "@$domain"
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

    private fun parseTimestamp(isoString: String): Long {
        if (isoString.isBlank()) return System.currentTimeMillis()
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.US)
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.parse(isoString)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            try {
                val fallbackFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
                fallbackFormat.timeZone = TimeZone.getTimeZone("UTC")
                fallbackFormat.parse(isoString)?.time ?: System.currentTimeMillis()
            } catch (e2: Exception) {
                System.currentTimeMillis()
            }
        }
    }
}
