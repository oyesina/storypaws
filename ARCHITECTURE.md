# StoryPaws Architecture (`ARCHITECTURE.md`)

> Overview of the client architecture, AI & expressive voice pipelines, authentication flow, Firestore data model, and zero-trust security rules powering StoryPaws.

---

## 1. High-Level System Architecture

StoryPaws is a single-module Android app built with **MVVM + Unidirectional Data Flow (UDF)** using Kotlin Coroutines, `StateFlow`, Jetpack Compose, and managed Firebase services.

```mermaid
flowchart TB
    subgraph Client["Android App (Kotlin + Jetpack Compose)"]
        UI["Screens & Components<br/>(Home, Learn, Pet/Avatar, Club, Parent)"]
        VM["StoryPawsViewModel<br/>(StateFlow UI & Action Coordinator)"]
        Repo["StoryPawsRepository<br/>(Firestore Flows & Batched Writes)"]
        AI["AiLearningService<br/>(Stories, Chat, Moderation)"]
        Voice["VoicePromptManager<br/>(Gemini TTS + Cache + Device Fallback)"]
        Auth["AuthHelper & AppCheckHelper<br/>(Credential Manager + App Check)"]
    end

    subgraph Firebase["Google Cloud / Firebase Backend"]
        FAuth["Firebase Auth<br/>(Google Sign-In)"]
        FStore["Cloud Firestore<br/>(Named Database + Security Rules)"]
        FAppCheck["Firebase App Check<br/>(reCAPTCHA / Debug)"]
        FAI["Firebase AI Logic<br/>(Gemini Text, JSON & TTS)"]
    end

    UI <-->|StateFlow / Callbacks| VM
    VM --> Repo
    VM --> AI
    VM --> Voice
    Auth --> FAuth
    Auth --> FAppCheck
    Repo <-->|Real-time Snapshots & Batches| FStore
    AI <-->|Structured JSON Streams| FAI
    Voice <-->|AUDIO Modality TTS| FAI
    FAppCheck -.->|Protects Requests| FStore
    FAppCheck -.->|Protects Requests| FAI
```

---

## 2. Package & Layer Breakdown

| Package / File | Responsibility |
| --- | --- |
| `com.example.MainActivity` | Configures Firebase App Check before rendering Compose, enables edge-to-edge, listens to `FirebaseAuth.AuthStateListener`, delays auto-sign-in slightly for smooth first frame, and scaffolds the 4-tab UI + secondary overlays (`ChildSetupScreen`, `ParentDashboardScreen`, `ThemeControlSheet`, `BadgeCelebrationDialog`). |
| `com.example.data.AppCheckHelper` | Installs `DebugAppCheckProviderFactory` in debug builds (persisting debug tokens from launch `Intent` synchronously via `.commit()`) and `RecaptchaAppCheckProviderFactory` in release builds. |
| `com.example.data.AuthHelper` | Handles silent returning-user sign-in (`GetGoogleIdOption`), explicit button sign-in (`GetSignInWithGoogleOption`), and clean sign-out clearing Credential Manager state inside `NonCancellable`. |
| `com.example.data.Models` | Defines strongly typed domain enums (`AvatarAnimal` mapped to drawable portraits, `VoiceOption`, `AvatarAccessory`, `AvatarFrame`, `PetSpecies`, `AppThemeId`, `LessonType`, `VisualScene`, `AnimalGuide`, `BadgeId`), Firestore DTOs (`UserProfile`, `LessonRecord`, `ClubhouseMessage`), badge unlocking logic, reading-level labels, date helpers, and `localKidSafetyCheck()`. |
| `com.example.data.StoryPawsRepository` | Encapsulates every Firestore read/write against the named database (`R.string.firestore_database_id`), exposes reactive `Flow` snapshots with `ServerTimestampBehavior.ESTIMATE`, performs atomic `WriteBatch` commits when completing lessons, and funnels errors through `FirestoreError.kt`. |
| `com.example.data.AiLearningService` | Uses Firebase AI Logic (`Firebase.ai`) with typed `Schema.obj(...)` JSON response schemas for 3-chapter stories, multi-turn character chats, and clubhouse moderation—plus automatic timeout & transient-error model fallback. |
| `com.example.data.VoicePromptManager` | Synthesizes expressive narrator speech via Gemini TTS (`gemini-3.1-flash-tts-preview`), wraps headerless PCM into RIFF/WAVE containers when needed, caches `.wav` files in `cacheDir` (bounded LRU-style eviction), plays via `MediaPlayer`, and gracefully falls back to highest-quality on-device `TextToSpeech`. |
| `com.example.data.FirestoreError` | Logs structured JSON diagnostics (`operationType`, `path`, error cause, auth context) for debugging permission or connectivity errors cleanly. |
| `com.example.ui.StoryPawsViewModel` | Owns reactive `StateFlow` streams (`profileState`, `lessonsState`, `clubhouseState`, `storyState`, `chatMessages`, `isSpeaking`, `isGeneratingVoice`, `activeVoiceId`, `voiceStatusNotice`, `newlyUnlockedBadge`, `bannerMessage`), orchestrates all user intents, and releases voice resources in `onCleared()`. |
| `com.example.ui.components` | Shared reusable UI (`AuthScreen`, `TopResourceBar`, `VoicePickerSection`, `ThemeControlSheet`, `ErrorBanner`, `BadgeCelebrationDialog`) and artwork/drawing primitives (`CustomAvatar`, `VirtualPetCanvas`, `StoryVisualCanvas`, `BadgeMedallion`, `WeeklyBarChart`). |
| `com.example.ui.screens` | Feature screens scoped by tab/flow (`ChildSetupScreen`, `HomeScreen`, `LearnScreen`, `PetAvatarScreen`, `ClubhouseScreen`, `ParentDashboardScreen`). |
| `com.example.ui.theme` | Centralized M3 theme tokens (`Color.kt`, `Theme.kt`, `Type.kt`). |

