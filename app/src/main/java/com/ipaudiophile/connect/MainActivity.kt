package com.ipaudiophile.connect

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

private val BG = Color(0xFFF3EAD7)
private val CARD = Color(0xFFE6D6B8)
private val SUB = Color(0xFF7A5A55)
private val ACCENT = Color(0xFF8A0303)
private val INK = Color(0xFF2B0F14)

/** Scene colours pulled toward the blood-red family so every tile sits in the beige and red theme. */
private fun moodBrush(m: Mood) = Brush.linearGradient(listOf(lerp(Color(0xFFB3121F), m.a, 0.22f), lerp(Color(0xFF4F0A1D), m.b, 0.22f)))

class MainActivity : ComponentActivity() {
    private val spotify by lazy { Spotify(this) }
    private val youtube by lazy { YouTube(this) }
    private var authTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val clear = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(clear, clear), navigationBarStyle = SystemBarStyle.light(clear, clear))
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = ACCENT, background = BG, surface = CARD)) { App(listOf<Source>(spotify, youtube), authTick) } }
        intent?.let { finishSignIn(it) }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        finishSignIn(intent)
    }

    private fun finishSignIn(i: android.content.Intent) {
        val d = i.data ?: return
        if (d.scheme != "ipaudiophileconnect" && d.scheme != "com.ipaudiophile.connect") return
        Thread {
            val ok = if (d.scheme == "ipaudiophileconnect") spotify.handleRedirect(d) else youtube.handleRedirect(d)
            runOnUiThread {
                authTick++
                if (!ok) Toast.makeText(this, "Sign-in did not finish", Toast.LENGTH_SHORT).show()
            }
        }.start()
    }
}

private class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("playlist", Context.MODE_PRIVATE)
    fun provider(): Provider = runCatching { Provider.valueOf(p.getString("provider", "") ?: "") }.getOrDefault(Provider.SPOTIFY)
    fun setProvider(v: Provider) = p.edit().putString("provider", v.name).apply()
    fun guideSeen() = p.getBoolean("guide", false)
    fun setGuideSeen() = p.edit().putBoolean("guide", true).apply()
    fun favs(): Set<String> = p.getStringSet("favs", emptySet()) ?: emptySet()
    fun setFavs(s: Set<String>) = p.edit().putStringSet("favs", s).apply()
}

@Composable
private fun App(sources: List<Source>, authTick: Int) {
    val ctx = LocalContext.current
    val store = remember { Store(ctx) }
    var tab by remember { mutableStateOf("Discover") }
    LaunchedEffect(authTick) { if (authTick > 0) tab = "Library" }
    var keysTick by remember { mutableIntStateOf(0) }
    // a service lists its playlists only once its Client ID has been added in Settings
    val active = remember(sources, keysTick) { sources.filter { it.configured } }
    var provider by remember { mutableStateOf(store.provider()) }
    var favs by remember { mutableStateOf(store.favs()) }
    var open by remember { mutableStateOf<Mood?>(null) }
    var guide by remember { mutableStateOf(!store.guideSeen()) }
    val tabs = listOf(
        "Discover" to Icons.Filled.Explore, "Saved" to Icons.Filled.Favorite,
        "Library" to Icons.Filled.LibraryMusic, "Settings" to Icons.Filled.Settings,
    )

    fun play(q: String) { if (!openPlaylist(ctx, provider, q)) Toast.makeText(ctx, "No music app could open this", Toast.LENGTH_SHORT).show() }
    fun toggleFav(m: Mood) { favs = if (m.id in favs) favs - m.id else favs + m.id; store.setFavs(favs) }

    Scaffold(
        containerColor = BG,
        bottomBar = {
            NavigationBar(containerColor = CARD) {
                tabs.forEach { (l, ic) ->
                    NavigationBarItem(selected = tab == l, onClick = { tab = l }, icon = { Icon(ic, null) }, label = { Text(l) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color.White, selectedTextColor = Color.White, indicatorColor = ACCENT, unselectedIconColor = SUB, unselectedTextColor = SUB))
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize().statusBarsPadding()) {
            when (tab) {
                "Discover" -> Discover { open = it }
                "Saved" -> Saved(favs) { open = it }
                "Library" -> if (active.isEmpty()) NoKeys { tab = "Settings" } else LibraryTab(active, authTick)
                else -> SettingsTab(provider, { guide = true }, { keysTick++ }) { provider = it; store.setProvider(it) }
            }
        }
    }
    if (guide) Guide { guide = false; store.setGuideSeen() }
    open?.let { m -> Detail(m, provider, m.id in favs, { open = null }, { toggleFav(m) }) { play(it) } }
}

@Composable
private fun Discover(onOpen: (Mood) -> Unit) {
    val cal = remember { Calendar.getInstance() }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val now = remember { forHour(hour).ifEmpty { MOODS.take(4) } }
    val daily = remember { moodOfTheDay(cal.get(Calendar.DAY_OF_YEAR)) }
    var cat by remember { mutableStateOf<Cat?>(null) }
    val list = MOODS.filter { cat == null || it.cat == cat }

    LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Text(greeting(hour), color = SUB, fontSize = 15.sp)
                Text("What are you in the mood for?", color = INK, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(16.dp))
                Hero(daily, "Mood of the day") { onOpen(daily) }
                Spacer(Modifier.height(18.dp))
                Text("Right now", color = INK, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(now) { m -> Tile(m, Modifier.width(150.dp).height(96.dp)) { onOpen(m) } }
                }
                Spacer(Modifier.height(18.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Chip("All", cat == null) { cat = null } }
                    items(Cat.entries) { c -> Chip(c.label, cat == c) { cat = if (cat == c) null else c } }
                }
            }
        }
        items(list, key = { it.id }) { m -> Tile(m, Modifier.fillMaxWidth().height(110.dp)) { onOpen(m) } }
    }
}

