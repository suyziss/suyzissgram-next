# SuyzissGram Next

An unofficial Android Telegram client built on the official [Telegram for Android](https://github.com/TelegramMessenger/Telegram-Android) source code.

SuyzissGram keeps the original Telegram Android experience as its foundation while introducing its own identity, interface improvements, additional chat options, customization and — eventually — a permission-based plugin platform.

> **Project status:** Active development. This repository is not yet a stable release. Some SuyzissGram settings pages are currently placeholders, and the plugin system and SDK are not implemented yet.

**Languages:** [English](#english) · [Русский](#user-content-ru-section)

---

## English


### Navigation
- [Overview](#overview)
- [Current status](#current-status)
- [Planned features](#planned-features)
- [Build](#build)
- [Project structure and development](#project-structure-and-development)
- [Credits and licensing](#credits-and-licensing)
- [Disclaimer](#disclaimer)

### Overview

SuyzissGram Next is an independent Telegram client for Android. It is based on the official Telegram Android codebase rather than being a separate messaging network.

The goals are to:
- Preserve Telegram's familiar interface and core functionality.
- Develop original SuyzissGram branding and visual design.
- Add optional customization and expanded chat settings.
- Build a plugin platform with a documented SDK and explicit permission boundaries.

### Current status

| Component | Status |
|---|---|
| Official Telegram Android codebase | Integrated |
| Android ARM64 debug build workflow | Configured; build status may vary |
| Telegram API credentials in CI | Read from GitHub Actions secrets |
| SuyzissGram app name and launcher icon | Added to the development branch |
| SuyzissGram settings hub | Initial screen added |
| Settings category pages | Placeholder content |
| Additional chat features | Planned |
| Themes and deeper customization | Planned |
| Plugin runtime and SDK | Not implemented |
| Stable public release | Not available |

The presence of a feature in the roadmap does not mean it is already implemented. Check the source and the latest Actions run for the current build state.

### Planned features

**Interface and customization**
- Original SuyzissGram visual identity.
- Additional appearance settings and theme options.
- More control over chat presentation.

**Chats**
- Optional chat enhancements and expanded controls.
- Additional organization and convenience settings.

**Plugins**
- A plugin architecture with a documented SDK.
- Explicit permissions and controlled access to app capabilities.
- Clear separation between trusted app code and third-party extensions.

Plugin security and compatibility will be considered part of the platform design, not optional extras.

### Build

The project follows the official Telegram Android build process. Start with the build instructions and prerequisites documented in the upstream source tree.

The GitHub Actions workflow is located at [.github/workflows/build-android.yml](.github/workflows/build-android.yml). It currently targets the ARM64-capable assembleAfatDebug variant and uploads an APK artifact when the build succeeds.

For a local build:
1. Review the upstream [Telegram Android repository](https://github.com/TelegramMessenger/Telegram-Android) and its build requirements.
2. Configure your own Telegram API ID and API hash as described by the upstream project.
3. Set up the required Android SDK, NDK, CMake and Java versions.
4. Run the Gradle task used by the workflow:

```bash
./gradlew :TMessagesProj_App:assembleAfatDebug
```

Do not publish a build until you have reviewed the upstream configuration, application identifiers, Firebase configuration, signing setup and all required third-party notices.

#### GitHub Actions secrets

The CI workflow expects these repository secrets:
- TELEGRAM_API_ID
- TELEGRAM_API_HASH

Add them in **Settings → Secrets and variables → Actions**. The workflow injects them into BuildVars.java during the build; the credentials must not be committed to the repository.

Telegram API credentials identify the client application. They are not a substitute for protecting user account data or signing keys.

### Project structure and development

The Android application is maintained on the migration/telegram-android branch while the older implementation is kept separately.

When contributing:
- Keep upstream copyright and license notices intact.
- Avoid committing API credentials, signing keys or private configuration.
- Do not describe unfinished screens or roadmap items as working features.
- Test changes with the Android build workflow before treating them as build-verified.

### Credits and licensing

SuyzissGram Next incorporates code from the official [Telegram for Android](https://github.com/TelegramMessenger/Telegram-Android) project. Its upstream source identifies the project license as **GPL-2.0**. The repository also contains third-party components that may have their own licenses.

Preserve all applicable copyright notices, license texts and third-party attributions. Any redistribution or modification must comply with the licenses that apply to the relevant source files and dependencies.

SuyzissGram-specific changes are developed for this project. This repository does not claim ownership of Telegram's name, code or trademarks.

### Disclaimer

SuyzissGram Next is an independent, unofficial project. It is not affiliated with, endorsed by, or supported by Telegram.

---

<a id="ru-section"></a>

## Русский


### Навигация
- [О проекте](#user-content-ru-overview)
- [Текущее состояние](#user-content-ru-status)
- [Планы развития](#user-content-ru-roadmap)
- [Сборка](#user-content-ru-build)
- [Структура и разработка](#user-content-ru-development)
- [Благодарности и лицензии](#user-content-ru-credits)
- [Отказ от ответственности](#user-content-ru-disclaimer)

<a id="ru-overview"></a>

### О проекте

SuyzissGram Next — неофициальный клиент Telegram для Android, созданный на основе исходного кода [официального Telegram для Android](https://github.com/TelegramMessenger/Telegram-Android).

В основе проекта остаются привычный интерфейс и основные возможности Telegram. Поверх них планируется развивать собственный стиль SuyzissGram, дополнительные настройки, расширенные возможности чатов и в перспективе — платформу плагинов.

> **Статус проекта:** активная разработка. Это ещё не стабильный релиз. Некоторые страницы настроек SuyzissGram пока являются заглушками. Система плагинов и SDK ещё не реализованы.

<a id="ru-status"></a>

### Текущее состояние

| Компонент | Состояние |
|---|---|
| Исходный код официального Telegram Android | Интегрирован |
| GitHub Actions для ARM64 debug-сборки | Настроен; результат зависит от последнего запуска |
| API credentials в CI | Получаются из GitHub Actions Secrets |
| Название и иконка SuyzissGram | Добавлены в ветку разработки |
| Главный экран настроек SuyzissGram | Добавлен |
| Страницы категорий настроек | Пока заглушки |
| Дополнительные функции чатов | В планах |
| Темы и расширенная кастомизация | В планах |
| Среда выполнения плагинов и SDK | Не реализованы |
| Стабильный публичный релиз | Пока отсутствует |

Наличие функции в планах не означает, что она уже работает. Актуальное состояние сборки можно проверить в исходном коде и в последнем запуске GitHub Actions.

<a id="ru-roadmap"></a>

### Планы развития

**Интерфейс и оформление**
- Собственный визуальный стиль SuyzissGram.
- Дополнительные настройки внешнего вида и темы.
- Расширенное управление отображением чатов.

**Чаты**
- Дополнительные функции и настройки чатов.
- Инструменты для организации переписок и удобства использования.

**Плагины**
- Архитектура плагинов и документированный SDK.
- Система разрешений и контролируемый доступ к возможностям приложения.
- Разделение основного кода приложения и сторонних расширений.

Безопасность плагинов и совместимость будут учитываться на уровне архитектуры платформы.

<a id="ru-build"></a>

### Сборка

Для сборки используется процесс, описанный в исходном проекте Telegram Android. Перед началом изучите инструкции и требования в [официальном репозитории](https://github.com/TelegramMessenger/Telegram-Android).

Workflow GitHub Actions находится в [.github/workflows/build-android.yml](.github/workflows/build-android.yml). Сейчас он собирает вариант assembleAfatDebug, включающий поддержку ARM64, и загружает APK как artifact при успешной сборке.

Для локальной сборки:
1. Изучите [репозиторий Telegram Android](https://github.com/TelegramMessenger/Telegram-Android) и требования к сборке.
2. Настройте собственные Telegram API ID и API hash согласно инструкциям upstream-проекта.
3. Установите необходимые версии Android SDK, NDK, CMake и Java.
4. Запустите Gradle-задачу, используемую в CI:

```bash
./gradlew :TMessagesProj_App:assembleAfatDebug
```

Перед распространением сборки проверьте upstream-конфигурацию, идентификаторы приложения, Firebase, подпись APK и все необходимые уведомления о сторонних компонентах.

#### Секреты GitHub Actions

Для CI используются секреты репозитория:
- TELEGRAM_API_ID
- TELEGRAM_API_HASH

Добавьте их в **Settings → Secrets and variables → Actions**. Во время сборки workflow подставляет значения в BuildVars.java. Не добавляйте API credentials в коммиты.

Telegram API credentials идентифицируют приложение-клиент. Они не заменяют защиту пользовательских данных и ключей подписи.

<a id="ru-development"></a>

### Структура и разработка

Разработка Android-версии ведётся в ветке migration/telegram-android. Предыдущая реализация хранится отдельно.

При внесении изменений:
- Сохраняйте исходные уведомления об авторских правах и лицензиях.
- Не добавляйте в репозиторий API credentials, ключи подписи и приватные конфигурации.
- Не представляйте незавершённые экраны и запланированные функции как работающие.
- Проверяйте изменения сборкой Android через GitHub Actions.

<a id="ru-credits"></a>

### Благодарности и лицензии

SuyzissGram Next включает исходный код проекта [Telegram for Android](https://github.com/TelegramMessenger/Telegram-Android). В upstream-репозитории указана лицензия **GPL-2.0**. В проекте также используются сторонние компоненты, которые могут распространяться на собственных условиях.

Не удаляйте уведомления об авторских правах, тексты лицензий и атрибуцию сторонних компонентов. Изменение и распространение проекта должны соответствовать лицензиям, применимым к соответствующим файлам и зависимостям.

Собственные изменения SuyzissGram разрабатываются для этого проекта. Репозиторий не заявляет права на название, код или товарные знаки Telegram.

<a id="ru-disclaimer"></a>

### Отказ от ответственности

SuyzissGram Next — независимый неофициальный проект. Он не связан с Telegram, не одобрен и не поддерживается Telegram.
