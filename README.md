# rithi


# FLASHA-Android-App

> **Learn words. Build confidence. Communicate Better.**

FLASHA is an offline-first native Android vocabulary learning application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room Database**, and **DataStore Preferences** using **MVVM** architecture.

---

## Table of Contents

- [Description](#description)
- [Problem and Solution](#problem-and-solution)
- [Implemented Features](#implemented-features)
- [End Users](#end-users)
- [Application Outcome](#application-outcome)
- [Technical Flow](#technical-flow)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Database Design](#database-design)
- [Installation](#installation)
- [Verification Status](#verification-status)
- [Future Enhancements](#future-enhancements)
- [Conclusion](#conclusion)

---

## Description

**FLASHA** helps learners expand their English vocabulary through structured daily practice, interactive 3D flashcards, an A–Z searchable dictionary, categorized word lists, multi-format quizzes, sentence-building challenges, pronunciation audio, daily challenges, and real-time progress analytics — all working offline with persistent local storage.

---

## Problem and Solution

### Problem
Many vocabulary learners struggle with:
- Scattered tools for definitions, flashcards, quizzes, and progress tracking.
- Apps that require constant internet connectivity or force account sign-up before trying them.
- Passive memorization without active recall, pronunciation guidance, or sentence practice.

### Solution
FLASHA brings the complete learning loop into one cohesive, offline-first Android app:
- Local **Room Database** storage with 36 pre-seeded words across 12 topics plus a 12-word bundled offline JSON expansion pack and custom JSON importer.
- Secure **local authentication** (salted PBKDF2-HMAC-SHA256 hashing) plus **instant offline guest access**.
- Active recall through **3D flip flashcards**, **5 quiz formats**, **Sentence Builder**, and **locked daily challenges**.
- Native **Android TextToSpeech** pronunciation with Play/Stop and speed controls (`Slow`, `Normal`, `Fast`).

---

## Implemented Features

- **Animated Splash & Onboarding**
  - Pulsing gradient logo, staggered title & tagline (`"Learn words. Build confidence. Communicate Better."`), and tap-to-skip.
  - 3-page swipeable onboarding covering Vocabulary Learning, Interactive Flashcards, and Progress Tracking with DataStore completion persistence.
- **Authentication & Guest Access**
  - Login, Registration, Forgot Password, and Offline Guest Login screens.
  - Email/password validation, show/hide password toggle, remember-me email persistence, and logout.
  - Salted `PBKDF2WithHmacSHA256` password hashing (never stores plain-text passwords).
  - Firebase configuration detection seam (`FirebaseAuthConfig.kt`) ready for `google-services.json` when enabled.
- **Home Dashboard & Bottom Navigation**
  - Floating animated 5-tab bottom bar (`Home`, `Dictionary`, `Flashcards`, `Practice`, `Profile`) with `saveState`/`restoreState` navigation.
  - Time-of-day greeting, initials avatar, live dictionary search, Word of the Day card, quick shortcuts, daily goal ring, stats row, Daily Challenge preview, categories strip, and continue learning queue.
- **Dictionary & Dataset Expansion**
  - Real-time search across words, meanings, definitions, synonyms, antonyms, and categories with Clear button.
  - Live suggestions, Room-backed search history (individual remove + Clear all), category filter chips, and alphabetical A–Z grouping.
  - **Expand Vocabulary Dataset** dialog: load the bundled offline pack (`assets/vocab_expansion_pack.json`, 12 words) or paste a custom JSON array.
  - **Free Dictionary API** integration (`https://api.dictionaryapi.dev/api/v2/entries/en/{word}`) for online lookups. Missing optional fields are left blank rather than inventing placeholder definitions or examples.
- **Word Details & Pronunciation**
  - Displays word, phonetic spelling, part of speech, category, numbered meanings & definitions, example usage, and clickable synonym/antonym chips.
  - Native **Android TextToSpeech** controls (`Play`/`Stop` for Word, Definition, and Example) with `Slow` (`0.65x`), `Normal` (`1.0x`), and `Fast` (`1.25x`) speech rates and error handling for missing voice data.
- **Vocabulary Categories (12 Topics)**
  - *Everyday English*, *Education*, *Technology*, *Science*, *Business*, *Communication*, *Travel*, *Health*, *Environment*, *Emotions*, *Interview Vocabulary*, and *Advanced English*.
  - Category search, word counts, per-category progress bars, and drill-down vocabulary lists.
- **Interactive 3D Flashcards & Learning Modes**
  - Smooth 3D Y-axis flip card showing word/phonetic/TTS on the front and meaning, definition, example, and synonyms on the back.
  - Previous, Next, Shuffle, Mark as Learned, Favorites, and DataStore-persisted session position.
  - Six Learning Modes (*Beginner*, *Intermediate*, *Advanced*, *Daily Vocabulary*, *Revision*, *Random Word*) with difficulty filter and word counts.
- **Vocabulary Quiz**
  - Multiple-choice quizzes (4 options, A–D) on *Meanings*, *Word Match*, *Synonyms*, *Antonyms*, *Sentence Completion*, and *Mixed*.
  - Instant feedback, explanations, duplicate-submission locking, question counter, live score, and final results card.
- **Sentence Builder**
  - Target word, meaning, toggleable example hint, editable input, validation (non-empty, >= 4 words, contains target word), helpful feedback tips, Reset, Next Word, and Room-persisted saved sentences list with delete support.
- **Daily Challenge**
  - Deterministic 5-question daily set covering Meanings, Synonyms, and Sentence Completion.
  - Completion lock preventing accidental repetition of today's completed challenge, plus Room-persisted Challenge History.
- **Favorites**
  - Permanent Room-backed saved words with Add dialog, Remove toggle, search, category filters, meanings, and Flashcards/Quiz shortcuts.
- **Progress Dashboard & Achievements**
  - Real database calculations: words studied, learned words, quiz attempts, accuracy %, completed sessions, daily goal, 7-day weekly activity bar chart, and per-category progress bars.
  - Real XP points (`+10`/word learned, `+15`/correct quiz answer, `+20`/saved sentence), level, daily streak, daily & weekly goal bars, and 6 completion-gated badges (*First Word*, *First Quiz*, *10 Words*, *50 Words*, *100 Words*, *Seven-Day Streak*).
- **User Profile & Settings**
  - Profile with initials avatar, username, email, learning level, edit profile dialog, real stats tiles, and guest profile support.
  - Settings for `Light` / `Dark` / `System` themes (applied live), `Small` / `Normal` / `Large` text size (applied via `LocalDensity.fontScale`), pronunciation speed, daily goal, **scheduled daily notifications** (`AlarmManager` + `TimePickerDialog` + `POST_NOTIFICATIONS` permission), Clear search history, Reset progress, About, Privacy, and Logout with confirmation dialogs.

---

## End Users

- **Students** preparing for academic coursework, exams, and presentations.
- **Job Seekers & Professionals** practicing business, communication, and interview vocabulary.
- **English Learners** building everyday fluency, confidence, and pronunciation skills.
- **Self-Paced Learners** who prefer offline-first study with short daily sessions.

---

## Application Outcome

Learners get a single, distraction-free mobile companion that turns vocabulary building into a measurable daily habit — supporting word discovery, audio pronunciation, active recall, sentence creation, streak consistency, and real-time mastery tracking.

---

## Technical Flow

```mermaid
flowchart TD
    A["SplashScreen"] --> B{"Logged in?"}
    B -- Yes --> C["Home Dashboard"]
    B -- No --> D{"Onboarding done?"}
    D -- No --> E["Onboarding (3 Pages)"]
    E --> F["Login / Register / Guest / Forgot Password"]
    D -- Yes --> F
    F --> C
    C --> G["Dictionary & API Import"]
    C --> H["Flashcards & Learning Modes"]
    C --> I["Quiz & Daily Challenge"]
    C --> J["Categories & Sentence Builder"]
    C --> K["Profile, Progress, Achievements & Settings"]
    G --> L["Word Details & TextToSpeech"]
    H --> M["Room Database & DataStore"]
    I --> M
    J --> M
    K --> M
```

---

## Technology Stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin `2.2.21` |
| UI Framework | Jetpack Compose (`BOM 2025.10.00`), Material 3, Material Icons Extended |
| Build System | Android Gradle Plugin `8.13.2`, KSP `2.2.21-2.0.4`, Gradle `8.13` |
| SDK Levels | `minSdk 26`, `compileSdk 36`, `targetSdk 36`, Java/JVM `17` |
| Navigation | Navigation Compose `2.9.0` |
| Local Database | Room `2.8.1` (`room-runtime`, `room-ktx`, `room-compiler`) |
| Preferences | DataStore Preferences `1.1.7` |
| Concurrency | Kotlin Coroutines Android `1.10.2` & `StateFlow` |
| Audio & Alerts | Android `TextToSpeech`, `AlarmManager`, `NotificationCompat` |
| Online Lookup | Free Dictionary API via `HttpURLConnection` + `org.json` |
| Security | `PBKDF2WithHmacSHA256` with 16-byte random per-user salt |
| Testing | JUnit `4.13.2` |

---

## Architecture

FLASHA follows **MVVM (Model–View–ViewModel)** with clean package separation and manual constructor dependency injection via `AppContainer`:

```text
app/src/main/java/com/flasha/app/
├── FlashaApplication.kt          # Initializes AppContainer
├── MainActivity.kt               # Hosts FlashaTheme, font scaling & FlashaNavGraph
├── di/AppContainer.kt            # Wires Room DAOs, DataStore & repositories
├── domain/
│   ├── model/Models.kt           # Domain models (User, AuthSession, VocabWord, LearningMode)
│   └── repository/               # AuthRepository, VocabRepository, FlashItemRepository
├── data/
│   ├── auth/FirebaseAuthConfig.kt
│   ├── datastore/SessionPreferences.kt
│   ├── local/                    # FlashaDatabase (v6), VocabSeedData, VocabularyImporter, DAOs & Entities
│   ├── notifications/FlashaNotificationHelper.kt
│   ├── remote/DictionaryApiService.kt
│   ├── repository/               # LocalAuthRepository, RoomVocabRepository, RoomFlashItemRepository
│   └── security/PasswordHasher.kt
└── ui/
    ├── components/               # Reusable gradient cards, buttons, fields, TTS, bottom bar
    ├── navigation/               # Routes.kt & FlashaNavGraph.kt
    ├── screens/                  # 18 Compose screens
    ├── theme/                    # Color.kt, Type.kt, Theme.kt
    └── viewmodel/                # Auth, Home, Dictionary, Profile & Factory
```

---

## Database Design

Room database: `flasha.db` (**version 6**, `fallbackToDestructiveMigration(dropAllTables = true)`).

| Table | Key Columns | Purpose |
| --- | --- | --- |
| `users` | `id`, `full_name`, `email` (unique), `password_hash`, `password_salt`, `created_at` | Stores local & guest accounts with salted PBKDF2 hashes |
| `vocab_words` | `id`, `word` (unique), `phonetic`, `part_of_speech`, `meaning`, `definition`, `synonyms`, `antonyms`, `example_sentence`, `category`, `difficulty`, `is_learned`, `is_favorite`, `last_studied_at` | Stores seeded, imported, and API-fetched vocabulary |
| `search_history` | `id`, `query` (unique), `searched_at` | Persists recent dictionary searches (latest 12) |
| `completed_sentences` | `id`, `word_id`, `word`, `sentence`, `created_at` | Stores user-submitted Sentence Builder entries |
| `daily_challenge_history` | `id`, `date_key` (unique `yyyy-MM-dd`), `score`, `total_questions`, `completed_at` | Tracks daily challenge scores and locks completed days |
| `flash_items` | `id`, `user_id` (FK -> `users.id`), `title`, `description`, `is_completed`, `created_at` | Legacy user-scoped quick item table |

**DataStore Preferences** (`flasha_preferences`) stores: session state (`is_logged_in`, `is_guest`, `user_id`, `full_name`, `email`, `remember_me`), `onboarding_completed`, `flashcard_index`, `flashcard_shuffled`, `learning_mode`, `difficulty_filter`, `learning_level`, `daily_goal`, `theme_mode`, `text_size`, `speech_speed`, `notifications_enabled`, `reminder_hour`, `reminder_minute`, `goal_reminder_enabled`, and `challenge_reminder_enabled`.

---

## Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-org>/FLASHA-Android-App.git
   cd FLASHA-Android-App
   ```
2. **Open in Android Studio**
   - Open the root folder (`FLASHA-Android-App`) in Android Studio (JDK 17 and Android SDK 36 required).
   - Ensure `local.properties` points to your local Android SDK (`sdk.dir=...`).
3. **Build & run**
   - Run from Android Studio on an emulator or device (`minSdk 26`), **or** build from the terminal:
   ```bash
   gradle assembleDebug
   ```
   - APK output: `app/build/outputs/apk/debug/app-debug.apk`.
4. **Optional: Firebase Authentication**
   - To enable Firebase Auth later, add `google-services.json` to `app/` and configure the Firebase Auth Gradle dependency. Until then, local Room + PBKDF2 authentication and offline guest access work out of the box.

---

## Verification Status

- **Unit Tests (`FlashaCoreTest.kt`)**: **5 / 5 passed** (`0` failures, `0` errors, `0` skipped) via `gradle.bat testDebugUnitTest --offline --no-daemon`.
- **Debug Build**: **`BUILD SUCCESSFUL`** via `gradle.bat assembleDebug --offline --no-daemon` (`0` errors, `0` Kotlin warnings).
- **Not verified in CLI**: On-device/emulator visual checks, interactive touch tests, live `TextToSpeech` audio output, runtime `POST_NOTIFICATIONS` permission dialog, and `AlarmManager` delivery timing should be tested on a physical Android device or emulator.

---

## Future Enhancements

- Wire full **Firebase Authentication** and cloud progress sync (Firestore) on top of `FirebaseAuthConfig.kt`.
- Add **spaced-repetition scheduling** (SM-2) for Flashcards and Revision mode.
- Add **file picker import** (CSV/JSON from device storage) and dataset export/backup.
- Add **Compose UI & instrumentation tests** for end-to-end automated screen verification.
- Add **home-screen widget** for Word of the Day and daily streak tracking.

---

## Conclusion

**FLASHA-Android-App** delivers a clean, modular, offline-first native Android vocabulary app built with modern Jetpack Compose and Material 3 practices. It combines structured learning, active recall, audio pronunciation, and persistent progress analytics in a build-verified MVVM codebase ready for GitHub organization submission and future cloud expansion.
