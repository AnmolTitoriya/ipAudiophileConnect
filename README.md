# ipAudiophile Connect

A free Android app that helps you find music for your mood, and (optionally) shows your own Spotify and YouTube playlists inside the app.

- **Discover:** 23 scenes such as focus, rain, workout, late night and road trip. Each scene has four search flavours. Tap one and the app opens a search for that kind of playlist in Spotify, YouTube Music or whatever music app you choose.
- **Saved:** your favourite scenes, kept on your phone.
- **Library:** your Spotify playlists and Liked Songs, and your YouTube playlists. Tap a Spotify song and the app tells Spotify to play it. If Spotify cannot start it, the app shows a message and stays open.
- **Settings:** choose the music app, and paste your own Spotify and/or Google key (see below).

No ads, no tracking, no account with us. The app has no Spotify or Google key built in. If you want the Library tab, you make your own free key. It takes about 10 minutes and this page walks you through it.

Package `com.ipaudiophile.connect`. Android 8.0 or newer. Kotlin and Jetpack Compose.

> You only need keys for the **Library** tab. Discover and Saved work straight after installing, with nothing to set up.

---

## Prerequisites

Check this list first. You only need the parts for what you want to do.

**To install and use Discover and Saved**
- An Android phone with Android 8.0 or newer.
- A music app to open playlists in (Spotify, YouTube Music or any other). Without one, the app opens a web search instead.
- The ability to install an APK from outside the Play Store (you allow it once, see Part 1).

**To use the Library tab with Spotify**
- A Spotify account. **Spotify Premium** is needed to start songs from inside Connect. A free account can list playlists but cannot start playback.
- The Spotify app installed and signed in on the same phone, opened at least once. Once you are connected, the Library tab has a now-playing bar with previous, play or pause and next buttons that work without opening Spotify.
- A free Spotify developer account (the same login, created when you first open the dashboard).
- The email of every Spotify account that will sign in, ready to add under User Management. Development mode allows 5 people.
- A browser and a working internet connection. About 10 minutes.

**To use the Library tab with YouTube**
- A Google account.
- The YouTube Music or YouTube app, if you want songs to open there.
- A free Google Cloud project (no payment card is needed for this app, the YouTube Data API has a free daily quota).
- The package name and SHA-1 shown in Settings, copied into the Google page. A browser and about 15 minutes.

**To build the app yourself**
- JDK 17 (not 8, 11 or 21).
- Android SDK Platform 36, Build-Tools 35.0.0 and Platform-Tools. Android Studio installs these for you.
- Git (optional, you can download a ZIP instead).
- About 6 GB of free disk space, 4 GB or more of RAM, and internet for the first build.
- A phone with USB debugging on if you want to install with `adb`. Otherwise copy the APK to the phone.
- Windows 10 or 11, macOS or Linux.

**To publish your own fork**
- Your own signing key kept outside the repository, and no keys or passwords committed.

---

## Safety: only install the official file

**Never install this app, or any app, from a random APK.** Fake or "modded" copies of apps are a common way to steal passwords, bank details and accounts. A changed copy of ipAudiophile Connect could do the same.

Only install ipAudiophile Connect from one of these:
1. The **Releases** page of this GitHub repository.
2. A copy you built yourself from this code (see the build steps below).

Do **not** install a copy from a link in a comment, a direct message, Telegram or WhatsApp, a file-sharing site, or a page that says "premium unlocked", "pro" or "mod". If someone sends you a file, ask for the GitHub link instead. Report fake copies by opening an issue on this repository.

**Check the file before you install it** (optional but recommended):
- Windows: `certutil -hashfile app-release.apk SHA256` and compare with the checksum on the Release page.
- Check who signed it with `apksigner verify --print-certs app-release.apk` (part of the Android SDK build-tools). The official release is signed with this certificate:

      SHA-256: 26:25:4B:CC:0F:09:43:43:D7:B0:04:BE:0B:0C:9A:F3:AB:34:1A:F0:50:E6:50:93:9D:96:76:C1:C7:56:E2:8C

  If you built the app yourself, your own signing key gives a different value, which is normal.