@Composable
private fun Chip(t: String, on: Boolean, click: () -> Unit) {
    Text(t, color = if (on) Color.White else INK, fontSize = 13.sp, fontWeight = FontWeight.Medium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) ACCENT else CARD).clickable(onClick = click).padding(horizontal = 14.dp, vertical = 8.dp))
}

@Composable
private fun Hero(m: Mood, label: String, click: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(22.dp)).background(moodBrush(m)).clickable(onClick = click).padding(18.dp)) {
        Icon(m.icon, null, tint = Color.White.copy(alpha = 0.22f), modifier = Modifier.align(Alignment.CenterEnd).size(110.dp))
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(label.uppercase(), color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(m.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(m.tagline, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
        }
    }
}

@Composable
private fun Tile(m: Mood, modifier: Modifier, click: () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(16.dp)).background(moodBrush(m)).clickable(onClick = click).padding(12.dp)) {
        Icon(m.icon, null, tint = Color.White.copy(alpha = 0.25f), modifier = Modifier.align(Alignment.BottomEnd).size(54.dp))
        Text(m.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopStart))
    }
}

@Composable
private fun Saved(favs: Set<String>, onOpen: (Mood) -> Unit) {
    val list = MOODS.filter { it.id in favs }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Saved", color = INK, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        if (list.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Tap the heart on a mood to keep it here.", color = SUB, fontSize = 15.sp)
        } else LazyColumn(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.id }) { m -> Tile(m, Modifier.fillMaxWidth().height(84.dp)) { onOpen(m) } }
        }
    }
}

