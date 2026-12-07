# SuyzissGram Next

An independent Android Telegram client built with Kotlin, Jetpack Compose and TDLib.

## Project status

Early foundation. The initial milestone establishes the Android app structure, Material 3 design system, navigation shell and CI build. Telegram authentication and messaging will be enabled after the TDLib Android native runtime is integrated and verified.

## Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM / repository architecture
- Kotlin Coroutines and Flow
- TDLib (Telegram Database Library)
- GitHub Actions

## Requirements

- Android Studio with JDK 17
- Android SDK 35

## Build

Open the project in Android Studio and run the `app` configuration, or use the GitHub Actions workflow to build a debug APK.

## Important

This project is independent and is not affiliated with Telegram. It uses Telegram's official client API/TDLib and must comply with Telegram's API terms. Never commit API hashes, credentials, signing keys or user session data.