**What the official app asks for:** internet access only. It has no storage, contacts or notification permissions. If a copy asks for more, such as SMS, contacts, camera, location or "display over other apps", delete it.

**Passwords:** enter your Spotify or Google password only on Spotify's or Google's own sign-in page, which opens in your browser. This app never asks for it. In Settings you paste only the public Client ID. Never paste a Client secret.

---

## Part 1. Install the app (no coding needed)

1. Get the file `app-release.apk`. Either download it from this repository's **Releases** page (if the owner has published one), or build it yourself with Part 3.
2. Copy it to your Android phone (USB cable, Google Drive, email to yourself, anything).
3. Tap the file on the phone. Android may say it blocks installs from this source. Tap **Settings**, switch on **Allow from this source**, go back and tap **Install**.
4. Open **ipAudiophile Connect**. A short guide appears the first time.

If Google Play Protect warns about an unknown app, that is because the app is not from the Play Store. Choose **Install anyway** only if you got the file from a place you trust.

---

## Part 2. Add your own key (for the Library tab)

You can do either one, or both. The app shows these same steps in **Settings > Your own keys > How to get one**, and has Copy buttons for the values you need. It is easiest to do this on your phone, with Connect open in one window and the browser in another.

### Spotify

What you need: a Spotify account. Playing songs from inside the app needs **Spotify Premium**. The app stays in Spotify's "development mode", which is fine for you and up to 4 other people you add.

1. In a browser go to `developer.spotify.com/dashboard` and sign in with your Spotify account. Accept the terms if it asks.
2. Tap **Create app**. Give it any name and description (for example "My Connect key").
3. In the **Redirect URIs** box type exactly `ipaudiophileconnect://callback` and tap **Add**. In the app, **Settings > Your own keys > Spotify > How to get one** shows this value with a Copy button.
4. Under "Which API/SDKs are you planning to use?" tick **Web API**. Accept the terms and tap **Save**.
5. Open the new app, tap **Settings**, and copy the **Client ID**. It is 32 letters and numbers. **Never copy the Client secret.** Connect does not need it and refuses it.
6. Still in the dashboard, open **User Management** and add the name and email of the Spotify account you will sign in with. Only people listed here can sign in.
7. In Connect, open **Settings > Your own keys > Spotify**, paste the Client ID and tap **Save**. It says "Saved on this phone".
8. Open the **Library** tab and tap **Connect Spotify**. Spotify's own page opens in the browser. Sign in and tap **Agree**. You return to Connect and your playlists appear.

Install the Spotify app on the same phone and sign in to it once. Connect uses it to play the music.

### YouTube

What you need: a Google account.

1. Go to `console.cloud.google.com` and sign in. Tap the project picker at the top, then **New project**, give it a name and **Create**.
2. In the left menu open **APIs & Services > Library**, search for **YouTube Data API v3** and tap **Enable**.
3. Open **APIs & Services > OAuth consent screen** (it may be called **Google Auth Platform**). Choose **External**. Fill in the app name, your email, and the developer email. Add the scope `.../auth/youtube.readonly` if it asks for scopes.
4. On the **Test users** page, add your own Google email address. Only listed users can sign in.
5. Open **Credentials > Create credentials > OAuth client ID**. For **Application type** choose **Android**.
6. In Connect, open **Settings > Your own keys > YouTube > How to get one**. Copy the **Package name** and the **SHA-1 fingerprint** from the bottom of that card (use the Copy buttons) and paste them into the two boxes on the Google page. If there is an option to enable the custom URI scheme, turn it on. Tap **Create**.
7. Copy the **Client ID**. It ends with `.apps.googleusercontent.com`.
8. In Connect, paste it under **Settings > Your own keys > YouTube** and tap **Save**.
9. Open the **Library** tab, tap **Connect YouTube** and sign in. Google may say the app is unverified. That is normal for your own test app: tap **Continue**.

