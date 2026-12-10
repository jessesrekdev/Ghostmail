package com.jessedev.ghostmail.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.jessedev.ghostmail.ui.components.ghostFocus
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jessedev.ghostmail.R
import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailMessage
import com.jessedev.ghostmail.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Top App Bar: Hamburger menu on left, clean and unobstructed.
 */
@Composable
fun GhostTopBar(
    onMenuClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hamburger Menu (3 crisp horizontal lines)
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Menu",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

/**
 * Large GhostMail Header with 3D ghost mascot and stylized "GhostMail"
 * ("Ghost" in pure bold white, "Mail" in purple gradient)
 * and subtitle "Instant inbox. Zero commitment."
 */
@Composable
fun GhostHeroHeader(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient purple background glow
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x338A3FFC), Color(0x113B1F70), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.4f),
                    radius = size.width * 0.45f
                )
            )
            // Background subtle ghost silhouette in top right matching mockup
            drawOval(
                color = Color(0x187B2CBF),
                topLeft = Offset(size.width * 0.72f, size.height * 0.15f),
                size = Size(80f, 100f)
            )
            drawCircle(color = Color(0x25090616), center = Offset(size.width * 0.76f, size.height * 0.32f), radius = 6f)
            drawCircle(color = Color(0x25090616), center = Offset(size.width * 0.85f, size.height * 0.32f), radius = 6f)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            // Floating 3D Ghost Mascot (seamless, no sharp squircle container)
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(84.dp),
                contentAlignment = Alignment.Center
            ) {
                // Soft radial neon aura behind ghost
                Box(
                    modifier = Modifier
                        .size(100.dp, 58.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0x448A3FFC), Color(0x1800D2FF), Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.ghost_mascot),
                    contentDescription = "GhostMail Mascot",
                    modifier = Modifier
                        .width(136.dp)
                        .height(84.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // "GhostMail" title: "Ghost" in white, "Mail" in vibrant purple
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) {
                        append("Ghost")
                    }
                    withStyle(SpanStyle(color = Color(0xFF8A3FFC))) {
                        append("Mail")
                    }
                },
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.2.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Instant inbox. Zero commitment.",
                fontSize = 14.sp,
                color = Color(0xFF9E97C2),
                fontWeight = FontWeight.Normal
            )
        }
    }
}

/**
 * Temporary Email Card:
 * Top: Envelope in square badge + "Your temporary email" (no active badge)
 * Center: Raised tactile container with same color as section, elevated shadow, copy icon after email
 * Bottom: [New Email] (no icon) & [Refresh] (color filling loading animation, no icon)
 */
