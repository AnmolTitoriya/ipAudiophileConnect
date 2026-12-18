package com.ipaudiophile.connect

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * YouTube sign-in (Google OAuth, authorization code with PKCE, no client secret) and read-only playlist calls through the
 * YouTube Data API. Songs open in the YouTube Music app (or YouTube): this app never plays or downloads YouTube audio itself.
 */
class YouTube(private val ctx: Context) : Source {
    private val p = ctx.getSharedPreferences("youtube", Context.MODE_PRIVATE)
    private val redirect = Keys.YOUTUBE_REDIRECT
    private val clientId get() = Keys.youtube(ctx)   // typed in Settings; read each time so a change applies at once
    private val api = "https://www.googleapis.com/youtube/v3"

    override val name = "YouTube"
    override val host = "Google"
    override val blurb = "See your YouTube playlists and liked videos here, and open any of them in YouTube Music with one tap."
    override val likedLabel = "Liked videos"
    override val attribution = "Playlist information from YouTube. YouTube is a trademark of Google LLC; this app is not affiliated with YouTube. " +
        "By using it you agree to the YouTube Terms of Service (youtube.com/t/terms) and the Google Privacy Policy (policies.google.com/privacy). " +
        "You can remove this app's access at myaccount.google.com/permissions."
    override val configured get() = clientId.isNotBlank()
    override val connected get() = p.getString("refresh", null) != null

    override fun signIn() {
        val verifier = ByteArray(48).also { SecureRandom().nextBytes(it) }.let { Base64.encodeToString(it, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING) }
        p.edit().putString("verifier", verifier).apply()
        val challenge = Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray()), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val url = "https://accounts.google.com/o/oauth2/v2/auth?response_type=code" +
            "&client_id=" + enc(clientId) + "&redirect_uri=" + enc(redirect) +
            "&scope=" + enc("https://www.googleapis.com/auth/youtube.readonly") +
            "&access_type=offline&prompt=consent&code_challenge_method=S256&code_challenge=" + challenge
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override fun signOut() {
        // also ask Google to revoke the token, best effort
        val t = p.getString("refresh", null)
        p.edit().clear().apply()
        if (t != null) Thread {
            try {
                val c = URL("https://oauth2.googleapis.com/revoke").openConnection() as HttpURLConnection
                c.requestMethod = "POST"; c.doOutput = true
                c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                c.outputStream.use { it.write(("token=" + enc(t)).toByteArray()) }
                c.responseCode; c.disconnect()
            } catch (_: Exception) {}
        }.start()
    }

    /** Finishes sign-in from the com.ipaudiophile.connect:/oauth2redirect?code=... redirect. Call off the main thread. */
    fun handleRedirect(data: Uri): Boolean {
        val code = data.getQueryParameter("code") ?: return false
        val verifier = p.getString("verifier", null) ?: return false
        return token("grant_type=authorization_code&code=${enc(code)}&redirect_uri=${enc(redirect)}&code_verifier=${enc(verifier)}")
    }

    private fun token(body: String): Boolean {
        val c = URL("https://oauth2.googleapis.com/token").openConnection() as HttpURLConnection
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

    private fun get(url: String): JSONObject? {
        val t = access() ?: return null
        val c = URL(url).openConnection() as HttpURLConnection
        return try {
            c.setRequestProperty("Authorization", "Bearer $t")
            if (c.responseCode != 200) null else JSONObject(c.inputStream.bufferedReader().readText())
        } catch (_: Exception) { null } finally { c.disconnect() }
    }

    /** Pages through a list endpoint; every page is 1 unit of the daily API quota. */
    private fun <T> pages(first: String, max: Int, parse: (JSONObject) -> T?): List<T>? {
        val out = ArrayList<T>()
        var token: String? = null
        do {
            val j = get(first + (token?.let { "&pageToken=" + enc(it) } ?: "")) ?: return if (out.isEmpty()) null else out
            val arr = j.optJSONArray("items") ?: break
            for (i in 0 until arr.length()) parse(arr.getJSONObject(i))?.let { out += it }
            token = j.optString("nextPageToken").ifBlank { null }
        } while (token != null && out.size < max)
        return out
    }

    private fun thumb(sn: JSONObject?): String? {
        val t = sn?.optJSONObject("thumbnails") ?: return null
        return (t.optJSONObject("medium") ?: t.optJSONObject("default"))?.optString("url")?.ifBlank { null }
    }

    override fun playlists(): List<SPlaylist>? = pages("$api/playlists?part=snippet,contentDetails&mine=true&maxResults=50", 500) { o ->
        val id = o.optString("id"); if (id.isBlank()) return@pages null
        val sn = o.optJSONObject("snippet")
        SPlaylist(id, sn?.optString("title").orEmpty(), sn?.optString("channelTitle").orEmpty(), o.optJSONObject("contentDetails")?.optInt("itemCount", 0) ?: 0, thumb(sn))
    }

    override fun liked(max: Int): List<STrack>? = items("LL", max)

    override fun tracksOf(id: String): List<STrack>? = items(id, 1000)

    private fun items(playlistId: String, max: Int): List<STrack>? =
        pages("$api/playlistItems?part=snippet&playlistId=${enc(playlistId)}&maxResults=50", max) { o ->
            val sn = o.optJSONObject("snippet") ?: return@pages null
            val vid = sn.optJSONObject("resourceId")?.optString("videoId").orEmpty()
            val title = sn.optString("title")
            // removed or private videos come back with a placeholder title and no picture: leave them out
            if (vid.isBlank() || title.isBlank() || title == "Deleted video" || title == "Private video") return@pages null
            val artist = sn.optString("videoOwnerChannelTitle").removeSuffix(" - Topic")
            STrack(vid, title, artist, "", thumb(sn))
        }

    /** YouTube has no "play on my device" call for this kind of app, so the song or playlist opens in YouTube Music. */
    override fun playFrom(ctx: Context, playlistId: String?, list: List<STrack>, i: Int): Boolean {
        val v = list[i].id
        return open(ctx, "https://music.youtube.com/watch?v=" + enc(v) + (playlistId?.let { "&list=" + enc(it) } ?: ""))
    }

    override fun openTrack(ctx: Context, id: String) { open(ctx, "https://music.youtube.com/watch?v=" + enc(id)) }

    override fun openPlaylist(ctx: Context, id: String) { open(ctx, "https://music.youtube.com/playlist?list=" + enc(id)) }

    private fun open(ctx: Context, url: String): Boolean {
        val tries = listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage("com.google.android.apps.youtube.music"),
            Intent(Intent.ACTION_VIEW, Uri.parse(url)),
        )
        for (i in tries) try { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return true } catch (_: Exception) {}
        return false
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
}