The SHA-1 belongs to the installed copy of the app. If you later install a copy that was built with a different signing key, create a new Android client for it.

### If something goes wrong

| What you see | What it means and what to do |
| --- | --- |
| "A Spotify Client ID is 32 letters and numbers" | You pasted the wrong thing. Copy the **Client ID** (32 characters, no spaces), not the secret or the app name. |
| "A Google Client ID ends with .apps.googleusercontent.com" | Copy the whole Client ID from the Android OAuth client. |
| Spotify page says "INVALID_CLIENT: Invalid redirect URI" | The redirect in the dashboard is not exactly `ipaudiophileconnect://callback`. Fix it and save. |
| Spotify page says you are not registered for this app | Add your email under **User Management** in the Spotify dashboard (step 6). |
| "Could not load your playlists" | Check your internet, tap Refresh. If it still fails, the account is probably not in User Management. |
| Tapping a song says "Could not start playback" | Open the Spotify app once and play anything, then try again. Playback needs Premium. |
| YouTube error 400 or "access blocked" | The package name or SHA-1 on the Google client does not match the app, or your account is not a test user. Re-copy both from the app. |
| YouTube asks you to sign in again after about a week | Google ends test sign-ins after 7 days. Tap Connect YouTube again. |
| To remove everything | Tap **Disconnect** in the Library tab, then **Clear** next to the key. Uninstalling also removes it. |

---

## Part 3. Build it on your PC and install it on your phone (step by step)

This guide takes you from nothing installed to the app running on your phone. It is written for Windows 10 or 11, with notes for macOS and Linux. Allow about 30 minutes, most of it downloads. You do not need to know how to code.

### Part A. Get your phone ready

1. **Unlock Developer options.** On the phone open Settings, then About phone, and tap **Build number** 7 times. Enter your PIN if asked. You will see "You are now a developer".
2. **Turn on USB debugging.** Settings, System, **Developer options**, switch on **USB debugging**. On some phones the menu is under Settings, Additional settings.
3. **Plug the phone into the PC** with a data cable. A charge-only cable will not work. If the phone asks how to use USB, choose **File transfer**.
4. **Allow the computer.** The phone shows "Allow USB debugging?". Tick "Always allow from this computer" (only on your own PC) and tap **Allow**.

### Part B. Install the tools on your PC

Open **Windows Terminal** or **PowerShell** and run these one at a time. Accept any prompts. Close and reopen the terminal when they finish so Windows finds the new tools.

    winget install Microsoft.OpenJDK.17
    winget install Git.Git
    winget install Google.PlatformTools
    winget install Google.AndroidStudio

What each one is: Java 17 builds the app, Git downloads the code, Platform-Tools gives you `adb` (the link to your phone), and Android Studio installs the Android SDK.

Check Java: run `java -version`. It must say **17**. Versions 8, 11 and 21 will not work.

On macOS use Homebrew: `brew install openjdk@17 git android-platform-tools` and `brew install --cask android-studio`. On Ubuntu or Debian: `sudo apt install openjdk-17-jdk git adb`, then install Android Studio from developer.android.com/studio.

### Part C. Install the Android SDK parts

1. Open **Android Studio**. On the welcome screen choose **More Actions, SDK Manager** (or Tools, SDK Manager if a project is open).
2. On **SDK Platforms**, tick **Android 16 (API 36)**.
3. On **SDK Tools**, tick **Android SDK Build-Tools 35.0.0** and **Android SDK Platform-Tools**.
4. Click **Apply** and wait for the download.
5. Copy the **Android SDK Location** shown at the top. On Windows it is usually `C:\Users\YOU\AppData\Local\Android\Sdk`. You need it in Part E.

### Part D. Check the phone is connected

Run:

    adb devices

You should see a line with a serial number and the word `device`. Then you are connected.