@Composable
fun GhostEmailCard(
    activeAddress: EmailAddress?,
    isRefreshing: Boolean,
    onCopy: (String) -> Unit,
    onNewEmail: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var copiedRecently by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "fillAnim")
    val fillProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fill"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF191238), Color(0xFF100B26))
                )
            )
            .border(1.2.dp, Color(0xFF2E225A), RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        // Top row: Envelope badge + "Your temporary email" (Active badge removed as requested)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF261B4E)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = Color(0xFFA56EFF),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Your temporary email",
                fontSize = 14.sp,
                color = GhostTextSecondary,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Center row: Raised tactile container with same color as section, good shadow & copy icon on right
        val emailText = activeAddress?.address ?: "Connecting to tempmail.io..."
        val addrFontSize = if (emailText.length > 25) 13.sp else if (emailText.length > 20) 14.sp else 16.sp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color.Black,
                    spotColor = Color(0xFF8A3FFC)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1A133B))
                .border(1.dp, Color(0xFF38296B), RoundedCornerShape(16.dp))
                .ghostFocus().clickable {
                    activeAddress?.address?.let {
                        onCopy(it)
                        copiedRecently = true
                        scope.launch {
                            delay(2000)
                            copiedRecently = false
                        }
                    }
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emailText,
                fontSize = addrFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = if (copiedRecently) Icons.Default.Check else Icons.Default.ContentCopy,
                contentDescription = "Copy",
                tint = if (copiedRecently) Color(0xFF00E676) else Color(0xFFA56EFF),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick action row: [New Email] (no icon) & [Refresh] (color filling loading button, no icon)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // [New Email] Button (No icon)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF6929C4), Color(0xFF8A3FFC))
                        )
                    )
                    .ghostFocus().clickable(onClick = onNewEmail)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "New Email",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // [Refresh] Button (No icon, color filling loading animation when clicked)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF181136))
                    .border(1.dp, Color(0xFF2B1F54), RoundedCornerShape(14.dp))
                    .ghostFocus().clickable(enabled = !isRefreshing, onClick = onRefresh)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isRefreshing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF6929C4),
                                        Color(0xFF8A3FFC),
                                        Color(0xFF00D2FF)
                                    ),
                                    startX = 0f,
                                    endX = 450f * fillProgress
                                )
                            )
                    )
                }
                Text(
                    text = if (isRefreshing) "Refreshing..." else "Refresh",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Category Tabs matching mockup:
 * [✉ Inbox (3)] with glowing neon purple indicator bar beneath, and [⌛ Expired]
 */
@Composable
fun GhostCategoryTabs(
    selectedTab: String,
    inboxCount: Int,
    expiredCount: Int = 0,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isInbox = selectedTab == "INBOX" || selectedTab == "ALL"
    val isExpired = selectedTab == "EXPIRED"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // Inbox Tab
        Column(
            modifier = Modifier
                .ghostFocus().clickable { onTabSelected("INBOX") },
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = if (isInbox) Color.White else GhostTextSecondary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Inbox ($inboxCount)",
                    fontSize = 15.sp,
                    fontWeight = if (isInbox) FontWeight.Bold else FontWeight.Medium,
                    color = if (isInbox) Color.White else GhostTextSecondary
                )
            }

            // Glowing purple indicator bar
            Box(
                modifier = Modifier
                    .width(105.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(
                        if (isInbox) Brush.horizontalGradient(
                            listOf(Color(0xFF6929C4), Color(0xFF8A3FFC), Color(0xFF00D2FF))
                        ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
            )
        }

        // Expired Tab
        Column(
            modifier = Modifier
                .ghostFocus().clickable { onTabSelected("EXPIRED") },
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = if (isExpired) Color.White else GhostTextMuted,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (expiredCount > 0) "Expired ($expiredCount)" else "Expired",
                    fontSize = 15.sp,
                    fontWeight = if (isExpired) FontWeight.Bold else FontWeight.Medium,
                    color = if (isExpired) Color.White else GhostTextMuted
                )
            }

            Box(
                modifier = Modifier
                    .width(95.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(
                        if (isExpired) Brush.horizontalGradient(
                            listOf(Color(0xFF6929C4), Color(0xFF8A3FFC), Color(0xFF00D2FF))
                        ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
            )
        }
    }
}

fun extractSenderDomain(sender: String): String {
    val emailRegex = Regex("[a-zA-Z0-9._%+-]+@([a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})")
    val match = emailRegex.find(sender)
    if (match != null && match.groupValues.size > 1) {
        return match.groupValues[1].lowercase(Locale.ROOT)
    }
    return sender.substringAfter("@", "").substringBefore(">").trim().lowercase(Locale.ROOT)
}

/**
 * Service Avatar:
 * Loads the actual profile picture / domain favicon of the sender via Google Favicons API.
 * Uses fallback default avatar (ic_default_avatar) if no profile pic exists.
 */
@Composable
fun ServiceAvatar(sender: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val address = remember(sender) { com.jessedev.ghostmail.util.SenderAvatars.address(sender) }
    val domain = remember(address) { address.substringAfter("@", "") }
    val urls = remember(address) { com.jessedev.ghostmail.util.SenderAvatars.urls(address) }
    var index by remember(address) { mutableStateOf(0) }
    val brand = when (domain) {
        "google.com" -> R.drawable.ic_avatar_google
        "discord.com", "discordapp.com" -> R.drawable.ic_avatar_discord
        "spotify.com" -> R.drawable.ic_avatar_spotify
        else -> null
    }
    val label = sender.substringBefore("<").trim().trim('"').substringBefore("@")
    val initial = label.firstOrNull { it.isLetterOrDigit() }?.uppercase() ?: "?"
    Box(
        modifier = modifier.size(46.dp).clip(CircleShape).background(Color(0xFF30204E)),
        contentAlignment = Alignment.Center
    ) {
        if (brand != null) {
            Image(painterResource(brand), null, Modifier.fillMaxSize())
        } else {
            Text(initial, color = GhostTextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            if (index < urls.size) {
                coil.compose.AsyncImage(
                    model = ImageRequest.Builder(context).data(urls[index]).size(128).crossfade(160).build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = { index++ }
                )
            }
        }
    }
}

/**
 * Individual Email Item Card matching mockup 1 with high fidelity:
 * Avatar on left, Sender name bold + timestamp top right,
 * Subject line + purple unread dot on line 2, excerpt on line 3.
 */
@Composable
fun GhostEmailItemCard(
    message: EmailMessage,
    isStarred: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    largeScreen: Boolean = false
) {
    val displayName = com.jessedev.ghostmail.util.SenderDisplay.name(message.sender)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF130D2A))
            .border(1.dp, Color(0xFF231742), RoundedCornerShape(18.dp))
            .ghostFocus().clickable(onClick = onClick)
            .padding(if (largeScreen) 16.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Service Avatar
        ServiceAvatar(sender = message.sender, modifier = if (largeScreen) Modifier.size(54.dp) else Modifier)

        Spacer(modifier = Modifier.width(13.dp))

        // Center / Info Column
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // Line 1: Sender Name + Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayName,
                    fontSize = if (largeScreen) 19.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = formatDisplayTime(message.timestamp),
                    fontSize = if (largeScreen) 15.sp else 12.sp,
                    color = Color(0xFF8A82A8)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Line 2: Subject + Purple Unread Dot
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message.subject,
                    fontSize = if (largeScreen) 17.sp else 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (!message.isRead) Color.White else Color(0xFFDEDBF0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (!message.isRead) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF8A3FFC))
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Line 3: Excerpt Snippet
            Text(
                text = message.excerpt,
                fontSize = if (largeScreen) 15.sp else 12.sp,
                color = Color(0xFF7A7398),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Expired Inbox Item Card:
 * Displays previously active inbox address, number of saved emails, and expiration time.
 * Tapping opens the history view with all saved emails received on that email.
 */
@Composable
fun GhostExpiredInboxCard(
    inbox: com.jessedev.ghostmail.ui.viewmodel.ExpiredInbox,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeStr = remember(inbox.expiredAt) {
        val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
        sdf.format(Date(inbox.expiredAt))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF130D2A))
            .border(1.dp, Color(0xFF261A48), RoundedCornerShape(18.dp))
            .ghostFocus().clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF201642)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = Color(0xFFA56EFF),
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = inbox.address.address,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${inbox.messages.size} saved emails • Expired $timeStr",
                fontSize = 12.sp,
                color = Color(0xFF8A82A8)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1E1540))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = "View",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFA56EFF)
            )
        }
    }
}

