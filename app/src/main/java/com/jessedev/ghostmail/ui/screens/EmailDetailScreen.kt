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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.FileDownload
import com.jessedev.ghostmail.data.model.EmailAttachment
import com.jessedev.ghostmail.ui.components.FormattedEmailBody
import com.jessedev.ghostmail.util.EmailHtml
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jessedev.ghostmail.R
import com.jessedev.ghostmail.util.SenderDisplay
import com.jessedev.ghostmail.data.model.EmailDetail
import com.jessedev.ghostmail.ui.components.ServiceAvatar
import com.jessedev.ghostmail.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EmailDetailScreen(
    detail: EmailDetail?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onDelete: (String) -> Unit,
    onToggleStar: (String) -> Unit,
    onCopyOtp: (String) -> Unit,
    onSaveAttachment: (EmailDetail, EmailAttachment, Uri) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    var pendingLink by remember { mutableStateOf<String?>(null) }
    var pendingAttachment by remember { mutableStateOf<Pair<EmailDetail, EmailAttachment>?>(null) }
    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val pending = pendingAttachment
        pendingAttachment = null
        if (uri != null && pending != null) onSaveAttachment(pending.first, pending.second, uri)
    }
    pendingLink?.let { url ->
        AlertDialog(onDismissRequest = { pendingLink = null }, title = { Text("Open external link?") }, text = { Text(url) }, confirmButton = {
            TextButton(onClick = { pendingLink = null; runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }) { Text("Open") }
        }, dismissButton = { TextButton(onClick = { pendingLink = null }) { Text("Cancel") } })
    }

    Scaffold(
        containerColor = GhostBgVoid,
        topBar = {
            // Detail Top Bar: Back arrow, Mascot + GhostMail, Star toggle (three dots removed as requested)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.ghostFocus()
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GhostBgSurfaceVariant.copy(alpha = 0.7f))
                        .border(1.dp, GhostBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GhostTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, GhostBorderActive, RoundedCornerShape(10.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ghost_mascot),
                            contentDescription = "GhostMail",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = "GhostMail",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GhostTextPrimary
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (detail != null) {
                    IconButton(
                        onClick = { onToggleStar(detail.id) },
                        modifier = Modifier.ghostFocus()
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(GhostBgSurfaceVariant.copy(alpha = 0.7f))
                            .border(1.dp, GhostBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (detail.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Star",
                            tint = if (detail.isStarred) GhostStarYellow else GhostTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        // Bottom bar removed (Reply, Forward, Delete removed as requested by user)
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GhostViolet)
            }
        } else if (detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Message not found or deleted", color = GhostTextMuted)
            }
        } else {
            val dateStr = remember(detail.timestamp) {
                SimpleDateFormat("MMM d, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(detail.timestamp))
            }

            val htmlContent = remember(detail.textBody, detail.htmlBody) {
                detail.htmlBody?.takeIf { it.isNotBlank() } ?: detail.textBody.takeIf(EmailHtml::looksLikeHtml)
            }
            val emailLinks = remember(htmlContent, detail.extractedLinks) {
                (htmlContent?.let(EmailHtml::links).orEmpty() + detail.extractedLinks).filter(EmailHtml::isWebLink).distinct()
            }
            val bodyContent = detail.textBody.ifBlank { "No message content." }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(10.dp))

                // Subject Headline inside SelectionContainer so user can select and copy it
                SelectionContainer {
                    Text(
                        text = detail.subject.ifBlank { "(No Subject)" },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = GhostTextPrimary,
                        lineHeight = 28.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sender Info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ServiceAvatar(sender = detail.sender)

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        val senderName = SenderDisplay.name(detail.sender)
                        val senderEmail = SenderDisplay.email(detail.sender)
                        SelectionContainer {
                            Text(
                                text = senderName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GhostTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (senderEmail.isNotBlank() && !senderEmail.equals(senderName, ignoreCase = true)) {
                            Spacer(modifier = Modifier.height(3.dp))
                            SelectionContainer {
                                Text(senderEmail, fontSize = 13.sp, color = GhostTextSecondary)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dateStr,
                            fontSize = 12.sp,
                            color = GhostTextMuted
                        )
                    }


                }

                Spacer(modifier = Modifier.height(20.dp))

                // Extracted OTP Highlight Card (if OTP/verification code is detected in real message)
                if (detail.extractedOtp != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(GhostViolet.copy(alpha = 0.15f))
                            .border(1.2.dp, GhostViolet, RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "VERIFICATION CODE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GhostCyan,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                SelectionContainer {
                                    Text(
                                        text = detail.extractedOtp,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GhostTextPrimary,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GhostViolet)
                                    .ghostFocus().clickable { onCopyOtp(detail.extractedOtp) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = GhostTextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Copy",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GhostTextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }

                }

                // Render the original email directly, with no surrounding glass card.
                if (htmlContent != null) {
                    FormattedEmailBody(htmlContent, onOpenLink = { pendingLink = it })
                } else {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                        SelectionContainer {
                            Text(bodyContent, fontSize = 14.5.sp, color = GhostTextPrimary, lineHeight = 22.sp)
                        }
                    }
                }

                // Attachments and supplemental links retain comfortable native spacing.
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    if (detail.attachments.isNotEmpty()) {
                        Spacer(Modifier.height(18.dp))
                        Text("ATTACHMENTS", fontSize = 12.sp, color = GhostTextSecondary, fontWeight = FontWeight.Bold)
                        detail.attachments.forEach { attachment ->
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(GhostBgSurfaceVariant)
                                .ghostFocus().clickable {
                                    pendingAttachment = detail to attachment
                                    val filename = attachment.filename.substringAfterLast('/').substringAfterLast('\\').filterNot { it.isISOControl() }.take(160).ifBlank { "Attachment" }
                                    runCatching { saveLauncher.launch(filename) }.onFailure {
                                        pendingAttachment = null
                                        android.widget.Toast.makeText(context, "File picker unavailable", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AttachFile, null, tint = GhostVioletLight)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(attachment.filename, color = GhostTextPrimary, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(if (attachment.size >= 0) android.text.format.Formatter.formatShortFileSize(context, attachment.size) else attachment.contentType,
                                        color = GhostTextSecondary, fontSize = 12.sp)
                                }
                                Icon(Icons.Default.FileDownload, "Save attachment", tint = GhostVioletLight)
                            }
                        }
                    }

                    // Links detected in email (if any)
                    if (emailLinks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "LINKS IN THIS EMAIL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GhostTextMuted,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        emailLinks.forEach { link ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF20283F))
                                    .border(1.dp, GhostBorder, RoundedCornerShape(12.dp))
                                    .ghostFocus().clickable {
                                        if (EmailHtml.isWebLink(link)) pendingLink = link
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = link,
                                    fontSize = 12.sp,
                                    color = GhostVioletLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open Link",
                                    tint = GhostVioletLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}
