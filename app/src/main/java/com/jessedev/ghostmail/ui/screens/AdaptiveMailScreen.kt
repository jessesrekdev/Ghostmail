package com.jessedev.ghostmail.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jessedev.ghostmail.R
import com.jessedev.ghostmail.Screen
import com.jessedev.ghostmail.HistoryScreen
import com.jessedev.ghostmail.ui.components.*
import com.jessedev.ghostmail.ui.theme.*
import com.jessedev.ghostmail.ui.viewmodel.MailViewModel

@Composable
fun AdaptiveMailScreen(viewModel: MailViewModel, screen: Screen, navigate: (Screen) -> Unit, isTv: Boolean, detailReturn: Screen = Screen.INBOX) {
    val address by viewModel.activeAddress.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val refreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val starred by viewModel.starredIds.collectAsStateWithLifecycle()
    val detail by viewModel.selectedDetail.collectAsStateWithLifecycle()
    val loading by viewModel.isLoadingDetail.collectAsStateWithLifecycle()
    val status by viewModel.statusMessage.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(false) }
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(isTv) { if (isTv) initialFocus.requestFocus() }
    val inset = if (isTv) 28.dp else 16.dp
    fun open(id: String) { viewModel.openMessage(id); navigate(Screen.DETAIL) }
    fun close() { viewModel.closeMessage(); navigate(detailReturn) }
    Row(Modifier.fillMaxSize().background(GhostBgVoid).safeDrawingPadding().padding(inset), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.width(if (isTv) 192.dp else 220.dp).fillMaxHeight().background(GhostBgSurface, RoundedCornerShape(20.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.ghost_mascot), "Ghost Mail", Modifier.size(if (isTv) 64.dp else 52.dp).align(Alignment.CenterHorizontally))
            Text("Ghost Mail", color = GhostTextPrimary, fontSize = if (isTv) 25.sp else 22.sp, fontWeight = FontWeight.Bold)
            Text(if (isTv) "TV edition" else "Your temporary inbox", color = GhostTextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            listOf(Screen.INBOX to "Inbox", Screen.HISTORY to "Email history", Screen.FAVORITES to "Favorite Mails", Screen.SETTINGS to "Settings").forEach { (target, title) ->
                val selected = screen == target || (screen == Screen.DETAIL && target == detailReturn) || (screen == Screen.ABOUT && target == Screen.SETTINGS)
                Button(
                    onClick = { if (target != Screen.INBOX || screen == Screen.DETAIL) viewModel.closeMessage(); navigate(target) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = if (isTv) 54.dp else 48.dp).then(if (target == Screen.INBOX) Modifier.focusRequester(initialFocus) else Modifier).ghostFocus(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (selected) GhostVioletDark else GhostBgSurfaceVariant, contentColor = GhostTextPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) { Text(title, fontSize = if (isTv) 17.sp else 15.sp) }
            }
            Spacer(Modifier.weight(1f))
            Text("JesseDev", color = GhostTextMuted, fontSize = 13.sp)
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
            val showReader = !isTv && maxWidth >= 940.dp
            val mailboxScreen = screen == Screen.INBOX || (screen == Screen.DETAIL && showReader && detailReturn == Screen.INBOX)
            AnimatedContent(targetState = if (mailboxScreen) Screen.INBOX else screen, transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) }, label = "wideFade") { target ->
                when (target) {
                    Screen.INBOX -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        LazyColumn(Modifier.weight(if (showReader) 0.9f else 1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            item {
                                Text("Inbox", color = GhostTextPrimary, fontSize = if (isTv) 30.sp else 26.sp, fontWeight = FontWeight.Bold)
                                Text(status ?: (address?.providerName ?: "Connecting…"), color = GhostTextSecondary, fontSize = 14.sp)
                            }
                            item {
                                GhostEmailCard(address, refreshing, { viewModel.copyToClipboard(it) }, { viewModel.generateNewInbox() }, { viewModel.refreshNow() })
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FilterChip(selected = !filter, onClick = { filter = false }, label = { Text("All · ${messages.size}") }, modifier = Modifier.ghostFocus())
                                    FilterChip(selected = filter, onClick = { filter = true }, label = { Text("Starred") }, modifier = Modifier.ghostFocus())
                                }
                            }
                            val visible = if (filter) messages.filter { it.id in starred } else messages
                            if (visible.isEmpty()) item {
                                Column(Modifier.fillMaxWidth().background(GhostBgSurface, RoundedCornerShape(18.dp)).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Image(painterResource(R.drawable.ghost_mascot), null, Modifier.size(100.dp))
                                    Text(if (filter) "No starred emails" else "Waiting for emails", color = GhostTextPrimary, fontSize = 20.sp)
                                    Text("New messages appear automatically.", color = GhostTextSecondary, fontSize = 14.sp)
                                }
                            }
                            items(visible, key = { it.id }) { message ->
                                GhostEmailItemCard(message, message.id in starred, { open(message.id) }, largeScreen = isTv)
                            }
                        }
                        if (showReader) {
                            Box(Modifier.weight(1.25f).fillMaxHeight().border(1.dp, GhostBorder, RoundedCornerShape(18.dp))) {
                                if (screen == Screen.DETAIL) EmailDetailScreen(detail, loading, { close() }, { viewModel.deleteMessage(it); close() }, { viewModel.toggleStar(it) }, { viewModel.copyToClipboard(it, "Verification Code") }, viewModel::saveAttachment)
                                else Text("Select an email to read it here", Modifier.align(Alignment.Center), color = GhostTextSecondary, fontSize = 17.sp)
                            }
                        }
                    }
                    Screen.DETAIL -> EmailDetailScreen(detail, loading, { close() }, { viewModel.deleteMessage(it); close() }, { viewModel.toggleStar(it) }, { viewModel.copyToClipboard(it, "Verification Code") }, viewModel::saveAttachment)
                    Screen.HISTORY -> HistoryScreen(viewModel, { navigate(Screen.INBOX) }, { open(it) })
                    Screen.SETTINGS -> DiagnosticsScreen(viewModel, { navigate(Screen.INBOX) }, { navigate(Screen.ABOUT) })
                    Screen.FAVORITES -> FavoriteMailsScreen(viewModel, { navigate(Screen.INBOX) }, { key -> viewModel.openFavorite(key); navigate(Screen.DETAIL) }, isTv)
                    Screen.ABOUT -> GhostAboutScreen { navigate(Screen.SETTINGS) }
                }
            }
        }
    }
}