@Composable
private fun SettingsTab(provider: Provider, onGuide: () -> Unit, onKeys: () -> Unit, set: (Provider) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Settings", color = INK, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Open playlists in", color = SUB, fontSize = 14.sp, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
        Provider.entries.forEach { p ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).background(CARD).clickable { set(p) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = p == provider, onClick = { set(p) })
                Column(Modifier.padding(start = 6.dp)) {
                    Text(p.label, color = INK, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text(p.note, color = SUB, fontSize = 12.sp)
                }
            }
        }
        KeysSection(onKeys)
        Text("ipAudiophile Connect does not play music itself. It opens a search for the playlist in the app you choose, so you need that app installed and your own account there. No ads and no tracking. If you connect Spotify or YouTube in Library, your key, sign-in and playlists stay between your phone and that service.",
            color = SUB, fontSize = 12.sp, modifier = Modifier.padding(top = 20.dp))
        Text("Open-source: Jetpack Compose, Material 3 and Kotlin, under the Apache License 2.0 (apache.org/licenses/LICENSE-2.0).", color = SUB, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        TextButton(onClick = onGuide) { Text("Show the setup guide", color = ACCENT) }
        Text("ipAudiophile Connect is not affiliated with or endorsed by any music service.", color = SUB, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

/** Library tab while no music service has a Client ID yet. */
@Composable
private fun NoKeys(openSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.LibraryMusic, null, tint = ACCENT, modifier = Modifier.size(44.dp))
        Text("Your playlists", color = INK, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
        Text("To see your Spotify or YouTube playlists here, add your own free key in Settings. No key is built into this app.",
            color = SUB, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 18.dp))
        Button(onClick = openSettings, colors = ButtonDefaults.buttonColors(containerColor = ACCENT)) { Text("Open Settings") }
    }
}

private val SPOTIFY_STEPS = """
    1. Open developer.spotify.com/dashboard and sign in with your Spotify account.
    2. Tap Create app. Any name and description. For the API choose Web API.
    3. Add the Redirect URI shown below exactly as it is (use Copy), then save.
    4. Open the app's Settings in the dashboard, copy the Client ID and paste it above. Never paste the Client secret.
    5. Open the Library tab and tap Connect Spotify.

    Playing songs from here needs Spotify Premium. The app can stay in Spotify's development mode, which is fine for your own use.
""".trimIndent()

private val YOUTUBE_STEPS = """
    1. Open console.cloud.google.com, create a project, and turn on YouTube Data API v3 (APIs & Services, Library).
    2. Open the OAuth consent screen: choose External, fill in the basics, and under Test users add your own Google account.
    3. Open Credentials, Create credentials, OAuth client ID. Application type: Android. Enter the package name and SHA-1 shown below (use Copy).
    4. Copy the Client ID (it ends with .apps.googleusercontent.com), paste it above and tap Save.
    5. Open the Library tab and tap Connect YouTube. Google may say the app is unverified. That is normal for your own test app: choose Continue.

    The SHA-1 belongs to this installed copy of the app. If you later install a copy signed with a different key, make a new client for it.
""".trimIndent()

