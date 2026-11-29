package com.jessedev.ghostmail.data.provider

import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.data.model.ProviderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException

class TempMailLolProvider : EmailProvider {
    override val id: String = "tempmaillol"
    override val displayName: String = "TempMail.lol"
    override val description: String = "Ultra-fast modern JSON API with instant mail delivery"
    override val priority: Int = 3

    private val baseUrl = "https://api.tempmail.lol/v2"

    // Cache latest fetched emails for detail retrieval
    private val cachedDetails = mutableMapOf<String, EmailDetail>()

    override suspend fun createInbox(): EmailAddress = withContext(Dispatchers.IO) {
        val response = NetworkClient.post("$baseUrl/inbox/create", "{}")
        if (!response.isSuccessful) {
            throw IOException("TempMail.lol inbox creation failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: throw IOException("Empty response from TempMail.lol")
        val json = JSONObject(jsonStr)

        val address = json.getString("address")
        val token = json.getString("token")

        EmailAddress(
            address = address,
            providerId = id,
            providerName = displayName,
            tokenOrSid = token,
            createdAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 3600_000L // 1 hour
        )
    }

    override suspend fun fetchMessages(address: EmailAddress): List<EmailMessage> = withContext(Dispatchers.IO) {
        val url = "$baseUrl/inbox?token=${address.tokenOrSid}"
        val response = NetworkClient.get(url)
        if (!response.isSuccessful) {
            throw IOException("TempMail.lol fetch inbox failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: return@withContext emptyList()
        val json = JSONObject(jsonStr)
        val emailsArray = json.optJSONArray("emails") ?: return@withContext emptyList()

        val results = mutableListOf<EmailMessage>()
        for (i in 0 until emailsArray.length()) {
            val item = emailsArray.getJSONObject(i)
            val from = item.optString("from", "Unknown")
            val to = item.optString("to", address.address)
            val subject = item.optString("subject", "No Subject")
            val body = item.optString("body", "")
            val html = if (item.has("html") && !item.isNull("html")) item.getString("html") else null
            val dateSeconds = item.optLong("date", System.currentTimeMillis() / 1000)
            val timestamp = if (dateSeconds < 100000000000L) dateSeconds * 1000 else dateSeconds
            val id = "lol_${address.tokenOrSid.take(6)}_$i"

            val otp = OtpExtractor.extract(subject, body.ifBlank { html ?: "" })
            val links = OtpExtractor.extractLinks("$subject\n$body\n${html ?: ""}")

            // Cache detail for instant view
            cachedDetails[id] = EmailDetail(
                id = id,
                sender = from,
                recipient = to,
                subject = subject,
                textBody = body.ifBlank { (html ?: "").replace(Regex("<[^>]*>"), " ").trim() },
                htmlBody = html,
                timestamp = timestamp,
                providerId = this@TempMailLolProvider.id,
                extractedOtp = otp,
                extractedLinks = links
            )

            results.add(
                EmailMessage(
                    id = id,
                    sender = from,
                    recipient = to,
                    subject = subject,
                    excerpt = body.take(120).ifBlank { "No preview text" },
                    timestamp = timestamp,
                    isRead = false,
                    providerId = this@TempMailLolProvider.id,
                    otpCode = otp
                )
            )
        }
        results
    }

    override suspend fun fetchMessageDetail(address: EmailAddress, messageId: String): EmailDetail = withContext(Dispatchers.IO) {
        cachedDetails[messageId] ?: run {
            fetchMessages(address)
            cachedDetails[messageId] ?: throw IOException("Message $messageId not found in TempMail.lol cache")
        }
    }

    override suspend fun deleteMessage(address: EmailAddress, messageId: String): Boolean {
        cachedDetails.remove(messageId)
        return true
    }

    override suspend fun pingHealth(): ProviderStatus = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val response = NetworkClient.post("$baseUrl/inbox/create", "{}")
            val latency = System.currentTimeMillis() - start
            if (response.isSuccessful) {
                val jsonStr = response.body?.string() ?: "{}"
                val json = JSONObject(jsonStr)
                val domain = json.optString("address", "").substringAfter("@", "tempmail.lol")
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
}
