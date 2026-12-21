package com.ipaudiophile.connect

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

class SPlaylist(val id: String, val name: String, val owner: String, val count: Int, val img: String? = null)
class STrack(val id: String, val title: String, val artist: String, val album: String, val img: String? = null)

/**
 * Spotify sign-in (Authorization Code with PKCE, no client secret) and read-only library calls.
 * Tokens are kept in this app's private storage and are sent only to Spotify.
 */
class Spotify(private val ctx: Context) : Source {
    private val p = ctx.getSharedPreferences("spotify", Context.MODE_PRIVATE)
    private val redirect = Keys.SPOTIFY_REDIRECT
    private val clientId get() = Keys.spotify(ctx)   // typed in Settings; read each time so a change applies at once

    override val name = "Spotify"
    override val host = "Spotify"
    override val blurb = "See your Spotify playlists and Liked Songs here, and open any of them with one tap."
    override val likedLabel = "Liked Songs"
    override val attribution = "Music information from Spotify. Spotify is a trademark of Spotify AB; this app is not affiliated with Spotify."
    override val configured get() = clientId.isNotBlank()
    override val connected get() = p.getString("refresh", null) != null

    override fun playFrom(ctx: Context, playlistId: String?, list: List<STrack>, i: Int): Boolean =
        if (playlistId == null) play(null, list.drop(i).take(100).map { "spotify:track:${it.id}" }, null)
        else play("spotify:playlist:$playlistId", null, "spotify:track:${list[i].id}")

    override fun openTrack(ctx: Context, id: String) = openSpotify(ctx, "track", id)
    override fun openPlaylist(ctx: Context, id: String) = openSpotify(ctx, "playlist", id)

    override fun signIn() {
        val verifier = ByteArray(48).also { SecureRandom().nextBytes(it) }.let { Base64.encodeToString(it, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING) }
        p.edit().putString("verifier", verifier).apply()
        val challenge = Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray()), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val url = "https://accounts.spotify.com/authorize?response_type=code" +
            "&client_id=" + enc(clientId) + "&redirect_uri=" + enc(redirect) +
            "&scope=" + enc("user-library-read playlist-read-private playlist-read-collaborative user-modify-playback-state user-read-playback-state") +
            "&code_challenge_method=S256&code_challenge=" + challenge
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override fun signOut() = p.edit().clear().apply()

    /** Finishes sign-in from the ipaudiophileconnect://callback?code=... redirect. Call off the main thread. */
    fun handleRedirect(data: Uri): Boolean {
        val code = data.getQueryParameter("code") ?: return false
        val verifier = p.getString("verifier", null) ?: return false
        return token("grant_type=authorization_code&code=${enc(code)}&redirect_uri=${enc(redirect)}&code_verifier=${enc(verifier)}")
    }

    private fun token(body: String): Boolean {
        val c = URL("https://accounts.spotify.com/api/token").openConnection() as HttpURLConnection
        return try {
            c.requestMethod = "POST"; c.doOutput = true
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            c.outputStream.use { it.write(("client_id=" + enc(clientId) + "&" + body).toByteArray()) }
            if (c.responseCode != 200) return false
            val j = JSONObject(c.inputStream.bufferedReader().readText())
            p.edit().putString("access", j.getString("access_token"))
                .putLong("expires", System.currentTimeMillis() + j.optLong("expires_in", 3600) * 1000 - 60_000)
                .apply { if (j.has("refresh_token")) putString("refresh", j.getString("refresh_token")) }.apply()
            true
        } catch (_: Exception) { false } finally { c.disconnect() }
    }

    private fun access(): String? {
        if (System.currentTimeMillis() < p.getLong("expires", 0)) p.getString("access", null)?.let { return it }
        val r = p.getString("refresh", null) ?: return null
        return if (token("grant_type=refresh_token&refresh_token=${enc(r)}")) p.getString("access", null) else null
    }

    /** GET [url] and return the JSON, or null on any failure (offline, token revoked, not allowed for this app). */
    private fun get(url: String): JSONObject? {
        val t = access() ?: return null
        val c = URL(url).openConnection() as HttpURLConnection
        return try {
            c.setRequestProperty("Authorization", "Bearer $t")
            if (c.responseCode != 200) null else JSONObject(c.inputStream.bufferedReader().readText())
        } catch (_: Exception) { null } finally { c.disconnect() }
    }

