package com.jessedev.ghostmail.ui.screens

import com.jessedev.ghostmail.ui.components.ghostFocus

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jessedev.ghostmail.R
import com.jessedev.ghostmail.ui.theme.*
import com.jessedev.ghostmail.ui.viewmodel.MailViewModel

@Composable
fun DiagnosticsScreen(
    viewModel: MailViewModel,
    onBack: () -> Unit,
    onAbout: () -> Unit
) {
    val activeProvider by viewModel.activeProvider.collectAsState()
    val allProviders = viewModel.manager.providers

    var showProviderDialog by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }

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
                    onClick = onBack,
                    modifier = Modifier.ghostFocus()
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
                    text = "Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Active Provider (User Request)
            SettingsSectionHeader(title = "MAIL SERVER & API PROVIDER")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF130D2A))
                    .border(1.dp, Color(0xFF261A48), RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ghostFocus().clickable { showProviderDialog = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF261952)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = Color(0xFFA56EFF),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Provider",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeProvider.displayName,
                            fontSize = 13.sp,
                            color = Color(0xFFA56EFF),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = GhostTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                HorizontalDivider(color = Color(0xFF20153D), thickness = 0.8.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Default provider set to Temp-Mail.io for instant delivery",
                        fontSize = 12.sp,
                        color = Color(0xFF8A82A8)
                    )
                }
            }

            // Section 2: Inbox & Notification Preferences
            SettingsSectionHeader(title = "INBOX & REFRESH")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF130D2A))
                    .border(1.dp, Color(0xFF261A48), RoundedCornerShape(20.dp))
            ) {
                // Auto Refresh Interval
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF201642)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFFA56EFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Refresh Interval",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Checks for incoming emails every 5 seconds",
                            fontSize = 12.sp,
                            color = Color(0xFF8A82A8)
                        )
                    }
                    Text(
                        text = "5s",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676)
                    )
                }

                HorizontalDivider(color = Color(0xFF20153D), thickness = 0.8.dp)

                // Push Notifications
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF201642)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = Color(0xFFA56EFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Push Notifications",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Alert when new emails or OTP codes arrive",
                            fontSize = 12.sp,
                            color = Color(0xFF8A82A8)
                        )
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8A3FFC),
                            uncheckedThumbColor = Color(0xFF8A82A8),
                            uncheckedTrackColor = Color(0xFF221845)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFF20153D), thickness = 0.8.dp)

                // Vibration Alert
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF201642)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = null,
                            tint = Color(0xFFA56EFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Vibration Alert",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Gentle haptic on new incoming email",
                            fontSize = 12.sp,
                            color = Color(0xFF8A82A8)
                        )
                    }
                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = { vibrationEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF8A3FFC),
                            uncheckedThumbColor = Color(0xFF8A82A8),
                            uncheckedTrackColor = Color(0xFF221845)
                        )
                    )
                }
            }

            // Section 3: Privacy & Security
            SettingsSectionHeader(title = "PRIVACY & SECURITY")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF130D2A))
                    .border(1.dp, Color(0xFF261A48), RoundedCornerShape(20.dp))
            ) {
                SettingsRow(
                    icon = Icons.Default.Lock,
                    title = "Zero-Log Ephemeral Policy",
                    subtitle = "No IP logging, no registration, no device telemetry stored."
                )

                HorizontalDivider(color = Color(0xFF20153D), thickness = 0.8.dp)

                SettingsRow(
                    icon = Icons.Default.DeleteOutline,
                    title = "Automatic Retention",
                    subtitle = "Old mailboxes are automatically moved to Expired."
                )
            }

            // Section 4: About GhostMail
            SettingsSectionHeader(title = "ABOUT GHOSTMAIL")

            val context = LocalContext.current

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF130D2A))
                    .border(1.dp, Color(0xFF261A48), RoundedCornerShape(20.dp))
            ) {
                // About App Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ghostFocus().clickable { onAbout() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ghost_mascot),
                        contentDescription = "GhostMail",
                        modifier = Modifier.size(46.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "About App",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Overview, providers & developer info",
                            fontSize = 12.sp,
                            color = Color(0xFFA56EFF)
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = GhostTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                HorizontalDivider(color = Color(0xFF20153D), thickness = 0.8.dp)

                // Telegram Channel Shortcut
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ghostFocus().clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jesse_pro"))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Telegram Channel",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "@jesse-pro",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF00D2FF)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = Color(0xFF00D2FF),
                        modifier = Modifier.size(16.dp)
                    )
                }

                HorizontalDivider(color = Color(0xFF20153D), thickness = 0.8.dp)

                // YouTube Channel Shortcut
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ghostFocus().clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@itss_jessi_pro"))
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@jesse-pro"))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "YouTube Channel",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "@itss_jessi_pro",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFF4B4B)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = Color(0xFFFF4B4B),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }


    // Provider Selector Dialog
    if (showProviderDialog) {
        AlertDialog(
            onDismissRequest = { showProviderDialog = false },
            containerColor = Color(0xFF140E2F),
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Select Email Provider",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Choose your preferred temporary email server or switch if experiencing delays:",
                        color = Color(0xFF9E97C2),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    allProviders.forEach { provider ->
                        val isSelected = provider.id == activeProvider.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) Color(0x338A3FFC) else Color(0xFF1E1540))
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFF8A3FFC) else Color(0xFF2D1E5A),
                                    RoundedCornerShape(14.dp)
                                )
                                .ghostFocus().clickable {
                                    viewModel.selectProvider(provider.id)
                                    showProviderDialog = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color(0xFF00E676) else Color(0xFF5A4D80))
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = provider.displayName,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = when (provider.id) {
                                        "tempmail_io" -> "Default • Fastest sub-second delivery"
                                        "mail_tm" -> "High capacity • RFC 822 compliant"
                                        "tempmail_lol" -> "Instant disposable mailbox"
                                        else -> "Resilient fallback carrier"
                                    },
                                    fontSize = 11.sp,
                                    color = Color(0xFF8A82A8)
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFFA56EFF),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProviderDialog = false }) {
                    Text("Close", color = Color(0xFFA56EFF), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = Color(0xFF786E9E),
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFF201642)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFA56EFF),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF8A82A8)
            )
        }
    }
}

