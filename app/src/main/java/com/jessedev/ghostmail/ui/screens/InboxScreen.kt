package com.jessedev.ghostmail.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jessedev.ghostmail.R
import com.jessedev.ghostmail.ui.components.GhostCategoryTabs
import com.jessedev.ghostmail.ui.components.GhostEmailCard
import com.jessedev.ghostmail.ui.components.GhostEmailItemCard
import com.jessedev.ghostmail.ui.components.GhostExpiredInboxCard
import com.jessedev.ghostmail.ui.components.GhostHeroHeader
import com.jessedev.ghostmail.ui.components.GhostTopBar
import com.jessedev.ghostmail.ui.theme.*
import com.jessedev.ghostmail.ui.viewmodel.MailViewModel

@Composable
fun InboxScreen(
    viewModel: MailViewModel,
    onOpenDrawer: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onSelectMessage: (String) -> Unit,
    onTabSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val address by viewModel.activeAddress.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val currentFilter by viewModel.currentFilter.collectAsState()
    val starredIds by viewModel.starredIds.collectAsState()
    val expiredInboxes by viewModel.expiredInboxes.collectAsState()

    // Filter messages based on category tab
    val filteredMessages = messages.filter { msg ->
        when (currentFilter) {
            "STARRED" -> starredIds.contains(msg.id)
            else -> true
        }
    }

    Scaffold(
        containerColor = GhostBgVoid,
        topBar = {
            GhostTopBar(
                onMenuClick = onOpenDrawer
            )
        }
        // Bottom navigation buttons removed as requested by user
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Mascot Header
            item {
                GhostHeroHeader()
            }

            // Temporary Email Glass Card:
            // - Raised tactile email container with shadow
            // - [New Email] (no icon)
            // - [Refresh] (color filling loading animation, no icon)
            item {
                GhostEmailCard(
                    activeAddress = address,
                    isRefreshing = isRefreshing,
                    onCopy = { viewModel.copyToClipboard(it) },
                    onNewEmail = { viewModel.generateNewInbox() },
                    onRefresh = { viewModel.refreshNow() }
                )
            }

            // Category Tabs: [Inbox (count)], [Expired (count)]
            item {
                GhostCategoryTabs(
                    selectedTab = currentFilter,
                    inboxCount = messages.size,
                    expiredCount = expiredInboxes.size,
                    onTabSelected = { tab ->
                        viewModel.setFilter(tab)
                    }
                )
            }

            // Content based on selected tab: EXPIRED vs INBOX
            if (currentFilter == "EXPIRED") {
                if (expiredInboxes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(GhostBgCard)
                                        .border(1.dp, GhostBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = GhostViolet,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "No expired inboxes yet",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GhostTextPrimary
                                )
                                Text(
                                    text = "When you click 'New Email' above, your previous\ninbox and all its received emails will be archived here.",
                                    fontSize = 13.sp,
                                    color = GhostTextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = expiredInboxes,
                        key = { it.address.address + it.expiredAt }
                    ) { expired ->
                        GhostExpiredInboxCard(
                            inbox = expired,
                            onClick = {
                                viewModel.viewExpiredInbox(expired)
                                onTabSelected("HISTORY")
                            }
                        )
                    }
                }
            } else {
                // INBOX TAB:
                if (filteredMessages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(GhostBgCard)
                                        .border(1.dp, GhostBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        tint = GhostViolet,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "Inbox is waiting for emails",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GhostTextPrimary
                                )
                                Text(
                                    text = "Send an email to your temporary address above.\nGhostMail checks for updates every 5 seconds.",
                                    fontSize = 13.sp,
                                    color = GhostTextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = filteredMessages,
                        key = { it.id }
                    ) { msg ->
                        GhostEmailItemCard(
                            message = msg,
                            isStarred = starredIds.contains(msg.id),
                            onClick = { onSelectMessage(msg.id) }
                        )
                    }
                }
            }
        }
    }
}