---

## 3. State Management & Lifecycle

### Sealed UI States

Asynchronous state avoids nullable soup by using explicit sealed interfaces in `StoryPawsViewModel.kt`:

- `DataState<out T>`: `Loading` · `Success<T>(data)` · `Error(message)` — used for Firestore profile, lessons, and clubhouse streams (`SharingStarted.WhileSubscribed(5000L)`).
- `StoryUiState`: `Picking` · `Loading` · `Active(scene, guide, topic)` · `Error(message)` — drives the 3-chapter interactive reader.

### User Scoping & Clean Sign-Out

`StoryPawsRoot` keys the `StoryPawsViewModel` instance on `user.uid` via Compose `key(user.uid)`. Signing out clears Credential Manager state, signs out of Firebase Auth, tears down the previous user's ViewModel (`onCleared()` shuts down `MediaPlayer`/`TextToSpeech`), and returns cleanly to `AuthScreen`.

### First-Login Onboarding Gate

When `profileState` emits `DataState.Success(profile)` with `profile.onboardingDone == false`, `MainActivity` presents `ChildSetupScreen` before entering the main tab shell. Once submitted, `completeOnboarding()` writes `nickname`, `childAge`, `avatarAnimal`, and `onboardingDone = true` to Firestore; the active snapshot listener automatically transitions the child into the Home tab.

---

## 4. AI Learning & Moderation Pipeline

`AiLearningService` uses **Firebase AI Logic** with lazy model initialization (`by lazy`), strict child-safety `systemInstruction` prompts, and structured JSON schemas (`Schema.obj(...)`):

| Task | Primary Model (Thinking) | Fallback Model (Thinking) | Timeouts | Output Schema |
| --- | --- | --- | --- | --- |
| **Interactive Story Chapters** | `gemini-4-hydrogen` (`LOW`) | `gemini-3.5-flash-lite` (`MINIMAL`) | `25s` / `35s` | `title`, `chapter`, `text`, `voicePrompt`, `visualScene`, `funWord`, `funWordMeaning`, `choices[]`, `isEnding` |
| **Animal Guide Chat** | `gemini-4-hydrogen` (`LOW`) | `gemini-3.5-flash-lite` (`MINIMAL`) | `25s` / `35s` | `reply`, `visualScene`, `keyFact` |
| **Clubhouse Moderation** | `gemini-3.5-flash-lite` (`MINIMAL`) | `gemini-4-hydrogen` (`LOW`) | `25s` / `35s` | `approved`, `friendlyMessage` |