@Composable
fun GhostAboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    Scaffold(containerColor = GhostBgVoid, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.ghostFocus()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to Settings", tint = GhostTextPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Text("About", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GhostTextPrimary)
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 740.dp).fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(GhostBgCard).border(1.dp, GhostBorder, RoundedCornerShape(24.dp)).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.mipmap.ic_launcher), "Ghost Mail", Modifier.size(88.dp).clip(RoundedCornerShape(22.dp)))
                    Spacer(Modifier.height(14.dp))
                    Text("Ghost Mail", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = GhostTextPrimary)
                    Text("Version $version", fontSize = 14.sp, color = GhostTextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text("Developed by JesseDev", fontSize = 15.sp, color = GhostVioletLight)
                }
                // What the app is about (No mention of how it was built!)
                Column {
                    Text(
                        text = "WHAT GHOSTMAIL IS ABOUT",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00D2FF),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ghost Mail provides disposable temporary mailboxes to keep your personal inbox separate from temporary sign-ups and unwanted mail. Email delivery, retention and availability depend on the selected provider.",
                        fontSize = 15.sp,
                        color = Color(0xFFDEDBF0),
                        lineHeight = 22.sp
                    )
                }

                HorizontalDivider(color = Color(0xFF261B48), thickness = 0.8.dp)

                // Providers we use
                Column {
                    Text(
                        text = "EMAIL PROVIDERS WE USE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00D2FF),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    listOf(
                        "Temp-Mail.io (Default Carrier)",
                        "Mail.tm",
                        "TempMail.lol",
                        "Guerrilla Mail"
                    ).forEach { provider ->
                        Text(
                            text = "• $provider",
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF261B48), thickness = 0.8.dp)

                // Developer & Community
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "DEVELOPER & CHANNELS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00D2FF),
                        letterSpacing = 1.sp
                    )

                    // Developer
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Developer: ",
                            fontSize = 15.sp,
                            color = Color(0xFF9E97C2)
                        )
                        Text(
                            text = "JesseDev",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Telegram Channel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E1540))
                            .ghostFocus().clickable {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jesse_pro"))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Telegram: ",
                            fontSize = 12.sp,
                            color = Color(0xFF9E97C2)
                        )
                        Text(
                            text = "@jesse-pro",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00D2FF),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Open",
                            fontSize = 12.sp,
                            color = Color(0xFFA56EFF)
                        )
                    }

                    // YouTube Channel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E1540))
                            .ghostFocus().clickable {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@itss_jessi_pro"))
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@jesse-pro"))
                                        context.startActivity(intent)
                                    } catch (_: Exception) {}
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YouTube: ",
                            fontSize = 12.sp,
                            color = Color(0xFF9E97C2)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "@itss_jessi_pro (@jesse-pro)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF4B4B)
                            )
                        }
                        Text(
                            text = "Open",
                            fontSize = 12.sp,
                            color = Color(0xFFA56EFF)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