| What you see | What to do |
| --- | --- |
| `unauthorized` | Unlock the phone and tap **Allow** on the USB debugging popup. Run `adb devices` again. |
| An empty list | Try another cable or USB port. Set the phone's USB mode to File transfer. Run `adb kill-server`, then `adb devices`. |
| `adb` is not recognised | Close and reopen the terminal. If it still fails, use the full path, for example `C:\Users\YOU\AppData\Local\Android\Sdk\platform-tools\adb.exe`. |
| Two devices listed | Unplug the other phone, or add `-s SERIALNUMBER` after `adb`. |

**No cable? Use Wi-Fi (Android 11 or newer).** The phone and PC must be on the same Wi-Fi.

1. On the phone, Developer options, switch on **Wireless debugging**, then tap **Pair device with pairing code**.
2. On the PC run `adb pair IP:PORT` using the address on that pairing screen, and type the 6 digit code.
3. Go back to the main Wireless debugging screen and run `adb connect IP:PORT` using the address shown there (it is a different port).

### Part E. Download and build the app

1. **Get the code.**

       git clone https://github.com/AnmolTitoriya/ipAudiophileConnect.git
       cd ipAudiophileConnect

   No Git? On the GitHub page choose **Code, Download ZIP**, unzip it, and open a terminal in that folder.
2. **Tell Gradle where the SDK is.** Create a file named `local.properties` in the project folder with one line, using the path from Part C. On Windows type each backslash twice and put a backslash before the colon:

       sdk.dir=C\:\\Users\\YOU\\AppData\\Local\\Android\\Sdk

   On macOS or Linux: `sdk.dir=/home/YOU/Android/Sdk`. If you open the folder in Android Studio, it creates this file for you.
3. **Build the app.**

       Windows:       gradlew.bat assembleRelease
       macOS / Linux: ./gradlew assembleRelease

   The first build downloads Gradle and the libraries and takes 3 to 10 minutes. It ends with `BUILD SUCCESSFUL`.
4. **Find the file.** It is at `app/build/outputs/apk/release/app-release.apk`. Without your own signing key it is signed with a debug key, which is fine for your own phone.

If the build fails, the usual causes are:

| Message | Fix |
| --- | --- |
| `SDK location not found` | Part E step 2: create `local.properties`, or set the `ANDROID_HOME` environment variable. |
| `Unsupported class file major version` or a Java error | You are not on Java 17. Run `java -version`. |
| Download or timeout errors | Check your internet, then run the same command again. |
| Strange errors after an earlier failed build | Run `gradlew.bat --stop` and build again. |

### Part F. Install it on the phone

With the phone connected (Part D) run:

    adb install -r app/build/outputs/apk/release/app-release.apk

It prints `Success`. The `-r` replaces an older copy and keeps its settings. Open the app from the launcher. If the install fails with a signature error, uninstall the old copy from the phone first (this deletes its settings).

No cable at all? Copy `app-release.apk` to the phone by Google Drive or email, tap it, and allow installs from that source.

### Part G. Optional: see and record the phone on your PC

    winget install Genymobile.scrcpy
    scrcpy

The phone screen appears on the PC and you can use the mouse to tap it. To record a clip on the phone itself:

    adb shell screenrecord /sdcard/demo.mp4
    adb pull /sdcard/demo.mp4

Press Ctrl+C to stop recording. Each clip is limited to 3 minutes.

### Part H. When you are done

1. Turn **USB debugging** (and Wireless debugging) off again in Developer options.
2. Run `adb kill-server` to stop the helper program.
3. Never share your `local.properties`, keystore or passwords.

Optional, for a private build only: you can bake default keys in by adding `connect.spotifyClientId=...` and `connect.youtubeClientId=...` to `~/.gradle/gradle.properties`. Do not share a build made this way. By default both are empty, so the shared app contains no keys.

Never commit keystores, passwords or keys. The `.gitignore` already excludes `*.jks`, `*.keystore`, `keystore.properties` and `local.properties`.