### Resilience & Fallback Behavior

- **Cancellation Safety:** `CancellationException` is always rethrown (except `TimeoutCancellationException`, which triggers `ensureActive()` before falling back).
- **Selective Fallback:** Only transient failures (`429`, `503`, `504`, `RequestTimeoutException`, `QuotaExceededException`, overload phrases) trigger model fallback. Auth/App Check/bad-request failures (`400`, `401`, `403`) fail fast without wasting retries.
- **Two-Stage Clubhouse Safety:**
  1. `localKidSafetyCheck()` blocks empty text, unkind keywords, `@` symbols, and 7+ digit sequences instantaneously on device.
  2. Approved candidates pass through the AI child-safety moderator before writing to Firestore. Quick preset stickers bypass AI moderation (`skipAiModeration = true`).

---

## 5. Expressive Voice Synthesis Pipeline

```mermaid
sequenceDiagram
    participant UI as Screen / Voice Picker
    participant VM as StoryPawsViewModel
    participant VP as VoicePromptManager
    participant Cache as cacheDir/storypaws_tts
    participant TTS as Gemini TTS (Firebase AI)
    participant Local as Android TextToSpeech

    UI->>VM: speak(text) / previewVoice(voice)
    VM->>VP: speak(text, VoiceOption)
    VP->>VP: stop() any active playback/job
    VP->>Cache: Check tts_{voice}_{hash}.wav
    alt Cache Hit
        Cache-->>VP: Play cached .wav via MediaPlayer
    else Cache Miss
        VP->>VM: isGeneratingVoice = true
        VP->>TTS: generateContent(prompt, AUDIO, SpeechConfig(voice))
        alt Audio Returned
            TTS-->>VP: InlineDataPart (WAV or PCM L16)
            VP->>VP: Prepend 44-byte RIFF/WAVE header if raw PCM
            VP->>Cache: Save & evict oldest if > 24 files
            VP->>VM: isGeneratingVoice = false, isSpeaking = true
            VP-->>UI: Play .wav via MediaPlayer
        else Network / API Error or Timeout (20s)
            VP->>VM: voiceStatusNotice = friendly fallback hint
            VP->>Local: Select highest-quality US voice & tune pitch/rate
            Local-->>UI: Speak via device TTS
        end
    end
```

Key design choices:
- **Zero-latency replays:** Voice previews and recently read story pages replay directly from `cacheDir/storypaws_tts`.
- **Container normalization:** Raw headerless PCM (`audio/L16;rate=24000`) is automatically wrapped with a valid 44-byte little-endian RIFF/WAVE header so Android's `MediaPlayer` plays it reliably across API 24+.
- **Bounded cache:** Oldest cached files are evicted once more than `24` clips are stored.
- **Lazy device TTS:** Android `TextToSpeech` is never initialized at app launch—only on demand during a fallback—eliminating startup binder delays.

---

## 6. Cloud Data Model & Security Rules

### Firestore Collections & Relationships

