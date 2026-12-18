package com.ipaudiophile.connect

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Cover images from Spotify, kept in memory only. Spotify's terms ask that its songs and playlists are shown with their cover art. */
object Pics {
    private val cache = LruCache<String, ImageBitmap>(80)

    fun load(url: String): ImageBitmap? {
        cache.get(url)?.let { return it }
        val c = URL(url).openConnection() as HttpURLConnection
        return try {
            c.connectTimeout = 8000; c.readTimeout = 8000
            BitmapFactory.decodeStream(c.inputStream)?.asImageBitmap()?.also { cache.put(url, it) }
        } catch (_: Exception) { null } finally { c.disconnect() }
    }
}

@Composable
fun UrlArt(url: String?, modifier: Modifier) {
    val img = produceState<ImageBitmap?>(null, url) {
        value = if (url == null) null else withContext(Dispatchers.IO) { Pics.load(url) }
    }.value
    Box(modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFD8C6A3)), contentAlignment = Alignment.Center) {
        if (img != null) Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Filled.MusicNote, null, tint = Color(0xFF8A0303))
    }
}
