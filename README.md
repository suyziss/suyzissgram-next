# SuyzissGram Next

An independent Android Telegram client built with Kotlin, Jetpack Compose Material 3 and TDLib.

## Current alpha (0.2.0-alpha01)
- TDLib-backed phone, verification-code and two-step verification screens.
- Live main chat list, chat search, chat history and text message sending.
- AMOLED-friendly Material 3 interface with Chats, Contacts and Settings navigation.
- Private TDLib database in the app's internal storage.
- ARM64 Android CI build.

## Configure Telegram API credentials
Create your own API ID and API hash through Telegram's official developer portal. Never commit them to the repository or paste them into chat. Add these GitHub Actions repository secrets:
- `TELEGRAM_API_ID`
- `TELEGRAM_API_HASH`

The workflow passes them to Gradle at build time. Without these secrets, CI still produces a setup build, but Telegram sign-in is unavailable.

## Architecture
This project uses TDLib. exteraGram is based on Telegram's official Android sources and is licensed under GPL-3.0-or-later with additional terms for its name and logo. SuyzissGram is an independent implementation: feature ideas are reimplemented in Compose rather than copying exteraGram source files.

## Build
```bash
./gradlew :app:assembleDebug
```
