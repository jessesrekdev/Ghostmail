package com.jessedev.ghostmail.data.manager

import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.data.model.FailoverEvent
import com.jessedev.ghostmail.data.model.ProviderStatus
import com.jessedev.ghostmail.data.provider.EmailProvider
import com.jessedev.ghostmail.data.provider.GuerrillaMailProvider
import com.jessedev.ghostmail.data.provider.MailTmProvider
import com.jessedev.ghostmail.data.provider.TempMailIoProvider
import com.jessedev.ghostmail.data.provider.TempMailLolProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResilienceMailManager(
    private val scope: CoroutineScope
) {
    // Registered verified working providers: TempMail.io is default
    val providers: List<EmailProvider> = listOf(
        TempMailIoProvider(),
        MailTmProvider(),
        TempMailLolProvider(),
        GuerrillaMailProvider()
    )

    private val _activeProvider = MutableStateFlow<EmailProvider>(providers.first())
    val activeProvider: StateFlow<EmailProvider> = _activeProvider.asStateFlow()

    private val _activeAddress = MutableStateFlow<EmailAddress?>(null)
    val activeAddress: StateFlow<EmailAddress?> = _activeAddress.asStateFlow()

    private val _messages = MutableStateFlow<List<EmailMessage>>(emptyList())
    val messages: StateFlow<List<EmailMessage>> = _messages.asStateFlow()

    private val _providerStatuses = MutableStateFlow<List<ProviderStatus>>(emptyList())
    val providerStatuses: StateFlow<List<ProviderStatus>> = _providerStatuses.asStateFlow()

    private val _failoverEvents = MutableStateFlow<List<FailoverEvent>>(emptyList())
    val failoverEvents: StateFlow<List<FailoverEvent>> = _failoverEvents.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var consecutiveErrors = 0

    init {
        // Run initial diagnostics in background
        scope.launch {
            checkAllProvidersHealth()
        }
    }

    fun setActiveProvider(providerId: String) {
        val provider = providers.firstOrNull { it.id == providerId } ?: return
        _activeProvider.value = provider
    }

    private var deletedIds = mutableSetOf<String>()

    /**
     * Creates an inbox with automatic failover across providers if the primary fails.
     */
    suspend fun createInboxWithFallback(preferredProviderId: String? = null): Result<EmailAddress> = withContext(Dispatchers.IO) {
        val startProvider = if (preferredProviderId != null) {
            providers.firstOrNull { it.id == preferredProviderId } ?: _activeProvider.value
        } else {
            _activeProvider.value
        }

        val queue = mutableListOf<EmailProvider>().apply {
            add(startProvider)
            addAll(providers.filter { it.id != startProvider.id })
        }

        var lastError: Throwable? = null

        for (i in 0 until queue.size) {
            val provider = queue[i]
            try {
                _statusMessage.value = "Connecting to ${provider.displayName}..."
                val address = provider.createInbox()
                _activeProvider.value = provider
                _activeAddress.value = address
                _messages.value = emptyList()
                consecutiveErrors = 0
                _statusMessage.value = null
                return@withContext Result.success(address)
            } catch (e: Exception) {
                lastError = e
                val nextProvider = queue.getOrNull(i + 1)
                if (nextProvider != null) {
                    val event = FailoverEvent(
                        failedProviderName = provider.displayName,
                        newProviderName = nextProvider.displayName,
                        reason = e.message ?: "Connection timeout or service unavailable"
                    )
                    _failoverEvents.value = listOf(event) + _failoverEvents.value
                    _statusMessage.value = "Fell back from ${provider.displayName} to ${nextProvider.displayName}"
                }
            }
        }

        _statusMessage.value = "All providers temporarily unavailable"
        Result.failure(lastError ?: Exception("Failed to create temporary mailbox across all providers"))
    }

    /**
     * Polls incoming messages for the active inbox.
     * If repeated failures occur, flags a warning or offers failover.
     */
    suspend fun refreshMessages(): Result<List<EmailMessage>> = withContext(Dispatchers.IO) {
        val address = _activeAddress.value ?: return@withContext Result.failure(IllegalStateException("No active mailbox"))
        val provider = providers.firstOrNull { it.id == address.providerId } ?: _activeProvider.value

        _isRefreshing.value = true
        try {
            val fetched = provider.fetchMessages(address).filter { it.id !in deletedIds }
            _messages.value = fetched
            consecutiveErrors = 0
            _isRefreshing.value = false
            Result.success(fetched)
        } catch (e: Exception) {
            consecutiveErrors++
            _isRefreshing.value = false
            Result.failure(e)
        }
    }

    /**
     * Fetches complete message detail (body text, html, attachments, extracted OTPs).
     */
    suspend fun getMessageDetail(messageId: String): Result<EmailDetail> = withContext(Dispatchers.IO) {
        val address = _activeAddress.value ?: return@withContext Result.failure(IllegalStateException("No active mailbox"))
        val provider = providers.firstOrNull { it.id == address.providerId } ?: _activeProvider.value
        try {
            val detail = provider.fetchMessageDetail(address, messageId)
            // Mark as read locally
            _messages.value = _messages.value.map {
                if (it.id == messageId) it.copy(isRead = true) else it
            }
            Result.success(detail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deletes a message from the active inbox.
     */
    suspend fun deleteMessage(messageId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        deletedIds.add(messageId)
        _messages.value = _messages.value.filter { it.id != messageId }
        val address = _activeAddress.value ?: return@withContext Result.success(true)
        val provider = providers.firstOrNull { it.id == address.providerId } ?: _activeProvider.value
        try {
            provider.deleteMessage(address, messageId)
        } catch (_: Exception) {}
        Result.success(true)
    }

    /**
     * Pings all providers in parallel to report live latency and health metrics.
     */
    suspend fun checkAllProvidersHealth(): List<ProviderStatus> = withContext(Dispatchers.IO) {
        val deferred = providers.map { provider ->
            async { provider.pingHealth() }
        }
        val statuses = deferred.awaitAll()
        _providerStatuses.value = statuses
        statuses
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
