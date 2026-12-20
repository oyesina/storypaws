<div align="center">

<img src="app/src/main/res/drawable/img_world_hero.jpg" alt="StoryPaws sunlit treehouse library" width="100%" />

<br />

<img src="app/src/main/res/drawable/img_storypaws_icon.jpg" alt="StoryPaws App Icon" width="96" />

# StoryPaws

**Interactive stories, animal learning chats, expressive read-aloud voices, growing virtual pets, and a safe moderated clubhouse for young readers.**

[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![UI](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Backend](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20AI%20Logic-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)
[![Security](https://img.shields.io/badge/App%20Check-Enabled-1A9E78?style=flat-square&logo=shieldsdotio&logoColor=white)](SECURITY.md)

[Features](#-features) • [Animal Guides](#-meet-the-animal-guides) • [Design System](DESIGN.md) • [Architecture](ARCHITECTURE.md) • [Getting Started](#-getting-started) • [Security](SECURITY.md)

</div>

---

## Overview

**StoryPaws** is a joyful Android learning app built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, and **Firebase**. Designed for children ages **3–12**, it turns daily reading into an encouraging adventure with branching 3-chapter stories, curiosity-driven chats with friendly animal guides, studio-quality read-aloud narration, a 5-stage evolving virtual pet, collectible reward badges, and a parent-controlled dashboard.

---

## Features

| Feature | Description |
| --- | --- |
| **First-Login Child Setup** | Personalizes each child's name, age (`3–12` with automatic reading-level labels from *Picture Tales* to *Chapter Champion*), and starter animal buddy on first sign-in. |
| **Interactive 3-Chapter Stories** | Generates age-tailored branching adventures guided by animal friends, complete with animated scene canvases, a highlighted vocabulary **Word Spark**, and joyful chapter endings (`+20 Stars`, `+40 Pet XP`). |
| **Animal Learning Chats** | Multi-turn conversations where kids ask curious questions about nature, science, space, rhymes, or words—synced to live illustrated scene backdrops and tiny **Key Fact** takeaways. |
| **Expressive Reader Voices** | Five natural studio narrator voices powered by **Firebase AI Logic** TTS with instant audio caching and automatic fallback to the highest-quality on-device voice when offline. |
| **Realistic Animal Avatars** | Six painterly animal portraits (**Fox, Bear, Owl, Bunny, Frog, Cat**) paired with customizable background color halos, frames (*Classic, Rainbow, Gold Stars, Mint Leaf*), and accessories (*Explorer Hat, Flower Crown, Glasses, Star Hat, Headphones*). |
| **Daily Reading Challenge & Streaks** | Progress bar, 7-day paw streak strip, quick `+5 min` / `+10 min` logging, and automatic streak/best-streak tracking. |
| **Growing Virtual Pet** | Choose a **Sprout Dragon**, **Cloud Bunny**, or **Star Pup** and evolve it across **5 stages** (*Cozy Egg* → *Wonder Star*) by reading, petting, and feeding with earned stars. |
| **8 Collectible Reward Badges** | Celebratory medallion unlocks for first stories, curious chatting, 3- & 7-day streaks, star milestones, pet growth, palette customization, and clubhouse kindness. |
| **Playful Theme Control Panel** | Switch live between four bright palettes (**Meadow Mint**, **Berry Picnic**, **Starry Lagoon**, **Mango Sunset**) plus a cozy **Bedtime Mode** dark theme. |
| **Safe Moderated Clubhouse** | Shared achievement room with one-tap kindness stickers and two-stage moderation (instant local safety filter + AI child-safety review) plus parent toggle and `+1` cheer-only updates. |
| **Math-Gated Parent Dashboard** | Protected by a gentle grown-up check (`8 + 7 = ?`), showing KPI tiles, a 7-day reading bar chart, recent lesson logs, daily goal controls, auto-read & voice picker, clubhouse posting toggle, and sign-out. |

---

## Meet the Animal Guides

<p align="center">
  <img src="app/src/main/res/drawable/img_animal_guides.jpg" alt="Barnaby Bear, Pip the Owl, and Sunny Fox" width="85%" />
</p>

| Guide | Specialty | Default Scene | Example Adventures |
| --- | --- | --- | --- |
| **Barnaby Bear** | Nature & Kindness | Enchanted Woods | *The Sharing Picnic*, *Secret of the Acorn Tree*, *Rainy Day Rescue* |
| **Pip the Owl** | Space & Science | Starry Space | *Journey to Moonbase*, *The Rainbow Bridge Lab*, *Comet Countdown* |
| **Sunny Fox** | Words & Stories | Rainbow Sky | *The Missing Golden Bookmark*, *Island of Singing Frogs*, *Cloud Castle Express* |

---

## Expressive Narrator Voices

Users can preview and select their preferred reader voice from the **Themes & Voices** sheet, the **Learn** screen voice chip, or the **Parent Dashboard**:

| Voice Profile | Character Tone | Gemini Voice |
| --- | --- | --- |
| **Warm Storyteller** | Clear, cozy & soothing | `Kore` |
| **Playful Explorer** | Bright, upbeat & cheerful | `Puck` |
| **Gentle Owl** | Soft, melodic & calm | `Aoede` |
| **Sunny Friend** | Youthful, friendly & sweet | `Leda` |
| **Cozy Bear** | Warm, steady & deep | `Charon` |

---

## Tech Stack

- **Language & Runtime:** Kotlin `2.4.21`, Coroutines & Flow, Java 11 bytecode target
- **UI Framework:** Jetpack Compose (BOM `2026.06.01`), Material Design 3, Edge-to-Edge, Navigation-ready modular screens
- **Typography:** Locally bundled **Fredoka** (display & headings) and **Nunito** (body & reading copy)
- **Authentication:** Google Sign-In via Jetpack **Credential Manager** (`1.5.0`) + **Firebase Authentication**
- **Cloud Database:** **Cloud Firestore** (named database) with owner-isolated user profiles, lesson subcollections, and moderated clubhouse messages
- **Generative AI & TTS:** **Firebase AI Logic** (`firebase-ai`, BoM `35.1.0`) for structured JSON stories, multi-turn chats, child-safety moderation, and studio-quality TTS audio synthesis
- **App Protection:** **Firebase App Check** (reCAPTCHA Enterprise for release builds, Debug provider for development)
- **Testing:** Node.js + `@firebase/rules-unit-testing` against the Firestore Emulator (`firestore.test.js`), plus JUnit / Robolectric setup

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts                 # App module configuration & dependencies
│   └── src/main/
│       ├── AndroidManifest.xml          # Minimal permissions (INTERNET only)
│       ├── java/com/example/
│       │   ├── MainActivity.kt          # Entry point, App Check init, auth gate & tab shell
│       │   ├── data/
│       │   │   ├── AiLearningService.kt # Structured Gemini stories, chats & moderation
│       │   │   ├── AppCheckHelper.kt    # Debug & reCAPTCHA App Check setup
│       │   │   ├── AuthHelper.kt        # Credential Manager Google Sign-In & auto sign-in
│       │   │   ├── FirestoreError.kt    # Structured Firestore error logging
│       │   │   ├── Models.kt            # Enums, Firestore models, badges & local safety filter
│       │   │   ├── StoryPawsRepository.kt # Real-time Firestore flows & batched writes
│       │   │   └── VoicePromptManager.kt  # Gemini TTS synthesis, WAV wrapping, cache & fallback
│       │   └── ui/
│       │       ├── StoryPawsViewModel.kt # Unidirectional StateFlow state holder
│       │       ├── components/
│       │       │   ├── SharedUi.kt      # AuthScreen, TopBar, Theme/Voice Sheet, Dialogs
│       │       │   └── StoryPawsArt.kt  # Realistic avatars, animated scenes, pet & charts
│       │       ├── screens/
│       │       │   ├── ChildSetupScreen.kt      # First-login name, age & avatar setup
│       │       │   ├── HomeScreen.kt            # Hero greeting, streak strip, guides & pet
│       │       │   ├── LearnScreen.kt           # 3-chapter stories & animal learning chats
│       │       │   ├── PetAvatarScreen.kt       # Pet care, avatar creator & badge gallery
│       │       │   ├── ClubhouseScreen.kt       # Moderated achievement feed & stickers
│       │       │   └── ParentDashboardScreen.kt # Math-gated progress, charts & controls
│       │       └── theme/
│       │           ├── Color.kt         # 4 bright palettes, Cozy Night & avatar swatches
│       │           ├── Theme.kt         # Light/dark M3 ColorSchemes & PlayfulShapes
│       │           └── Type.kt          # Fredoka & Nunito typography scale
│       └── res/
│           ├── drawable/                # Optimized hero banners & 6 realistic animal portraits
│           ├── font/                    # Bundled fredoka.ttf & nunito.ttf
│           ├── mipmap-*/                # Custom adaptive launcher icons
│           └── values/                  # strings.xml, themes.xml & Firebase config
├── firebase-blueprint.json              # Declarative Firestore schema contract
├── firestore.rules                      # Zero-trust security rules
├── firestore.test.js                    # Emulator unit tests for security rules
├── DESIGN.md                            # Full visual & interaction design system
├── ARCHITECTURE.md                      # Technical & security architecture
├── CONTRIBUTING.md                      # Contribution workflow & standards
├── SECURITY.md                          # Child-safety & security reporting policy
└── CODE_OF_CONDUCT.md                   # Community guidelines
```

---

## Getting Started

### Prerequisites

- **Android Studio** (supporting AGP `9.1.1`, `compileSdk 37`, `minSdk 24`)
- **JDK 17+** (Gradle compiles Java 11 targets)
- **Node.js 20+** and **Firebase CLI** (only needed to run Firestore rules tests)
- A **Firebase project** with:
  - Google Sign-In enabled in **Firebase Authentication**
  - **Cloud Firestore** database created
  - **Firebase AI Logic** enabled
  - **Firebase App Check** configured (Debug provider for dev, reCAPTCHA for release)

### Local Setup

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd StoryPaws
   ```

2. **Connect Firebase configuration**
   - Add your `app/google-services.json` from the Firebase Console.
   - Ensure `app/src/main/res/values/firebase_applet_config.xml` defines `firestore_database_id` (and `default_web_client_id` via Google Services) matching your Firebase project.
   - Register your debug SHA-1 fingerprint for Google Sign-In.

3. **Environment variables**
   - `.env.example` documents optional configuration—StoryPaws uses **Firebase AI Logic** directly, so no client-side `GEMINI_API_KEY` is required.

4. **Build the app**
   ```bash
   ./gradlew assembleDebug
   ```

5. **Run Firestore Security Rules Tests**
   ```bash
   firebase emulators:start --only firestore --project demo-no-project
   ```
   In another terminal:
   ```bash
   FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
   ```

---

## Child Safety & Privacy

- **Zero PII in Firestore:** User profiles store only a kid-friendly nickname, optional age range, avatar/pet customization, learning stats, and settings—no email addresses, phone numbers, or street addresses.
- **Minimal Android Permissions:** Only `android.permission.INTERNET` is declared in `AndroidManifest.xml`.
- **Two-Layer Clubhouse Moderation:** Every custom post passes a fast local safety filter (blocking unkind language and private info patterns like emails or 7+ digit phone numbers) followed by an AI moderation check before it is written to Firestore.
- **Zero-Trust Security Rules:** Strict owner isolation on `/users/{userId}` and `/users/{userId}/lessons/{lessonId}`, immutable ownership/creation timestamps, bounded field lengths/ranges, and `+1` cheer-only cross-user updates in `/clubhouseMessages/{messageId}`.

See [SECURITY.md](SECURITY.md) for details.

---

## Documentation

- **[DESIGN.md](DESIGN.md)** — Color palettes, typography, spacing, custom illustration guidelines, avatar & pet systems, and accessibility standards.
- **[ARCHITECTURE.md](ARCHITECTURE.md)** — System diagrams, data flow, Firebase AI & TTS synthesis pipeline, Firestore schema, and performance optimizations.
- **[CONTRIBUTING.md](CONTRIBUTING.md)** — How to contribute, code conventions, and testing checklist.

---

## Contributing

Contributions that make StoryPaws kinder, clearer, faster, and more joyful for young readers are warmly welcomed! Please read [CONTRIBUTING.md](CONTRIBUTING.md) and our [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) before opening a pull request.
