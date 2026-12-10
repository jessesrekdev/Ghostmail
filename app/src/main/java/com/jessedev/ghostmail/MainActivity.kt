package com.jessedev.ghostmail

import com.jessedev.ghostmail.ui.components.ghostFocus

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.jessedev.ghostmail.util.NotificationHelper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import android.content.Intent
import com.jessedev.ghostmail.ui.screens.AdaptiveMailScreen
import com.jessedev.ghostmail.ui.screens.GhostAboutScreen
import com.jessedev.ghostmail.ui.screens.FavoriteMailsScreen
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jessedev.ghostmail.ui.components.GhostDrawerContent
import com.jessedev.ghostmail.ui.components.GhostEmailItemCard
import com.jessedev.ghostmail.ui.components.GhostExpiredInboxCard
import com.jessedev.ghostmail.ui.screens.DiagnosticsScreen
import com.jessedev.ghostmail.ui.screens.EmailDetailScreen
import com.jessedev.ghostmail.ui.screens.InboxScreen
import com.jessedev.ghostmail.ui.theme.*
import com.jessedev.ghostmail.ui.viewmodel.MailViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MailViewModel by viewModels()
    private var hasRequestedPermission = false
    private var notificationMessageId by mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        notificationMessageId = intent.getStringExtra("MESSAGE_ID")
    }

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        notificationMessageId = intent?.getStringExtra("MESSAGE_ID")

        // Create notification channel immediately
        NotificationHelper.createNotificationChannel(this)

        // Request notification permission once on Android 13+ (API 33+)
        if (!hasRequestedPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasRequestedPermission = true
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            GhostMailTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = GhostBgVoid
                ) {
                    GhostMailApp(
                        viewModel = viewModel,
                        initialMessageId = notificationMessageId,
                        onExit = { finish() }
                    )
                }
            }
        }
    }
}

enum class Screen {
    INBOX,
    DETAIL,
    HISTORY,
    SETTINGS,
    ABOUT,
    FAVORITES
}

@Composable
fun GhostMailApp(
    viewModel: MailViewModel,
    initialMessageId: String? = null,
    onExit: () -> Unit = {}
) {
    var currentScreen by remember { mutableStateOf(Screen.INBOX) }
    var detailReturn by remember { mutableStateOf(Screen.INBOX) }
    val selectedDetail by viewModel.selectedDetail.collectAsState()
    val isLoadingDetail by viewModel.isLoadingDetail.collectAsState()
    val toastMessage by viewModel.toastEvent.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Handle initial notification intent
    LaunchedEffect(initialMessageId) {
        if (!initialMessageId.isNullOrEmpty()) {
            detailReturn = Screen.INBOX
            viewModel.openMessage(initialMessageId)
            currentScreen = Screen.DETAIL
        }
    }

    // Handle toast events
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(
                viewModel.getApplication(),
                it,
                Toast.LENGTH_SHORT
            ).show()
            viewModel.clearToast()
        }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    if (showExitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit Ghost Mail?", color = GhostTextPrimary) },
            text = { Text("Are you sure you want to exit the app?", color = GhostTextSecondary) },
            containerColor = GhostBgSurface,
            shape = RoundedCornerShape(20.dp),
            confirmButton = { androidx.compose.material3.Button(onClick = { showExitDialog = false; onExit() }, colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = GhostViolet)) { Text("Exit", color = GhostTextPrimary) } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showExitDialog = false }) { Text("Cancel", color = GhostVioletLight) } }
        )
    }

    // Intercept back button
    BackHandler(enabled = !showExitDialog) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (currentScreen == Screen.ABOUT) {
            currentScreen = Screen.SETTINGS
        } else if (currentScreen == Screen.DETAIL) {
            viewModel.closeMessage()
            currentScreen = detailReturn
        } else if (currentScreen == Screen.INBOX) {
            showExitDialog = true
        } else {
            currentScreen = Screen.INBOX
        }
    }

    val isTv = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (isTv || maxWidth >= 840.dp) {
            AdaptiveMailScreen(viewModel, currentScreen, { next ->
                if (next == Screen.DETAIL && currentScreen != Screen.DETAIL) detailReturn = currentScreen
                currentScreen = next
            }, isTv, detailReturn)
        } else {
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = GhostBgDeep,
                drawerTonalElevation = 0.dp
            ) {
                GhostDrawerContent(
                    currentScreen = when (currentScreen) {
                        Screen.INBOX -> "INBOX"
                        Screen.SETTINGS, Screen.ABOUT -> "SETTINGS"
                        Screen.HISTORY -> "HISTORY"
                        Screen.FAVORITES -> "FAVORITES"
                        Screen.DETAIL -> if (detailReturn == Screen.FAVORITES) "FAVORITES" else "INBOX"
                    },
                    onNavigate = { route ->
                        scope.launch {
                            drawerState.close()
                            when (route) {
                            "INBOX" -> currentScreen = Screen.INBOX
                            "HISTORY" -> currentScreen = Screen.HISTORY
                            "FAVORITES" -> currentScreen = Screen.FAVORITES
                            "SETTINGS" -> currentScreen = Screen.SETTINGS
                            }
                        }
                    },
                    onClose = {
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "screenTransition"
        ) { screen ->
            when (screen) {
                Screen.INBOX -> {
                    InboxScreen(
                        viewModel = viewModel,
                        onOpenDrawer = {
                            scope.launch { drawerState.open() }
                        },
                        onOpenDiagnostics = { currentScreen = Screen.SETTINGS },
                        onSelectMessage = { id ->
                            detailReturn = screen
                            viewModel.openMessage(id)
                            currentScreen = Screen.DETAIL
                        },
                        onTabSelected = { tab ->
                            when (tab) {
                                "INBOX" -> currentScreen = Screen.INBOX
                                "HISTORY" -> currentScreen = Screen.HISTORY
                                "SETTINGS" -> currentScreen = Screen.SETTINGS
                            }
                        }
                    )
                }
                Screen.DETAIL -> {
                    EmailDetailScreen(
                        detail = selectedDetail,
                        isLoading = isLoadingDetail,
                        onBack = {
                            viewModel.closeMessage()
                            currentScreen = detailReturn
                        },
                        onDelete = { id ->
                            viewModel.deleteMessage(id)
                            currentScreen = detailReturn
                        },
                        onToggleStar = { id ->
                            viewModel.toggleStar(id)
                        },
                        onCopyOtp = { code ->
                            viewModel.copyToClipboard(code, "Verification Code")
                        },
                        onSaveAttachment = viewModel::saveAttachment
                    )
                }
                Screen.SETTINGS -> {
                    DiagnosticsScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = Screen.INBOX },
                        onAbout = { currentScreen = Screen.ABOUT }
                    )
                }
                Screen.FAVORITES -> FavoriteMailsScreen(viewModel, { currentScreen = Screen.INBOX }, { key ->
                    detailReturn = Screen.FAVORITES
                    viewModel.openFavorite(key)
                    currentScreen = Screen.DETAIL
                })
                Screen.ABOUT -> GhostAboutScreen { currentScreen = Screen.SETTINGS }
                Screen.HISTORY -> {
                    HistoryScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = Screen.INBOX },
                        onSelectMessage = { id ->
                            detailReturn = screen
                            viewModel.openMessage(id)
                            currentScreen = Screen.DETAIL
                        }
                    )
                }
            }
        }
    }
        }
    }
}

