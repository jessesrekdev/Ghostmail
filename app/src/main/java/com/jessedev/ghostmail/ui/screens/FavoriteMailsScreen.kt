package com.jessedev.ghostmail.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jessedev.ghostmail.ui.components.GhostEmailItemCard
import com.jessedev.ghostmail.ui.components.ghostFocus
import com.jessedev.ghostmail.ui.theme.*
import com.jessedev.ghostmail.ui.viewmodel.MailViewModel

@Composable
fun FavoriteMailsScreen(viewModel: MailViewModel, onBack: () -> Unit, onOpen: (String) -> Unit, isTv: Boolean = false) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    Scaffold(containerColor = GhostBgVoid, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.ghostFocus()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = GhostTextPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Favorite Mails", fontSize = if (isTv) 28.sp else 22.sp, fontWeight = FontWeight.Bold, color = GhostTextPrimary)
                Text("${favorites.size} starred emails", fontSize = 13.sp, color = GhostTextSecondary)
            }
            Icon(Icons.Default.Star, null, tint = GhostStarYellow)
        }
    }) { padding ->
        if (favorites.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(80.dp).background(GhostBgCard, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Star, null, Modifier.size(36.dp), tint = GhostStarYellow)
                    }
                    Text("No favorite mails yet", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GhostTextPrimary)
                    Text("Tap the star when reading an email to save it here.", color = GhostTextSecondary, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favorites, key = { it.key }) { mail ->
                    GhostEmailItemCard(mail.asMessage(), true, { onOpen(mail.key) }, largeScreen = isTv)
                }
            }
        }
    }
}
