package com.jessedev.ghostmail.data.provider

import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.data.model.ProviderStatus

interface EmailProvider {
    val id: String
    val displayName: String
    val description: String
    val priority: Int

    suspend fun createInbox(): EmailAddress
    suspend fun fetchMessages(address: EmailAddress): List<EmailMessage>
    suspend fun fetchMessageDetail(address: EmailAddress, messageId: String): EmailDetail
    suspend fun deleteMessage(address: EmailAddress, messageId: String): Boolean
    suspend fun pingHealth(): ProviderStatus
}
