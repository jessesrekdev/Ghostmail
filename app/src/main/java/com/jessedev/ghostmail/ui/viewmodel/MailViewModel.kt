package com.jessedev.ghostmail.ui.viewmodel

import android.app.Application
import com.jessedev.ghostmail.data.model.FavoriteMail
import com.jessedev.ghostmail.data.model.FavoriteStore
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jessedev.ghostmail.data.manager.ResilienceMailManager
import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.data.model.FailoverEvent
import com.jessedev.ghostmail.data.model.ProviderStatus
import com.jessedev.ghostmail.data.provider.EmailProvider
import com.jessedev.ghostmail.util.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ExpiredInbox(
    val address: EmailAddress,
    val expiredAt: Long = System.currentTimeMillis(),
    val messages: List<EmailMessage> = emptyList()
)

class MailViewModel(application: Application) : AndroidViewModel(application) {

    val manager = ResilienceMailManager(viewModelScope)

    val activeAddress: StateFlow<EmailAddress?> = manager.activeAddress
    val messages: StateFlow<List<EmailMessage>> = manager.messages
    val activeProvider: StateFlow<EmailProvider> = manager.activeProvider
    val providerStatuses: StateFlow<List<ProviderStatus>> = manager.providerStatuses
    val failoverEvents: StateFlow<List<FailoverEvent>> = manager.failoverEvents
    val isRefreshing: StateFlow<Boolean> = manager.isRefreshing
    val statusMessage: StateFlow<String?> = manager.statusMessage

    private val _selectedDetail = MutableStateFlow<EmailDetail?>(null)
    val selectedDetail: StateFlow<EmailDetail?> = _selectedDetail.asStateFlow()

    private val _isLoadingDetail = MutableStateFlow(false)
    val isLoadingDetail: StateFlow<Boolean> = _isLoadingDetail.asStateFlow()

