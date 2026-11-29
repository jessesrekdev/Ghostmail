package com.jessedev.ghostmail.data.provider

import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.data.model.ProviderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException

class GuerrillaMailProvider : EmailProvider {
    override val id: String = "guerrillamail"
    override val displayName: String = "Guerrilla Mail"
    override val description: String = "Instant zero-config ephemeral inboxes with custom alias support"
    override val priority: Int = 1

    private val baseUrl = "https://api.guerrillamail.com/ajax.php"

    override suspend fun createInbox(): EmailAddress = withContext(Dispatchers.IO) {
        val response = NetworkClient.get("$baseUrl?f=get_email_address")
        if (!response.isSuccessful) {
            throw IOException("GuerrillaMail failed with HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: throw IOException("Empty response from GuerrillaMail")
        val json = JSONObject(jsonStr)

        val address = json.getString("email_addr")
        val sidToken = json.getString("sid_token")
        val timestamp = json.optLong("email_timestamp", System.currentTimeMillis() / 1000) * 1000
        val alias = json.optString("alias", "")

        EmailAddress(
            address = address,
            providerId = id,
            providerName = displayName,
            tokenOrSid = sidToken,
            createdAt = timestamp,
            expiresAt = timestamp + 3600_000L, // 1 hour lifetime
            customData = mapOf("alias" to alias)
        )
    }

    override suspend fun fetchMessages(address: EmailAddress): List<EmailMessage> = withContext(Dispatchers.IO) {
        val url = "$baseUrl?f=get_email_list&offset=0&sid_token=${address.tokenOrSid}"
        val response = NetworkClient.get(url)
        if (!response.isSuccessful) {
            throw IOException("GuerrillaMail fetch failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: return@withContext emptyList()
        val json = JSONObject(jsonStr)
        val listArray = json.optJSONArray("list") ?: return@withContext emptyList()

        val results = mutableListOf<EmailMessage>()
        for (i in 0 until listArray.length()) {
            val item = listArray.getJSONObject(i)
            val mailId = item.optString("mail_id", i.toString())
            val from = item.optString("mail_from", "Unknown")
            val subject = item.optString("mail_subject", "No Subject")
            val excerpt = item.optString("mail_excerpt", "")
            val ts = item.optLong("mail_timestamp", System.currentTimeMillis() / 1000) * 1000
            val isRead = item.optInt("mail_read", 0) == 1
            val body = item.optString("mail_body", excerpt)
            val otp = OtpExtractor.extract(subject, body)

            results.add(
                EmailMessage(
                    id = mailId,
                    sender = from,
                    recipient = address.address,
                    subject = subject,
                    excerpt = excerpt.ifBlank { body.take(120) },
                    timestamp = if (ts > 0) ts else System.currentTimeMillis(),
                    isRead = isRead,
                    providerId = id,
                    otpCode = otp
                )
            )
        }
        results
    }

    override suspend fun fetchMessageDetail(address: EmailAddress, messageId: String): EmailDetail = withContext(Dispatchers.IO) {
        val url = "$baseUrl?f=fetch_email&email_id=$messageId&sid_token=${address.tokenOrSid}"
        val response = NetworkClient.get(url)
        if (!response.isSuccessful) {
            throw IOException("GuerrillaMail fetch_email failed: HTTP ${response.code}")
        }
        val jsonStr = response.body?.string() ?: throw IOException("Empty detail response")
        val json = JSONObject(jsonStr)

        val subject = json.optString("mail_subject", "No Subject")
        val from = json.optString("mail_from", "Unknown")
        val recipient = json.optString("mail_recipient", address.address)
        val body = json.optString("mail_body", "")
        val ts = json.optLong("mail_timestamp", System.currentTimeMillis() / 1000) * 1000
        val otp = OtpExtractor.extract(subject, body)
        val links = OtpExtractor.extractLinks(body)

        val isHtml = body.contains("<html", ignoreCase = true) || body.contains("<div", ignoreCase = true) || body.contains("<p>", ignoreCase = true)

        EmailDetail(
            id = messageId,
            sender = from,
            recipient = recipient,
            subject = subject,
            textBody = if (isHtml) body.replace(Regex("<[^>]*>"), " ").trim() else body,
            htmlBody = if (isHtml) body else null,
            timestamp = if (ts > 0) ts else System.currentTimeMillis(),
            providerId = id,
            extractedOtp = otp,
            extractedLinks = links
        )
    }

    override suspend fun deleteMessage(address: EmailAddress, messageId: String): Boolean = withContext(Dispatchers.IO) {
        val url = "$baseUrl?f=del_email&email_ids[]=$messageId&sid_token=${address.tokenOrSid}"
        val response = NetworkClient.get(url)
        response.isSuccessful
    }

    override suspend fun pingHealth(): ProviderStatus = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val response = NetworkClient.get("$baseUrl?f=get_email_address")
            val latency = System.currentTimeMillis() - start
            if (response.isSuccessful) {
                ProviderStatus(
                    providerId = id,
                    name = displayName,
                    isHealthy = true,
                    lastLatencyMs = latency,
                    lastChecked = System.currentTimeMillis(),
                    domainsSummary = "guerrillamail.com, sharklasers.com, guerrillamailblock.com"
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