---

## Part 4. Use an AI assistant (Claude, ChatGPT, Gemini and others)

You can hand any step to an AI chat. Paste one of these prompts. Replace the text in `[brackets]`. **Never paste a Client secret, password, keystore or recovery code into an AI chat.** A Client ID is fine, it is public.

**Set up my Spotify key**

    I want to use the Library tab of the Android app ipAudiophile Connect. Guide me one step at a time through creating my own free Spotify developer app at developer.spotify.com/dashboard. The redirect URI must be exactly ipaudiophileconnect://callback, I need the Web API option, and I must add my own Spotify email under User Management. Tell me what to click, wait for me to say done after each step, and tell me which value is the Client ID. Remind me never to share the Client secret.

**Set up my YouTube key**

    I want to use the Library tab of the Android app ipAudiophile Connect with YouTube. Guide me one step at a time through the Google Cloud console: create a project, enable YouTube Data API v3, set up the OAuth consent screen as External with my own email as a test user, and create an OAuth client ID of type Android. My package name is com.ipaudiophile.connect and my SHA-1 is [paste the SHA-1 shown in the app]. Wait for me after each step.

**Fix an error**

    I am using ipAudiophile Connect on Android. When I [describe what you tapped] I see this message: "[exact message]". I already did these steps: [list]. Which Spotify or Google setting is most likely wrong, and what should I check first? Ask me for anything you need.

**Build the app for me**

    Help me build the Android app from this repository on [Windows / macOS / Linux]. I have never built an Android app. Check what I have installed (JDK 17, Android SDK platform 36 and build tools 35.0.0), tell me exactly what to install if anything is missing, then walk me through creating local.properties and running gradlew assembleRelease, one step at a time. Here is my error output when something fails: [paste].

**Let an AI coding tool do it** (Claude Code, Cursor, Copilot and similar, run inside the project folder)

    Read README.md. Build the release APK with the Gradle wrapper, fix any build problem you find, and tell me where the APK is. Do not commit anything, do not touch signing files, and do not print or store any key.

**Change the app**

    This is a Kotlin and Jetpack Compose Android app. The screens are in app/src/main/java/com/ipaudiophile/connect/MainActivity.kt, the Spotify code is in Spotify.kt, the YouTube code in YouTube.kt and the key storage in Keys.kt. I want to [describe the change]. Make the smallest change that works, keep the app free of ads and tracking, do not add any hard-coded API keys, and build it to confirm it compiles.

---

## How it is put together

```
app/src/main/java/com/ipaudiophile/connect/
  MainActivity.kt   screens: Discover, Saved, Library, Settings, setup guide
  Data.kt           the 23 scenes and their search flavours
  Launch.kt         opens a search in the music app you chose
  Keys.kt           your own Client IDs: validation, storage, SHA-1 of this install
  Spotify.kt        Spotify sign-in (PKCE, no client secret) and Web API calls
  YouTube.kt        Google sign-in (PKCE) and YouTube Data API calls
  Sources.kt        the common interface for Spotify and YouTube
  Library.kt        the Library tab
  Images.kt         cover and thumbnail loading
  LibraryProvider.kt  an optional content provider, protected by a signature permission
store/              privacy policy and Play data safety notes
docs/               privacy policy page
```

Tokens and keys are stored in the app's private storage and never leave your phone except to talk to Spotify or Google.

## Legal and good manners

- Free and non-commercial. Spotify's developer policy does not allow commercial apps that control Spotify playback, so do not add ads, payments or paid features.
- Each person uses their own key and accepts Spotify's and Google's developer terms for it. Please do not share one key between many people.
- The app never plays, records or downloads audio. The sound comes from the Spotify or YouTube app.
- Not affiliated with or endorsed by Spotify, YouTube, Google or any music service. Spotify and YouTube are trademarks of their owners.
- Privacy policy: `store/privacy-policy.md`.

## Licence

Apache License 2.0, see `LICENSE`.