/**
 * Floating Bottom Navigation Bar matching mockup:
 * [Inbox] (selected with glowing purple pill), [Generate], [History], [Settings]
 */
@Composable
fun GhostBottomNavBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF100B26))
                .border(1.dp, Color(0xFF281C4E), RoundedCornerShape(32.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GhostNavItem(
                icon = Icons.Default.Home,
                label = "Inbox",
                isSelected = selectedTab == "INBOX",
                onClick = { onTabSelected("INBOX") }
            )
            GhostNavItem(
                icon = Icons.Default.AddCircleOutline,
                label = "Generate",
                isSelected = selectedTab == "GENERATE",
                onClick = { onTabSelected("GENERATE") }
            )
            GhostNavItem(
                icon = Icons.Default.Schedule,
                label = "History",
                isSelected = selectedTab == "HISTORY",
                onClick = { onTabSelected("HISTORY") }
            )
            GhostNavItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isSelected = selectedTab == "SETTINGS",
                onClick = { onTabSelected("SETTINGS") }
            )
        }
    }
}

@Composable
fun GhostNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .ghostFocus().clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isSelected) Color(0xFF6929C4) else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else GhostTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) Color.White else GhostTextMuted
        )
    }
}

/**
 * Side Navigation Drawer matching mockup 1 (Right Phone):
 * Header: Mascot + "GhostMail" + "Instant inbox. Zero commitment." + Close button ✕
 * Menu Items: [Inbox] (wide glowing purple pill), [Generate Email], [Email History], [Settings]
 * Security Cards: [Private & Secure], [Instant Emails], [Auto Delete]
 * Footer: Cute purple ghost hills graphic
 */