```mermaid
erDiagram
    USER_PROFILE ||--o{ LESSON_RECORD : "owns subcollection"
    USER_PROFILE ||--o{ CLUBHOUSE_MESSAGE : "authors"

    USER_PROFILE {
        string userId PK
        string nickname "1-20 chars (no PII)"
        int childAge "0-18"
        boolean onboardingDone
        string avatarAnimal "FOX|BEAR|OWL|BUNNY|FROG|CAT"
        string avatarBg
        string avatarAccessory
        string avatarFrame
        string petSpecies "DRAGON|BUNNY|PUP"
        string petName
        int petXp
        int petHappiness "0-100"
        int stars
        int currentStreak
        int bestStreak
        string lastReadDate "YYYY-MM-DD"
        int dailyMinutesGoal "5-60"
        int todayMinutes
        int totalMinutes
        int lessonsCompleted
        int chatTurnsCount
        int cheersGiven
        int themeChanges
        array earnedBadges "max 20"
        string themeId "MEADOW|BERRY|LAGOON|MANGO"
        boolean darkMode
        boolean autoVoice
        string voiceId "KORE|PUCK|AOEDE|LEDA|CHARON"
        boolean clubhousePosting
        timestamp createdAt "serverTimestamp"
        timestamp updatedAt "serverTimestamp"
    }

    LESSON_RECORD {
        string id PK
        string userId
        string lessonType "STORY|CHAT|READING_GOAL"
        string guideName
        string topic
        int minutes "1-60"
        int starsEarned "1-100"
        string dateKey "YYYY-MM-DD"
        timestamp createdAt "serverTimestamp"
    }

    CLUBHOUSE_MESSAGE {
        string id PK
        string userId
        string senderName
        string senderAnimal
        string senderBg
        string badgeLabel
        string messageType "ACHIEVEMENT|CHEER|CHAT"
        string text "1-200 chars"
        string room "achievements"
        string moderationStatus "APPROVED"
        int cheersCount
        timestamp createdAt "serverTimestamp"
        timestamp updatedAt "serverTimestamp"
    }
```

### Zero-Trust Security Model (`firestore.rules`)

1. **Global Default Deny:** Root wildcard denies all reads/writes unless explicitly permitted.
2. **Owner Isolation:** `/users/{userId}` and `/users/{userId}/lessons/{lessonId}` require `request.auth.uid == userId`.
3. **Strict Schema Enforcement:** Every create checks `hasAll` and `hasOnly` (blocking ghost fields), enum membership, numeric bounds, list length caps, and `timestamp <= request.time`.
4. **Backwards-Compatible Optional Checks:** Newer fields (`childAge`, `onboardingDone`, `voiceId`) are required on create and validated optionally on existing documents so previously created profiles continue updating smoothly without permission failures.
5. **Immutable Audit Fields:** Updates forbid altering `userId` or `createdAt`.
6. **Moderated Clubhouse Sharing:** Signed-in families can read/list only queries filtered to `room == 'achievements'` and `moderationStatus == 'APPROVED'`. Other users can only increment `cheersCount` by exactly `+1` (no text/author edits). Only authors can delete their own posts.
7. **Atomic Lesson Completion:** `StoryPawsRepository.completeLesson()` commits the new `LessonRecord` and updated `UserProfile` counters/streak/badges in a single Firestore `WriteBatch`.

---

## 7. Performance & Startup Engineering

- **Optimized Bundled Assets:** Hero illustrations and the 6 realistic animal portraits (`360×360`, ~26–39 KB each) are sized for mobile screens to prevent frame-1 decode stalls (`SurfaceSyncGroup` timeouts).
- **Deferred Service Binding:** `AuthScreen` renders immediately on cold start with a brief `350ms` delay before calling Credential Manager auto-sign-in, keeping the initial frame snappy.
- **Lazy TTS & AI Initialization:** Neither Android `TextToSpeech` nor Gemini model handles are allocated until actually used.
- **Window Background Color:** `themes.xml` matches `MeadowBg` (`#F8FBF4`) to eliminate jarring launch flashes.

---

## 8. Testing Strategy

- **Firestore Security Rules (`firestore.test.js`):** Automated Node.js test suite running against the local Firestore Emulator (`127.0.0.1:8085`) verifying:
  - Unauthenticated access denial across all collections
  - Profile owner create/update, cross-user isolation, immutable `createdAt`, ghost fields, future timestamps, `childAge` bounds, and `voiceId` enum checks
  - Lesson subcollection isolation and enum validation
  - Clubhouse moderation enforcement, aligned list query enforcement, `+1` cheer-only updates, and owner-only deletes
- **Android Build & Test Tooling:** JUnit, Robolectric (`4.16.1`), and Compose UI test dependencies are pre-configured in `app/build.gradle.kts` with consistent `testTag` hooks across screens.
