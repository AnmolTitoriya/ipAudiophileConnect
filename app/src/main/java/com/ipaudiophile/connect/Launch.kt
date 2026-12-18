package com.ipaudiophile.connect

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore

enum class Provider(val label: String, val note: String) {
    SPOTIFY("Spotify", "Opens a Spotify search for the playlist"),
    YTMUSIC("YouTube Music", "Opens a YouTube Music search"),
    ANY("Any music app", "Asks your default music app to search"),
}

/** Opens [query] in the chosen music app. The app does not play anything itself and needs no sign-in. Returns false if nothing could open it. */
fun openPlaylist(ctx: Context, provider: Provider, query: String): Boolean {
    val q = Uri.encode(query)
    val tries = when (provider) {
        Provider.SPOTIFY -> listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:$q")).setPackage("com.spotify.music"),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/search/$q")),
        )
        Provider.YTMUSIC -> listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/search?q=$q")).setPackage("com.google.android.apps.youtube.music"),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/search?q=$q")),
        )
        Provider.ANY -> listOf(
            Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH)
                .putExtra(SearchManager.QUERY, query)
                .putExtra(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*"),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/search?q=$q")),
        )
    }
    for (i in tries) {
        try {
            ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        } catch (_: Exception) {
        }
    }
    return false
}
