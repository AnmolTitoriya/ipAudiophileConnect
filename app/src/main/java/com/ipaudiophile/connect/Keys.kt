package com.ipaudiophile.connect

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest

/**
 * The Client IDs behind the Library tab. No key is built into this app: each person makes their own free developer app at
 * Spotify and/or Google and pastes its Client ID in Settings. A Client ID is public by design (sign-in uses PKCE, so there is
 * no secret). It is stored only on this phone and sent only to Spotify or Google as part of sign-in.
 * A key given at build time (BuildConfig, empty by default) is used only when nothing was typed in.
 */
object Keys {
    const val SPOTIFY_REDIRECT = "ipaudiophileconnect://callback"
    const val YOUTUBE_REDIRECT = "com.ipaudiophile.connect:/oauth2redirect"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("keys", Context.MODE_PRIVATE)

    fun spotify(ctx: Context): String = typed(ctx, "spotify").ifBlank { BuildConfig.SPOTIFY_CLIENT_ID }
    fun youtube(ctx: Context): String = typed(ctx, "youtube").ifBlank { BuildConfig.YOUTUBE_CLIENT_ID }

    /** What the user typed, empty if nothing. */
    fun typed(ctx: Context, which: String): String = prefs(ctx).getString(which, "")?.trim().orEmpty()

    /** Saves [value] (blank clears it). Returns null when saved, or a short message saying what is wrong with the value. */
    fun save(ctx: Context, which: String, value: String): String? {
        val v = value.trim()
        if (v.isNotEmpty()) problem(which, v)?.let { return it }
        // tokens belong to the old key's app: a different key means signing in again
        if (v != typed(ctx, which)) ctx.getSharedPreferences(which, Context.MODE_PRIVATE).edit().clear().apply()
        prefs(ctx).edit().apply { if (v.isEmpty()) remove(which) else putString(which, v) }.apply()
        return null
    }

    private fun problem(which: String, v: String): String? = when {
        v.any { it.isWhitespace() } -> "A Client ID has no spaces."
        which == "spotify" && !Regex("[0-9a-fA-F]{32}").matches(v) ->
            "A Spotify Client ID is 32 letters and numbers. Do not paste the Client secret."
        which == "youtube" && !v.endsWith(".apps.googleusercontent.com") ->
            "A Google Client ID ends with .apps.googleusercontent.com."
        else -> null
    }

    /** SHA-1 of the certificate this copy of the app is signed with, as Google Cloud asks for it (AA:BB:...). */
    @Suppress("DEPRECATION")
    fun signingSha1(ctx: Context): String = try {
        val pm = ctx.packageManager
        val sigs = if (Build.VERSION.SDK_INT >= 28) {
            val i = pm.getPackageInfo(ctx.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
            if (i == null) emptyArray() else if (i.hasMultipleSigners()) i.apkContentsSigners else i.signingCertificateHistory.reversedArray()   // newest first
        } else pm.getPackageInfo(ctx.packageName, PackageManager.GET_SIGNATURES).signatures
        val s = sigs?.firstOrNull()
        if (s == null) "" else MessageDigest.getInstance("SHA-1").digest(s.toByteArray()).joinToString(":") { "%02X".format(it) }
    } catch (_: Exception) { "" }
}
