package com.ipaudiophile.connect

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val CARD = Color(0xFFE6D6B8)
private val INK = Color(0xFF2B0F14)
private val SUB = Color(0xFF7A5A55)
private val ACCENT = Color(0xFF8A0303)

private const val LIKED = "liked"

/** Your Spotify playlists and Liked Songs. Tapping one opens it in Spotify; ipAudiophile Stream's Streaming Mode then shows it on the wheel. */
/** Library for every configured music service, with a switch when there is more than one. */
@Composable
fun LibraryTab(sources: List<Source>, authTick: Int) {
    var which by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        if (sources.size > 1) Row(Modifier.padding(start = 16.dp, top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sources.forEachIndexed { i, s ->
                Text(s.name, color = if (i == which) Color.White else INK, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(if (i == which) ACCENT else CARD).clickable { which = i }.padding(horizontal = 14.dp, vertical = 8.dp))
            }
        }
        key(which) { SourceLibrary(sources[which.coerceIn(0, sources.lastIndex)], authTick) }
    }
}

@Composable
private fun SourceLibrary(sp: Source, authTick: Int) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var connected by remember(authTick) { mutableStateOf(sp.connected) }
    var playlists by remember { mutableStateOf<List<SPlaylist>?>(null) }
    var likedCount by remember { mutableStateOf<Int?>(null) }
    var failed by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var openId by remember { mutableStateOf<String?>(null) }
    var openName by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf<List<STrack>?>(null) }

    fun load() {
        loading = true; failed = false
        scope.launch {
            val r = withContext(Dispatchers.IO) { sp.playlists() }
            playlists = r; failed = r == null; loading = false
        }
    }
    LaunchedEffect(connected) { if (connected && playlists == null) load() }

    // what is playing, refreshed every few seconds while this screen is open
    var now by remember { mutableStateOf<SNow?>(null) }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(connected) {
        if (!sp.hasTransport) return@LaunchedEffect
        while (connected) {
            now = withContext(Dispatchers.IO) { sp.nowPlaying() }
            delay(3000)
        }
    }

    /** Plays through the Spotify API when allowed (Premium, Spotify installed); otherwise shows a message and stays in this app. */
    fun playFrom(list: List<STrack>, i: Int) {
        val pid = openId ?: return
        scope.launch {
            val ok = withContext(Dispatchers.IO) { sp.playFrom(ctx, if (pid == LIKED) null else pid, list, i) }
            if (!ok) android.widget.Toast.makeText(ctx, "Could not start playback. Open ${sp.name} once, then try again (Premium is needed).", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun openList(id: String, name: String) {
        openId = id; openName = name; tracks = null
        scope.launch {
            val r = withContext(Dispatchers.IO) { if (id == LIKED) sp.liked(300) else sp.tracksOf(id) }
            tracks = r ?: emptyList()
            if (id == LIKED) likedCount = r?.size
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (openId != null) Icon(Icons.Filled.ArrowBack, "Back", tint = INK, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { openId = null }.padding(end = 10.dp).size(28.dp))
            Text(if (openId != null) openName else "Library", color = INK, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (connected && openId == null) Text("Refresh", color = ACCENT, fontSize = 14.sp, modifier = Modifier.clickable { playlists = null; load() }.padding(8.dp))
        }

        if (connected) Text(sp.attribution, color = SUB, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        Box(Modifier.weight(1f)) { when {
            !sp.configured -> Note("${sp.name} sign-in is not set up in this build yet.")
            !connected -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(sp.blurb, color = SUB, fontSize = 15.sp, modifier = Modifier.padding(bottom = 18.dp))
                Button(onClick = { sp.signIn() }, colors = ButtonDefaults.buttonColors(containerColor = ACCENT)) { Text("Connect ${sp.name}") }
                Text("You sign in on ${sp.host}'s own page. This app only reads your playlists and saved items, and never sees your password.", color = SUB, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp))
            }
            openId != null -> {
                val t = tracks
                if (t == null) Loading() else if (t.isEmpty()) Note("Nothing to show, or ${sp.name} did not allow this list.")
                else {
                    Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (openId != LIKED) Button(onClick = { sp.openPlaylist(ctx, openId!!) }, colors = ButtonDefaults.buttonColors(containerColor = ACCENT)) {
                            Icon(Icons.Filled.PlayArrow, null); Text("Open in ${if (sp.name == "YouTube") "YouTube Music" else sp.name}")
                        }
                        Text("${t.size} songs", color = SUB, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(t, key = { _, s -> s.id + s.title }) { i, s ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CARD).clickable { playFrom(t, i) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                UrlArt(s.img, Modifier.size(44.dp))
                                Column(Modifier.padding(start = 10.dp).weight(1f)) {
                                    Text(s.title, color = INK, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(listOf(s.artist, s.album).filter { it.isNotBlank() }.joinToString(" - "), color = SUB, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                // link back to the song on Spotify, as Spotify's developer policy asks
                                Icon(Icons.Filled.OpenInNew, "Open in ${sp.name}", tint = SUB, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { sp.openTrack(ctx, s.id) }.padding(8.dp).size(20.dp))
                            }
                        }
                    }
                }
            }
            loading && playlists == null -> Loading()
            failed -> Note("Could not load your playlists. Check your connection and tap Refresh. If it keeps failing, this account may not be allowed on this app yet.")
            else -> LazyColumn(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item { Row1(sp.likedLabel, likedCount?.let { "$it items" } ?: "Your saved items", Icons.Filled.Favorite) { openList(LIKED, sp.likedLabel) } }
                items(playlists.orEmpty(), key = { it.id }) { pl ->
                    Row1(pl.name, listOf(pl.owner, if (pl.count > 0) "${pl.count} songs" else "").filter { it.isNotBlank() }.joinToString(" - "), Icons.Filled.QueueMusic, pl.img) { openList(pl.id, pl.name) }
                }
                item {
                    Column(Modifier.padding(top = 14.dp)) {
                        Text("To control playback with the touch wheel, turn on Streaming Mode in ipAudiophile Stream (Streaming Apps).", color = SUB, fontSize = 12.sp)
                        Row(Modifier.padding(top = 8.dp)) {
                            TextButton(onClick = { ctx.packageManager.getLaunchIntentForPackage("com.ipaudiophile.stream")?.let { ctx.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }) { Text("Open ipAudiophile Stream", color = ACCENT) }
                            TextButton(onClick = { sp.signOut(); connected = false; playlists = null; openId = null }) { Text("Disconnect ${sp.name}", color = SUB) }
                        }
                    }
                }
            }
        } }
        if (connected && sp.hasTransport) NowBar(now, busy) { action ->
            if (!busy) {
                busy = true
                scope.launch {
                    val ok = withContext(Dispatchers.IO) { sp.transport(action) }
                    if (!ok) android.widget.Toast.makeText(ctx, "Could not control ${sp.name}. Start a song once, and check that Premium is on.", android.widget.Toast.LENGTH_LONG).show()
                    delay(600)
                    now = withContext(Dispatchers.IO) { sp.nowPlaying() }
                    busy = false
                }
            }
        }
    }
}

/** What is playing, with previous, play or pause, and next. Works through the music service, so its app stays closed. */
@Composable
private fun NowBar(now: SNow?, busy: Boolean, onAction: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(16.dp)).background(CARD).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        UrlArt(now?.img, Modifier.size(44.dp))
        Column(Modifier.padding(start = 10.dp).weight(1f)) {
            Text(now?.title ?: "Nothing playing", color = INK, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(now?.artist ?: "Tap a song to start", color = SUB, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val tint = if (busy) SUB else INK
        Icon(Icons.Filled.SkipPrevious, "Previous", tint = tint, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onAction("previous") }.padding(8.dp).size(28.dp))
        Icon(if (now?.playing == true) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (now?.playing == true) "Pause" else "Play", tint = tint,
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onAction(if (now?.playing == true) "pause" else "play") }.padding(8.dp).size(32.dp))
        Icon(Icons.Filled.SkipNext, "Next", tint = tint, modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onAction("next") }.padding(8.dp).size(28.dp))
    }
}

@Composable
private fun Row1(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, img: String? = null, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CARD).clickable(onClick = click).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        if (img != null) UrlArt(img, Modifier.size(44.dp)) else Icon(icon, null, tint = ACCENT, modifier = Modifier.size(26.dp))
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(title, color = INK, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (sub.isNotBlank()) Text(sub, color = SUB, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = SUB)
    }
}

@Composable private fun Loading() = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = ACCENT) }
@Composable private fun Note(t: String) = Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) { Text(t, color = SUB, fontSize = 15.sp) }