@Composable
fun GhostDrawerContent(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(310.dp)
            .background(Color(0xFF0C081F))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 16.dp, bottom = 0.dp)
    ) {
        // Drawer Header with Close Button ✕
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ghost_mascot),
                contentDescription = "Logo",
                modifier = Modifier
                    .width(52.dp)
                    .height(36.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) { append("Ghost") }
                        withStyle(SpanStyle(color = Color(0xFF8A3FFC))) { append("Mail") }
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Navigation Items
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isInbox = currentScreen == "INBOX"
            // Active Inbox Pill (Wide glowing purple pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isInbox) Brush.horizontalGradient(
                            listOf(Color(0xFF5D1CA8), Color(0xFF7B2CBF))
                        ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .ghostFocus().clickable { onNavigate("INBOX") }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Inbox",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "Inbox",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            GhostDrawerItem(
                icon = Icons.Default.Schedule,
                label = "Email History",
                isSelected = currentScreen == "HISTORY",
                onClick = { onNavigate("HISTORY") }
            )
            GhostDrawerItem(
                icon = Icons.Default.Star,
                label = "Favorite Mails",
                isSelected = currentScreen == "FAVORITES",
                onClick = { onNavigate("FAVORITES") }
            )
            GhostDrawerItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isSelected = currentScreen == "SETTINGS",
                onClick = { onNavigate("SETTINGS") }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = Color(0xFF261B48)
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Security Value Badges matching mockup
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GhostFeatureBadge(
                icon = Icons.Default.Security,
                title = "Private & Secure",
                subtitle = "No personal data required"
            )
            GhostFeatureBadge(
                icon = Icons.Default.Bolt,
                title = "Instant Emails",
                subtitle = "Get a new inbox in seconds"
            )
            GhostFeatureBadge(
                icon = Icons.Default.Delete,
                title = "Auto Delete",
                subtitle = "Emails are removed automatically"
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Authentic Ghost Hills artwork merged with smooth gradient fade into drawer background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_drawer_ghost_hills),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillWidth
            )

            // Seamless top gradient overlay merging image into drawer background color
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0C081F),
                                Color(0xFF0C081F).copy(alpha = 0.7f),
                                Color(0xFF0C081F).copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun GhostDrawerItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .ghostFocus().clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = GhostTextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = GhostTextSecondary
        )
    }
}

@Composable
fun GhostFeatureBadge(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF201642)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFA56EFF),
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = GhostTextMuted
            )
        }
    }
}

/**
 * Vector canvas drawing the cute purple ghost hills illustration
 * matching the mockup right phone bottom art.
 */
@Composable
fun GhostHillsCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val backPath = Path().apply {
            moveTo(0f, height)
            lineTo(0f, height * 0.5f)
            cubicTo(
                width * 0.25f, height * 0.25f,
                width * 0.75f, height * 0.65f,
                width, height * 0.4f
            )
            lineTo(width, height)
            close()
        }
        drawPath(
            path = backPath,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF381E72).copy(alpha = 0.6f), Color(0xFF13092B))
            )
        )

        // Cute foreground ghost dome
        val ghostDome = Path().apply {
            moveTo(width * 0.42f, height)
            cubicTo(
                width * 0.48f, height * 0.12f,
                width * 0.82f, height * 0.12f,
                width * 0.95f, height
            )
            close()
        }
        drawPath(
            path = ghostDome,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF5D28A6), Color(0xFF220F44))
            )
        )

        // Two glowing lavender oval eyes
        drawOval(
            color = Color(0xFFC7A3FF),
            topLeft = Offset(width * 0.63f, height * 0.38f),
            size = Size(9f, 18f)
        )
        drawOval(
            color = Color(0xFFC7A3FF),
            topLeft = Offset(width * 0.74f, height * 0.38f),
            size = Size(9f, 18f)
        )
    }
}

fun formatDisplayTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        else -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    }
}

/**
 * Provider & Multi-API Selection Dialog.
 */
@Composable
fun GhostProviderDialog(
    providers: List<com.jessedev.ghostmail.data.provider.EmailProvider>,
    activeProvider: com.jessedev.ghostmail.data.provider.EmailProvider,
    onSelectProvider: (String) -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF161033),
        title = {
            Text(
                text = "Email Engine Provider",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select a preferred provider or let GhostMail failover automatically:",
                    color = GhostTextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))

                providers.forEach { provider ->
                    val isCurrent = provider.id == activeProvider.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isCurrent) Color(0x338A3FFC) else Color(0xFF1E1644))
                            .border(1.dp, if (isCurrent) Color(0xFF8A3FFC) else Color(0xFF2E2258), RoundedCornerShape(12.dp))
                            .ghostFocus().clickable { onSelectProvider(provider.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00E676))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = provider.displayName,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                        if (isCurrent) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFFA56EFF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFFA56EFF))
            }
        }
    )
}