/**
 * Screen displaying active and expired temporary inboxes and their received emails.
 */
@Composable
fun HistoryScreen(
    viewModel: MailViewModel,
    onBack: () -> Unit,
    onSelectMessage: (String) -> Unit
) {
    val address by viewModel.activeAddress.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val expiredInboxes by viewModel.expiredInboxes.collectAsState()
    val selectedExpired by viewModel.selectedExpiredInbox.collectAsState()

    Scaffold(
        containerColor = GhostBgVoid,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (selectedExpired != null) {
                            viewModel.closeExpiredView()
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GhostBgSurfaceVariant)
                        .border(1.dp, GhostBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = if (selectedExpired != null) "Archived Inbox" else "Email History",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedExpired != null) {
                val expired = selectedExpired!!
                item {
                    // Header Card for the selected expired inbox
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF140E2F))
                            .border(1.dp, Color(0xFF2B1D50), RoundedCornerShape(20.dp))
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "ARCHIVED EMAIL ADDRESS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFA56EFF),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = expired.address.address,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${expired.messages.size} total emails saved from this session",
                            fontSize = 12.sp,
                            color = Color(0xFF8A82A8)
                        )
                    }
                }

                item {
                    Text(
                        text = "SAVED EMAILS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF786E9E),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                    )
                }

                if (expired.messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No emails were received on this temporary address.",
                                fontSize = 13.sp,
                                color = Color(0xFF8A82A8)
                            )
                        }
                    }
                } else {
                    items(items = expired.messages, key = { it.id }) { msg ->
                        GhostEmailItemCard(
                            message = msg,
                            isStarred = false,
                            onClick = { onSelectMessage(msg.id) }
                        )
                    }
                }
            } else {
                // All History View: Active Inbox + Expired Inboxes List
                item {
                    Text(
                        text = "CURRENT ACTIVE INBOX",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF786E9E),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                if (address != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF140E2F))
                                .border(1.dp, Color(0xFF281C4E), RoundedCornerShape(18.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22174A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Color(0xFFA56EFF),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = address?.address ?: "",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${address?.providerName} • ${messages.size} messages received",
                                    fontSize = 11.sp,
                                    color = Color(0xFF8A82A8)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x2200E676))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Active",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00E676)
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "PAST & EXPIRED INBOXES (${expiredInboxes.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF786E9E),
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                    )
                }

                if (expiredInboxes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No expired inboxes yet. Click 'New Email' to archive past sessions.",
                                fontSize = 13.sp,
                                color = Color(0xFF8A82A8)
                            )
                        }
                    }
                } else {
                    items(items = expiredInboxes, key = { it.address.address + it.expiredAt }) { expired ->
                        GhostExpiredInboxCard(
                            inbox = expired,
                            onClick = {
                                viewModel.viewExpiredInbox(expired)
                            }
                        )
                    }
                }
            }
        }
    }
}
