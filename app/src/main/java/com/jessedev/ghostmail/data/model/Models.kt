package com.jessedev.ghostmail.data.model

data class EmailAddress(
    val address: String,
    val providerId: String,
    val providerName: String,
    val tokenOrSid: String,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long? = null,
    val customData: Map<String, String> = emptyMap()
)

data class EmailMessage(
    val id: String,
    val sender: String,
    val recipient: String,
    val subject: String,
    val excerpt: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val isStarred: Boolean = false,
    val providerId: String,
    val otpCode: String? = null
)

data class EmailDetail(
    val id: String,
    val sender: String,
    val recipient: String,
    val subject: String,
    val textBody: String,
    val htmlBody: String? = null,
    val timestamp: Long,
    val isStarred: Boolean = false,
    val providerId: String,
    val extractedOtp: String? = null,
    val extractedLinks: List<String> = emptyList(),
    val attachments: List<EmailAttachment> = emptyList()
)

data class EmailAttachment(
    val id: String,
    val filename: String,
    val contentType: String,
    val size: Long,
    val downloadUrl: String
)

data class ProviderStatus(
    val providerId: String,
    val name: String,
    val isHealthy: Boolean,
    val lastLatencyMs: Long = 0L,
    val lastChecked: Long = 0L,
    val lastError: String? = null,
    val domainsSummary: String = ""
)

data class FailoverEvent(
    val timestamp: Long = System.currentTimeMillis(),
    val failedProviderName: String,
    val newProviderName: String,
    val reason: String
)
