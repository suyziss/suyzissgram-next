# SuyzissGram Next

An independent Android Telegram client built with Kotlin, Jetpack Compose, Material 3 and the official TDLib JSON interface.

## Current status

**Foundation / early alpha.** The repository contains the Android application shell, AMOLED-capable Material 3 theme, a preview chat list, a TDLib JNI bridge and an asynchronous authentication-state client. The chat list still uses preview entries; live chat synchronization and message sending are not connected to the UI yet.

## Stack

- Kotlin + Jetpack Compose
- Material 3 with system dynamic colors and AMOLED dark palette
- MVVM / repository-oriented structure
- Kotlin Coroutines and Flow
- Official TDLib JSONJava interface over JNI
- GitHub Actions

## Build

The GitHub Actions workflow builds the official TDLib Android JNI runtime for **arm64-v8a**, packages it into the app, and builds a debug APK.

Open the project in Android Studio with JDK 17 and Android SDK 35. For a local build, first provide the matching TDLib native library at `app/src/main/jniLibs/arm64-v8a/libtdjsonjava.so`, then run:

```bash
gradle :app:assembleDebug
```

## Telegram API credentials

A real client needs its own Telegram API ID and API hash. Obtain credentials through Telegram's official developer portal and provide them locally through the app's future first-run setup. Do not hardcode credentials in source code, publish them in GitHub Actions logs, or commit local configuration files.

## Security

- TDLib stores its local database under the app's private internal files directory.
- Never commit Telegram session data, API secrets, signing keys, or personal account data.
- This project is independent and is not affiliated with Telegram.
- Use of Telegram's API and TDLib must comply with Telegram's terms and policies.

## License

Application source licensing will be documented before the first public release. TDLib is distributed under the Boost Software License 1.0.
