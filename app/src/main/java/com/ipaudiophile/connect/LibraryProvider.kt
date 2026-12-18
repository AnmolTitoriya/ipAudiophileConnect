package com.ipaudiophile.connect

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle

/**
 * Lets ipAudiophile Stream show this app's Spotify library on the wheel. Only apps signed with the same key can call it
 * (see the READ_LIBRARY permission in the manifest). Paths: /status, /playlists, /liked, /tracks/<playlistId>.
 * call("play") asks Spotify to start something on the user's active Spotify device.
 */
class LibraryProvider : ContentProvider() {
    private val sp by lazy { Spotify(context!!) }

    override fun onCreate() = true

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val seg = uri.pathSegments
        return when (seg.firstOrNull()) {
            "status" -> MatrixCursor(arrayOf("connected")).apply { addRow(arrayOf(if (sp.connected) 1 else 0)) }
            "playlists" -> MatrixCursor(arrayOf("id", "name", "owner", "count")).also { c ->
                sp.playlists()?.forEach { c.addRow(arrayOf(it.id, it.name, it.owner, it.count)) }
            }
            "liked" -> trackCursor(sp.liked(300))
            "tracks" -> trackCursor(seg.getOrNull(1)?.let { sp.tracksOf(it) })
            else -> null
        }
    }

    private fun trackCursor(l: List<STrack>?) = MatrixCursor(arrayOf("id", "title", "artist", "album")).also { c ->
        l?.forEach { c.addRow(arrayOf(it.id, it.title, it.artist, it.album)) }
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val ok = when (method) {
            "play" -> sp.play(extras?.getString("context"), extras?.getStringArray("uris")?.toList(), extras?.getString("offset"))
            "search_play" -> arg != null && sp.searchPlay(arg)
            else -> false
        }
        return Bundle().apply { putBoolean("ok", ok) }
    }

    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
}
