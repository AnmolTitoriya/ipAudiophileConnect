package com.ipaudiophile.connect

import android.content.Context

/** A music service whose playlists the Library tab can list: Spotify or YouTube. */
interface Source {
    val name: String
    /** Whose sign-in page opens, for the on-screen explanation. */
    val host: String
    val blurb: String
    val attribution: String
    val likedLabel: String
    val configured: Boolean
    val connected: Boolean

    fun signIn()
    fun signOut()
    fun playlists(): List<SPlaylist>?
    fun liked(max: Int): List<STrack>?
    fun tracksOf(id: String): List<STrack>?

    /** Starts [list][i]. Call off the main thread. [playlistId] is null for the liked list. Returns false if it could not start. */
    fun playFrom(ctx: Context, playlistId: String?, list: List<STrack>, i: Int): Boolean
    fun openTrack(ctx: Context, id: String)
    fun openPlaylist(ctx: Context, id: String)

    /** True when this service can show what is playing and skip tracks without opening its app. */
    val hasTransport: Boolean get() = false
    /** What is playing now, or null if nothing is. Call off the main thread. */
    fun nowPlaying(): SNow? = null
    /** "previous", "next", "pause" or "play". Call off the main thread. Returns false if the service refused. */
    fun transport(action: String): Boolean = false
}

class SNow(val title: String, val artist: String, val img: String?, val playing: Boolean)