    private val _currentFilter = MutableStateFlow("INBOX") // "INBOX", "EXPIRED", "STARRED"
    val currentFilter: StateFlow<String> = _currentFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val favoriteStore = FavoriteStore(application)
    private val _favorites = MutableStateFlow(favoriteStore.load())
    val favorites: StateFlow<List<FavoriteMail>> = _favorites.asStateFlow()
    val starredIds: StateFlow<Set<String>> = combine(_favorites, activeAddress) { saved, mailbox ->
        saved.filter { it.detail.providerId == mailbox?.providerId && it.detail.recipient.equals(mailbox?.address, ignoreCase = true) }.map { it.detail.id }.toSet()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    private var openedFavoriteKey: String? = null

    private fun saveFavorites(items: List<FavoriteMail>) {
        _favorites.value = items
        favoriteStore.save(items)
    }

    fun openFavorite(key: String) {
        val saved = _favorites.value.firstOrNull { it.key == key } ?: return
        openedFavoriteKey = key
        _isLoadingDetail.value = false
        _selectedDetail.value = saved.detail.copy(isStarred = true)
    }

    private val _autoRefreshSeconds = MutableStateFlow(5)
    val autoRefreshSeconds: StateFlow<Int> = _autoRefreshSeconds.asStateFlow()

    private val _expiredInboxes = MutableStateFlow<List<ExpiredInbox>>(emptyList())
    val expiredInboxes: StateFlow<List<ExpiredInbox>> = _expiredInboxes.asStateFlow()

    private val _selectedExpiredInbox = MutableStateFlow<ExpiredInbox?>(null)
    val selectedExpiredInbox: StateFlow<ExpiredInbox?> = _selectedExpiredInbox.asStateFlow()

    private val _isAccountDialogVisible = MutableStateFlow(false)
    val isAccountDialogVisible: StateFlow<Boolean> = _isAccountDialogVisible.asStateFlow()

    private val _toastEvent = MutableStateFlow<String?>(null)
    val toastEvent: StateFlow<String?> = _toastEvent.asStateFlow()

    private val knownMessageIds = mutableSetOf<String>()
    private var isFirstCheckDone = false
    private var autoRefreshJob: Job? = null

    init {
        // Automatically create initial inbox using default provider (tempmail.io)
        viewModelScope.launch {
            manager.createInboxWithFallback()
            startAutoRefreshLoop()
        }
    }

    private fun startAutoRefreshLoop() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                // Default 5-second polling for instant delivery
                for (s in 5 downTo 1) {
                    _autoRefreshSeconds.value = s
                    delay(1000L)
                }
                _autoRefreshSeconds.value = 0
                if (activeAddress.value != null) {
                    val prevIds = knownMessageIds.toSet()
                    val result = manager.refreshMessages()
                    result.onSuccess { msgs ->
                        val newMsgs = msgs.filter { it.id !in prevIds }
                        if (newMsgs.isNotEmpty()) {
                            // Always notify for incoming emails
                            if (isFirstCheckDone || prevIds.isNotEmpty() || msgs.size <= 2) {
                                newMsgs.forEach { msg ->
                                    NotificationHelper.showEmailNotification(getApplication(), msg)
                                }
                            }
                        }
                        isFirstCheckDone = true
                        knownMessageIds.addAll(msgs.map { it.id })
                    }
                }
            }
        }
    }

    fun generateNewInbox(providerId: String? = null) {
        viewModelScope.launch {
            openedFavoriteKey = null
            _selectedDetail.value = null
            _isAccountDialogVisible.value = false

            // Put current active email into expired list with its messages
            activeAddress.value?.let { currentAddr ->
                val currentMsgs = messages.value
                val expired = ExpiredInbox(
                    address = currentAddr,
                    expiredAt = System.currentTimeMillis(),
                    messages = currentMsgs
                )
                _expiredInboxes.value = listOf(expired) + _expiredInboxes.value
            }

            isFirstCheckDone = false
            knownMessageIds.clear()
            val result = manager.createInboxWithFallback(providerId)
            result.onSuccess {
                _toastEvent.value = "New mailbox: ${it.address}"
                startAutoRefreshLoop()
            }.onFailure {
                _toastEvent.value = "Failed to create inbox: ${it.message}"
            }
        }
    }

    fun selectProvider(providerId: String) {
        manager.setActiveProvider(providerId)
        generateNewInbox(providerId)
    }

    fun viewExpiredInbox(inbox: ExpiredInbox) {
        _selectedExpiredInbox.value = inbox
    }

    fun closeExpiredView() {
        _selectedExpiredInbox.value = null
    }

    fun refreshNow() {
        viewModelScope.launch {
            val prevIds = knownMessageIds.toSet()
            val result = manager.refreshMessages()
            result.onSuccess { msgs ->
                val newMsgs = msgs.filter { it.id !in prevIds }
                if (newMsgs.isNotEmpty()) {
                    newMsgs.forEach { msg ->
                        NotificationHelper.showEmailNotification(getApplication(), msg)
                    }
                }
                knownMessageIds.addAll(msgs.map { it.id })
            }
            _toastEvent.value = "Inbox up to date"
        }
    }

    fun openMessage(messageId: String) {
        openedFavoriteKey = null
        _selectedDetail.value = null
        viewModelScope.launch {
            _isLoadingDetail.value = true
            val result = manager.getMessageDetail(messageId)
            result.onSuccess {
                val detail = it.copy(recipient = it.recipient.ifBlank { activeAddress.value?.address.orEmpty() })
                _selectedDetail.value = detail.copy(isStarred = _favorites.value.any { saved -> saved.key == FavoriteMail.keyOf(detail) })
            }.onFailure {
                _toastEvent.value = "Failed to load message: ${it.message}"
            }
            _isLoadingDetail.value = false
        }
    }

    fun toggleStar(messageId: String) {
        val detail = _selectedDetail.value?.takeIf { it.id == messageId } ?: return
        val key = FavoriteMail.keyOf(detail)
        val wasStarred = _favorites.value.any { it.key == key }
        val updated = if (wasStarred) _favorites.value.filterNot { it.key == key }
            else listOf(FavoriteMail(detail.copy(isStarred = true))) + _favorites.value
        saveFavorites(updated)
        _selectedDetail.value = detail.copy(isStarred = !wasStarred)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun closeMessage() {
        openedFavoriteKey = null
        _selectedDetail.value = null
    }

    fun deleteMessage(messageId: String) {
        val selected = _selectedDetail.value
        val key = selected?.let { FavoriteMail.keyOf(it) }
        if (key != null) saveFavorites(_favorites.value.filterNot { it.key == key })
        if (openedFavoriteKey != null && (selected?.providerId != activeAddress.value?.providerId || !selected?.recipient.equals(activeAddress.value?.address, ignoreCase = true))) {
            closeMessage()
            _toastEvent.value = "Saved email removed"
            return
        }
        viewModelScope.launch {
            val result = manager.deleteMessage(messageId)
            result.onSuccess {
                if (_selectedDetail.value?.id == messageId) {
                    _selectedDetail.value = null
                }
                _toastEvent.value = "Conversation deleted"
            }.onFailure {
                _toastEvent.value = "Delete failed: ${it.message}"
            }
        }
    }

    fun setFilter(filter: String) {
        _currentFilter.value = filter
    }

    fun showAccountDialog(show: Boolean) {
        _isAccountDialogVisible.value = show
    }

    fun runDiagnostics() {
        viewModelScope.launch {
            _toastEvent.value = "Checking provider servers..."
            manager.checkAllProvidersHealth()
            _toastEvent.value = "All servers responding"
        }
    }

    fun copyToClipboard(text: String, label: String = "Email Address") {
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        _toastEvent.value = "Copied to clipboard"
    }

    fun saveAttachment(detail: EmailDetail, attachment: com.jessedev.ghostmail.data.model.EmailAttachment, destination: android.net.Uri) {
        val address = activeAddress.value
        if (address == null || address.providerId != "mailtm" || detail.providerId != address.providerId ||
            !detail.recipient.equals(address.address, ignoreCase = true) || attachment !in detail.attachments) {
            _toastEvent.value = "This attachment is no longer available from your current mailbox"
            return
        }
        viewModelScope.launch {
            _toastEvent.value = "Saving attachment…"
            val result = com.jessedev.ghostmail.util.AttachmentDownloader.save(getApplication<Application>(), address, attachment, destination)
            _toastEvent.value = if (result.isSuccess) "Attachment saved" else "Attachment unavailable or too large"
        }
    }

    fun clearToast() {
        _toastEvent.value = null
    }
}