    /**
     * Starts playback through the Spotify API. If Spotify has no active device (404), it picks one Spotify already knows about
     * (the phone first) so the Spotify app does not have to come to the front. Needs Premium. Call off the main thread.
     */
    fun play(context: String?, uris: List<String>?, offset: String?): Boolean {
        val t = access() ?: return false
        val body = JSONObject().apply {
            if (context != null) {
                put("context_uri", context)
                if (offset != null) put("offset", JSONObject().put("uri", offset))
            } else put("uris", JSONArray(uris ?: return false))
        }.toString()
        val base = "https://api.spotify.com/v1/me/player/play"
        var code = put(t, base, body)
        if (code == 404) {
            // no active Spotify device: wake the Spotify app in the background (no screen change), then wait for it to appear
            var dev = pickDevice()
            if (dev == null) {
                wakeSpotify()
                for (n in 1..8) { Thread.sleep(700); dev = pickDevice(); if (dev != null) break }
            }
            if (!dev.isNullOrBlank()) code = put(t, "$base?device_id=" + enc(dev), body)
            android.util.Log.w("ipAudiophile Connect", "play retry, device=${dev != null} code=$code")
        }
        android.util.Log.w("ipAudiophile Connect", "play code=$code")
        return code in 200..204
    }

    override val hasTransport get() = true

    override fun nowPlaying(): SNow? {
        val j = get("https://api.spotify.com/v1/me/player?additional_types=track&market=from_token") ?: return null   // 204 (nothing playing) comes back as null
        val item = j.optJSONObject("item") ?: return null
        val artists = item.optJSONArray("artists")?.let { a -> (0 until a.length()).joinToString(", ") { a.getJSONObject(it).optString("name") } }.orEmpty()
        return SNow(item.optString("name"), artists, pickImg(item.optJSONObject("album")?.optJSONArray("images")), j.optBoolean("is_playing", false))
    }

    /** Skips or pauses through the Spotify API, so the Spotify app does not have to open. Needs Premium. */
    override fun transport(action: String): Boolean {
        val t = access() ?: return false
        val (method, path) = when (action) {
            "next" -> "POST" to "next"
            "previous" -> "POST" to "previous"
            "pause" -> "PUT" to "pause"
            else -> "PUT" to "play"
        }
        val base = "https://api.spotify.com/v1/me/player/$path"
        var code = send(t, method, base)
        if (code == 404) {
            val dev = pickDevice()
            if (!dev.isNullOrBlank()) code = send(t, method, "$base?device_id=" + enc(dev))
        }
        android.util.Log.w("ipAudiophile Connect", "transport $action code=$code")
        return code in 200..204
    }

    private fun send(token: String, method: String, url: String): Int {
        val c = URL(url).openConnection() as HttpURLConnection
        return try {
            c.requestMethod = method; c.doOutput = true
            c.setRequestProperty("Authorization", "Bearer $token")
            c.setFixedLengthStreamingMode(0)
            c.outputStream.close()
            c.responseCode
        } catch (e: Exception) { android.util.Log.w("ipAudiophile Connect", "transport failed", e); -1 } finally { c.disconnect() }
    }

    /** Searches Spotify for [q] and plays the top songs as a queue on the user's Spotify device. Call off the main thread. */
    fun searchPlay(q: String): Boolean {
        val j = get("https://api.spotify.com/v1/search?type=track&limit=10&market=from_token&q=" + enc(q)) ?: return false
        val arr = j.optJSONObject("tracks")?.optJSONArray("items") ?: return false
        val uris = (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.optString("uri")?.takeIf { u -> u.startsWith("spotify:track:") } }
        if (uris.isEmpty()) return false
        return play(null, uris, null)
    }

    private fun pickDevice(): String? {
        val d = get("https://api.spotify.com/v1/me/player/devices")?.optJSONArray("devices") ?: return null
        val list = (0 until d.length()).map { d.getJSONObject(it) }
        return (list.firstOrNull { it.optString("type") == "Smartphone" } ?: list.firstOrNull())?.optString("id")?.ifBlank { null }
    }

