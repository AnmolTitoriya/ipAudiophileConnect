import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing: keystore.properties (storeFile, storePassword, keyAlias, keyPassword) lives OUTSIDE the repo.
// Point KEYSTORE_PROPERTIES at it, or keep it in <home>/ipAudiophile Stream-signing/. Without it the release build is signed with the debug key.
val keystoreProps = Properties().apply {
    val f = file(System.getenv("KEYSTORE_PROPERTIES") ?: "${System.getProperty("user.home")}/ipAudiophile Stream-signing/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

// Spotify app Client ID (public, no secret). Put connect.spotifyClientId=... in ~/.gradle/gradle.properties; empty hides sign-in.
val spotifyClientId = (project.findProperty("connect.spotifyClientId") as String?) ?: ""
// Google OAuth client ID (type Android, package com.ipaudiophile.connect). Put connect.youtubeClientId=... in ~/.gradle/gradle.properties; empty hides YouTube.
val youtubeClientId = (project.findProperty("connect.youtubeClientId") as String?) ?: ""

android {
    namespace = "com.ipaudiophile.connect"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.ipaudiophile.connect"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField("String", "SPOTIFY_CLIENT_ID", "\"$spotifyClientId\"")
        buildConfigField("String", "YOUTUBE_CLIENT_ID", "\"$youtubeClientId\"")
    }
    signingConfigs {
        if (keystoreProps.containsKey("storeFile")) create("upload") {
            storeFile = file(keystoreProps.getProperty("storeFile"))
            storePassword = keystoreProps.getProperty("storePassword")
            keyAlias = keystoreProps.getProperty("keyAlias")
            keyPassword = keystoreProps.getProperty("keyPassword")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("upload") ?: signingConfigs.getByName("debug")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
}
