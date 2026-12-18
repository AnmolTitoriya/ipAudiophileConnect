# ipAudiophile Connect

A mood and scene picker for Android, plus an optional library browser for your own Spotify and YouTube playlists. It opens playlists in your music app. Free, no ads, no tracking.

- **Discover**: 23 scenes (moods, focus, activities, evening, weather). Each scene has four search flavours that open in Spotify, YouTube Music or any default music app.
- **Saved**: favourite scenes, stored on the device.
- **Library**: lists your playlists and Liked Songs from Spotify and/or YouTube. Tapping a Spotify track asks Spotify to play it on your device (Premium needed); if that is not possible the app shows a message and stays open.
- **Settings > Your own keys**: paste your own free Spotify and/or Google Client ID. Nothing is built into the app.

Package `com.ipaudiophile.connect`, minSdk 26, Kotlin 2.0 and Jetpack Compose.

## Bring your own key

The app ships with no Spotify or Google keys. Each person creates their own free developer app and pastes its Client ID (a public value, never the secret) in Settings. The key is stored only on that phone. The app shows the exact steps and the values to copy.

**Spotify**
1. Create an app at the Spotify developer dashboard.
2. Add the redirect URI `ipaudiophileconnect://callback`.
3. Under User Management add the Spotify account you will sign in with (Development mode allows up to 5 users and needs a Premium owner).
4. Copy the Client ID into Settings, then open Library and tap Connect Spotify.

**YouTube**
1. Create a Google Cloud project and turn on YouTube Data API v3.
2. Set up the OAuth consent screen (External) and add your own Google account as a test user.
3. Create an OAuth client of type Android with the package name and SHA-1 shown in Settings.
4. Copy the Client ID into Settings, then open Library and tap Connect YouTube.

The YouTube Data API is free with a default quota of 10,000 units a day. In Testing mode Google expires sign-ins after 7 days.

## Build

Needs JDK 17 and the Android SDK (`ANDROID_HOME`). Run `gradlew assembleRelease`.

Optional: for your own private build you can bake default keys in with `connect.spotifyClientId=...` and `connect.youtubeClientId=...` in `~/.gradle/gradle.properties`. Do not publish a build made this way. By default both are empty.

Release signing reads `keystore.properties` from outside the repository. Without it the build is signed with the debug key. Never commit keystores, passwords or keys.

## Legal

- Free and non-commercial. Spotify's developer policy does not allow commercial apps that control Spotify playback, so do not add ads, payments or paid features.
- Each user agrees to Spotify's and Google's developer terms for their own key. The app never plays, records or downloads audio; sound comes from the Spotify or YouTube app.
- Not affiliated with or endorsed by Spotify, YouTube, Google or any music service. Spotify and YouTube are trademarks of their owners.
- Privacy policy: `store/privacy-policy.md`.

## Licence

Apache License 2.0, see `LICENSE`.