    /** Sends Spotify a play button press so its background service starts and the phone shows up as a Spotify device. */
    private fun wakeSpotify() {
        try {
            val e = { a: Int -> android.view.KeyEvent(a, android.view.KeyEvent.KEYCODE_MEDIA_PLAY) }
            for (a in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) {
                ctx.sendBroadcast(Intent(Intent.ACTION_MEDIA_BUTTON).setPackage("com.spotify.music").putExtra(Intent.EXTRA_KEY_EVENT, e(a)))
            }
        } catch (_: Exception) {}
    }

    private fun put(token: String, url: String, body: String): Int {
        val c = URL(url).openConnection() as HttpURLConnection
        return try {
            c.requestMethod = "PUT"; c.doOutput = true
            c.setRequestProperty("Authorization", "Bearer $token")
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.use { it.write(body.toByteArray()) }
            val code = c.responseCode
            if (code >= 400) android.util.Log.w("ipAudiophile Connect", "play error $code ${c.errorStream?.bufferedReader()?.readText()?.take(200)}")
            code
        } catch (e: Exception) { android.util.Log.w("ipAudiophile Connect", "play failed", e); -1 } finally { c.disconnect() }
    }

    private fun <T> pages(first: String, max: Int, parse: (JSONObject) -> T?): List<T>? {
        val out = ArrayList<T>()
        var next: String? = first
        while (next != null && out.size < max) {
            val j = get(next) ?: return if (out.isEmpty()) null else out
            val arr = j.optJSONArray("items") ?: break
            for (i in 0 until arr.length()) parse(arr.getJSONObject(i))?.let { out += it }
            next = if (j.isNull("next")) null else j.optString("next").ifBlank { null }
        }
        return out
    }

    override fun playlists(): List<SPlaylist>? = pages("https://api.spotify.com/v1/me/playlists?limit=50", 500) { o ->
        val id = o.optString("id"); if (id.isBlank()) return@pages null
        // the track count sits under "tracks" or "items" depending on the API version
        val n = o.optJSONObject("items")?.optInt("total", -1)?.takeIf { it >= 0 } ?: o.optJSONObject("tracks")?.optInt("total", 0) ?: 0
        SPlaylist(id, o.optString("name"), o.optJSONObject("owner")?.optString("display_name").orEmpty(), n, pickImg(o.optJSONArray("images")))
    }

    override fun liked(max: Int): List<STrack>? = pages("https://api.spotify.com/v1/me/tracks?limit=50&market=from_token", max) { o -> track(o.optJSONObject("track")) }

    override fun tracksOf(playlistId: String): List<STrack>? = pages("https://api.spotify.com/v1/playlists/$playlistId/items?limit=100&market=from_token", 1000) { o ->
        track(o.optJSONObject("item") ?: o.optJSONObject("track"))
    }

    private fun track(t: JSONObject?): STrack? {
        t ?: return null
        val id = t.optString("id"); if (id.isBlank() || id == "null") return null   // local files have no id
        // removed or region-blocked songs come back blank or flagged as not playable: leave them out
        if (t.optString("name").isBlank() || !t.optBoolean("is_playable", true)) return null
        val artists = t.optJSONArray("artists")?.let { a -> (0 until a.length()).joinToString(", ") { a.getJSONObject(it).optString("name") } }.orEmpty()
        return STrack(id, t.optString("name"), artists, t.optJSONObject("album")?.optString("name").orEmpty(), pickImg(t.optJSONObject("album")?.optJSONArray("images")))
    }

    /** A mid-sized cover from Spotify's list (they are ordered large to small). */
    private fun pickImg(a: org.json.JSONArray?): String? = a?.takeIf { it.length() > 0 }?.optJSONObject(it0(a))?.optString("url")?.ifBlank { null }

    private fun it0(a: org.json.JSONArray) = (a.length() - 1) / 2

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
}

/** Opens a Spotify item in the Spotify app (a web page if the app is missing). */
fun openSpotify(ctx: Context, kind: String, id: String) {
    val tries = listOf(
        Intent(Intent.ACTION_VIEW, Uri.parse("spotify:$kind:$id")).setPackage("com.spotify.music"),
        Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/$kind/$id")),
    )
    for (i in tries) try { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return } catch (_: Exception) {}
}
