# SuyzissGram Next

An independent Telegram client for Android, built on the official [Telegram Android](https://github.com/TelegramMessenger/Telegram-Android) codebase.

SuyzissGram combines Telegram's familiar experience with its own visual identity, expanded chat customization and a planned plugin platform.

**Development:** Active  
**Languages:** [English](#english) · [Русский](#user-content-ru-section)

---

## English

### Navigation
- [About](#about)
- [Features](#features)
- [Build](#build)
- [Contributing](#contributing)
- [License](#license)

### About

SuyzissGram is being developed as a feature-rich, customizable Telegram client with a distinct design and an evolving set of tools.

### Features

- Telegram Android foundation
- Original SuyzissGram interface and branding
- Expanded chat and appearance customization
- Planned plugin system and developer SDK
- Android ARM64 build workflow

### Build

The project uses the official Telegram Android build environment. See the [upstream build instructions](https://github.com/TelegramMessenger/Telegram-Android).

GitHub Actions builds the `assembleAfatDebug` variant and uploads the APK artifact when successful.

Required repository secrets:
- `TELEGRAM_API_ID`
- `TELEGRAM_API_HASH`
- `GOOGLE_MAPS_API_KEY` (optional; Maps features remain unavailable when omitted)

For local builds, provide `GOOGLE_MAPS_API_KEY` as a Gradle project property or environment variable. Restrict the key in Google Cloud Console to the Android package name and signing certificate fingerprints used by your builds.

For a local build:

```bash
./gradlew :TMessagesProj_App:assembleAfatDebug
```

### Contributing

Contributions and ideas are welcome. Please preserve upstream notices, follow the applicable licenses and never commit API credentials or signing keys.

### License

SuyzissGram is distributed under **GNU GPL-2.0-only**. It includes code from [Telegram for Android](https://github.com/TelegramMessenger/Telegram-Android), which is also licensed under GPL-2.0. The full license text is available in the [LICENSE](LICENSE) file. Preserve all upstream copyright notices; third-party components may have separate licenses.

SuyzissGram is an independent, unofficial project and is not affiliated with Telegram.

---

<a id="ru-section"></a>

## Русский

### Навигация
- [О проекте](#user-content-ru-about)
- [Возможности](#user-content-ru-features)
- [Сборка](#user-content-ru-build)
- [Участие в разработке](#user-content-ru-contributing)
- [Лицензия](#user-content-ru-license)

<a id="ru-about"></a>

### О проекте

SuyzissGram — независимый клиент Telegram для Android на основе официального исходного кода Telegram Android.

Проект объединяет привычный опыт использования Telegram с собственным оформлением, расширенной настройкой чатов и развитием дополнительных инструментов.

<a id="ru-features"></a>

### Возможности

- Основа официального Telegram Android
- Оригинальный интерфейс и стиль SuyzissGram
- Расширенная настройка чатов и внешнего вида
- Планируемая система плагинов и SDK для разработчиков
- Сборка Android ARM64 через GitHub Actions

<a id="ru-build"></a>

### Сборка

Для сборки используется окружение официального [Telegram Android](https://github.com/TelegramMessenger/Telegram-Android). Инструкции и требования доступны в upstream-репозитории.

GitHub Actions собирает вариант `assembleAfatDebug` и загружает APK в артефакты после успешной сборки.

Необходимые секреты репозитория:
- `TELEGRAM_API_ID`
- `TELEGRAM_API_HASH`

Локальная сборка:

```bash
./gradlew :TMessagesProj_App:assembleAfatDebug
```

<a id="ru-contributing"></a>

### Участие в разработке

Идеи и вклад в развитие проекта приветствуются. Сохраняйте уведомления об авторских правах и условия лицензий. Не добавляйте в репозиторий API credentials и ключи подписи.

<a id="ru-license"></a>

### Лицензия

SuyzissGram распространяется по лицензии **GNU GPL-2.0-only** и включает код [Telegram for Android](https://github.com/TelegramMessenger/Telegram-Android), также распространяемый по GPL-2.0. Полный текст лицензии находится в файле [LICENSE](LICENSE). Сохраняйте все исходные уведомления об авторских правах; сторонние компоненты могут иметь отдельные лицензии.

SuyzissGram — независимый неофициальный проект, не связанный с Telegram.