/** Settings block where the person adds their own Spotify and YouTube Client IDs. */
@Composable
private fun KeysSection(onChanged: () -> Unit) {
    val ctx = LocalContext.current
    Text("Your own keys (optional)", color = SUB, fontSize = 14.sp, modifier = Modifier.padding(top = 22.dp, bottom = 4.dp))
    Text("The Library tab needs your own free developer key from Spotify and/or Google. Nothing is built into this app, and what you paste stays on this phone.",
        color = SUB, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
    KeyCard("spotify", "Spotify", SPOTIFY_STEPS, listOf("Redirect URI" to Keys.SPOTIFY_REDIRECT), onChanged)
    KeyCard("youtube", "YouTube", YOUTUBE_STEPS, listOf("Package name" to ctx.packageName, "SHA-1 fingerprint" to Keys.signingSha1(ctx)), onChanged)
}

@Composable
private fun KeyCard(which: String, title: String, steps: String, facts: List<Pair<String, String>>, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    var saved by remember { mutableStateOf(Keys.typed(ctx, which)) }
    var text by remember { mutableStateOf(saved) }
    var error by remember { mutableStateOf<String?>(null) }
    var help by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(14.dp)).background(CARD).padding(14.dp)) {
        Text(title, color = INK, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = text, onValueChange = { text = it; error = null }, singleLine = true, label = { Text("$title Client ID") },
            isError = error != null,
            supportingText = { Text(error ?: if (saved.isNotEmpty() && text.trim() == saved) "Saved on this phone" else "Not set") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ACCENT, focusedLabelColor = ACCENT, cursorColor = ACCENT, focusedTextColor = INK, unfocusedTextColor = INK),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    val e = Keys.save(ctx, which, text)
                    error = e
                    if (e == null) { saved = text.trim(); text = saved; onChanged() }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ACCENT),
            ) { Text("Save") }
            if (saved.isNotEmpty() || text.isNotEmpty()) TextButton(onClick = { Keys.save(ctx, which, ""); saved = ""; text = ""; error = null; onChanged() }) { Text("Clear", color = SUB) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { help = !help }) { Text(if (help) "Hide steps" else "How to get one", color = ACCENT) }
        }
        if (help) {
            Text(steps, color = INK, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 6.dp))
            facts.forEach { (k, v) ->
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(k, color = SUB, fontSize = 11.sp)
                        Text(v.ifBlank { "unavailable" }, color = INK, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    TextButton(onClick = { clip.setText(AnnotatedString(v)); Toast.makeText(ctx, "Copied", Toast.LENGTH_SHORT).show() }, enabled = v.isNotBlank()) { Text("Copy", color = ACCENT) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Detail(m: Mood, provider: Provider, fav: Boolean, close: () -> Unit, toggleFav: () -> Unit, play: (String) -> Unit) {
    ModalBottomSheet(onDismissRequest = close, containerColor = CARD, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 28.dp)) {
            Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(18.dp)).background(moodBrush(m)).padding(16.dp)) {
                Icon(m.icon, null, tint = Color.White.copy(alpha = 0.25f), modifier = Modifier.align(Alignment.CenterEnd).size(80.dp))
                Column(Modifier.align(Alignment.BottomStart)) {
                    Text(m.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(m.tagline, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
                Icon(if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, "Save", tint = Color.White,
                    modifier = Modifier.align(Alignment.TopEnd).clip(CircleShape).clickable(onClick = toggleFav).padding(4.dp).size(26.dp))
            }
            Text("Pick a flavour. It opens in ${provider.label}.", color = SUB, fontSize = 13.sp, modifier = Modifier.padding(vertical = 12.dp))
            m.flavours.forEach { (label, q) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).background(BG).clickable { play(q) }.padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayCircle, null, tint = ACCENT, modifier = Modifier.size(28.dp))
                    Text(label, color = INK, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 12.dp).weight(1f))
                    Icon(Icons.Filled.OpenInNew, null, tint = SUB, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

private val STEPS = listOf(
    "Welcome" to "ipAudiophile Connect helps you find music for your mood and opens it in the music app you already use.\n\nIt plays nothing itself, has no ads, and keeps your choices on your phone.",
    "Pick a scene" to "On Discover, choose a mood, a focus mode, an activity or the weather, then pick a flavour. It opens a search for that kind of playlist in your music app.\n\nTap the heart on a scene to keep it in Saved.",
    "Choose your music app" to "In Settings, choose Spotify, YouTube Music or any music app.\n\nThat app must be installed on your phone, and you need your own account in it.",
    "Your playlists (optional)" to "The Library tab can show your Spotify and YouTube playlists and liked songs. For that, add your own free key in Settings (\"Your own keys\" has the steps). Then tap Connect, sign in on the service's own page, and open any list in its app. This app never sees your password.\n\nSpotify playback needs Premium. Google may show an \"unverified app\" notice for your own test app: that is normal.",
    "Use it with ipAudiophile Stream" to "Install ipAudiophile Stream, open Streaming Apps and turn on Streaming Mode. Allow notification access when Android asks.\n\nThen whatever plays in Spotify or another music app shows on the touch wheel, with its cover and controls.",
)

/** First-run setup guide; also reachable from Settings. */
@Composable
private fun Guide(done: () -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    Box(
        Modifier.fillMaxSize().background(BG)
            .clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) {}
            .statusBarsPadding().navigationBarsPadding().padding(24.dp)
    ) {
        Column(Modifier.align(Alignment.CenterStart)) {
            Text("${i + 1} of ${STEPS.size}", color = SUB, fontSize = 13.sp)
            Text(STEPS[i].first, color = INK, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text(STEPS[i].second, color = INK, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.padding(top = 16.dp))
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { if (i == 0) done() else i-- }) { Text(if (i == 0) "Skip" else "Back", color = SUB) }
            Button(onClick = { if (i == STEPS.lastIndex) done() else i++ }, colors = ButtonDefaults.buttonColors(containerColor = ACCENT)) { Text(if (i == STEPS.lastIndex) "Done" else "Next") }
        }
    }
}
