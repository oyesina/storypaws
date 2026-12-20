# StoryPaws Design System (`DESIGN.md`)

> A warm, storybook-inspired Material Design 3 system crafted for children ages 3–12 and reassuring for parents.

---

## 1. Design Philosophy

StoryPaws blends **picture-book warmth** with **modern Material Design 3 clarity**:

- **Inviting & Joyful, Never Chaotic:** Generous whitespace, soft rounded containers, and curated color harmonies keep young readers focused without visual clutter.
- **Tactile & Kid-Sized:** Chunky buttons, rounded cards, and generous touch targets (`>= 48.dp`) make every interaction easy on small hands.
- **Illustrated Storybook Polish:** Painterly hero banners and realistic animal portraits are paired with crisp Compose `Canvas` animations so screens feel alive yet remain lightweight and fast to render.
- **Parent-Trusted Clarity:** Clean KPI tiles, calm bar charts, and obvious safety shields give grown-ups immediate confidence.

---

## 2. Color System

StoryPaws ships with **four playful light palettes** plus a cohesive **Bedtime Mode** dark theme that preserves each palette's signature accent colors. Color tokens are defined centrally in `app/src/main/java/com/example/ui/theme/Color.kt` and wired via `colorSchemeFor()` in `Theme.kt`.

### Playful Light Palettes

| Palette (`AppThemeId`) | Primary | Primary Container | Secondary | Tertiary | Background | Surface Variant | Ink (`onSurface`) | Muted (`onSurfaceVariant`) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| **Meadow Mint** *(default)* | `#1A9E78` | `#C5F4E1` | `#FF8F3F` | `#5A7CFF` | `#F8FBF4` | `#EAF3EC` | `#1B2B25` | `#587066` |
| **Berry Picnic** | `#E0487E` | `#FFD8E5` | `#FFA02E` | `#19A9B5` | `#FFF7FA` | `#FAECF1` | `#331C26` | `#7A5666` |
| **Starry Lagoon** | `#0E88C9` | `#CDEEFF` | `#35B87F` | `#FFB526` | `#F3FAFF` | `#E4F2FA` | `#142A38` | `#4E6B7C` |
| **Mango Sunset** | `#F26B29` | `#FFDFCD` | `#7F52D9` | `#1FA69A` | `#FFF8F2` | `#FAF0E6` | `#342218` | `#7A5F50` |

### Bedtime Mode (Cozy Night Dark Theme)

Rather than harsh pure black, Bedtime Mode uses deep storybook slate surfaces:

| Token | Hex | Usage |
| --- | --- | --- |
| `CozyNightBg` | `#141B24` | App canvas background |
| `CozyNightSurface` | `#1E2836` | Cards, sheets, navigation bar |
| `CozyNightSurfaceVar` | `#273445` | Input fills, tracks, subtle pills |
| `CozyNightInk` | `#F2F6FA` | Primary readable text |
| `CozyNightMuted` | `#9EB0C4` | Secondary labels & icons |

Each palette automatically swaps to lifted pastel accents in dark mode (e.g., Meadow Mint uses `#5ADFB4` primary, `#FFAE70` secondary, `#8EA7FF` tertiary) to preserve comfortable contrast.

### Semantic & Expressive Accents

| Token | Hex | Role |
| --- | --- | --- |
| `StarGold` | `#FFC233` | Stars, hero read button, gold avatar ring, stage sparkles |
| `StreakFlame` | `#FF6D3B` | Reading streak flame & completed 7-day paw badges |
| `HeartPink` | `#FF5C8A` | Clubhouse cheers, pet mood heart & rosy accents |
| `LeafGreen` | `#2EB872` | Completed goal progress, moderation shield, safe feedback |
| `SoftError` | `#D9434F` | Gentle validation/error text (`#FFDAD9` container) |

### Avatar Halo Swatches (`AvatarBgColors`)

Kids personalize the soft tinted ring surrounding their realistic animal portrait:

| Key | Hex |
| --- | --- |
| `SUNSHINE` | `#FFE59A` |
| `MINT` | `#BFF0D8` |
| `SKY` | `#BFE6FF` |
| `BERRY` | `#FFCDE0` |
| `LAVENDER` | `#DED2FF` |
| `PEACH` | `#FFD5BC` |

---

## 3. Typography

Fonts are **bundled locally** under `app/src/main/res/font/` (`fredoka.ttf` and `nunito.ttf`) so headings and reading copy render immediately with zero network dependency.

- **Display, Headlines, Titles & Button Labels:** **Fredoka** — rounded, bouncy, approachable storybook personality.
- **Body Reading Copy & Metadata:** **Nunito** — warm, open counters designed for effortless child reading.

| Style | Font | Weight | Size / Line Height | Primary Use |
| --- | --- | --- | --- | --- |
| `displayLarge` | Fredoka | Bold | `36sp / 42sp` | Auth screen wordmark |
| `headlineLarge` | Fredoka | Bold | `28sp / 34sp` | Onboarding welcome, major headers |
| `headlineMedium` | Fredoka | SemiBold | `23sp / 29sp` | Card titles, dialog headers, sheet headers |
| `titleLarge` | Fredoka | SemiBold | `20sp / 26sp` | Section titles, top app headers |
| `titleMedium` | Fredoka | SemiBold | `16sp / 22sp` | Card titles, primary buttons, nicknames |
| `titleSmall` | Fredoka | Medium | `14sp / 20sp` | Row headings, voice labels, badge titles |
| `bodyLarge` | Nunito | Normal | `16sp / 24sp` | Story chapter paragraphs |
| `bodyMedium` | Nunito | Normal | `14sp / 20sp` | Chat bubbles, card descriptions |
| `bodySmall` | Nunito | Normal | `12sp / 16sp` | Helper text, subtitles, chart captions |
| `labelLarge` | Fredoka | SemiBold | `14sp / 18sp` | Segmented/control labels |
| `labelMedium` | Nunito | Bold | `12sp / 16sp` | Streak/star counters, chip text |
| `labelSmall` | Nunito | Bold | `11sp / 14sp` | Compact pills, badge labels, weekday keys |

---

## 4. Shape, Spacing & Layout Grid

### Shape Scale (`PlayfulShapes`)

StoryPaws favors friendly, pillowy corners throughout:

| Token | Corner Radius | Typical Components |
| --- | --- | --- |
| `small` | `14.dp` | Feature pills, lesson badges, compact buttons |
| `medium` | `20.dp` | Input fields, theme/voice option tiles, secondary cards |
| `large` | `26.dp` | Feature cards (daily challenge, pet summary, clubhouse banner) |
| `extraLarge` | `32.dp` | Hero overlays, modal surfaces |
| Full pill | `CircleShape` | Avatars, icon action buttons, streak paw nodes, progress bars |

### Spacing Conventions

Built on an **8.dp rhythm** with gentle breathing room:

- **Screen horizontal gutter:** `16.dp` (`20.dp–24.dp` on focused welcome/auth/onboarding screens)
- **Vertical card gap:** `12.dp–16.dp`
- **Card internal padding:** `14.dp–18.dp` (`22.dp–24.dp` on hero showcase cards)
- **Control spacing:** `8.dp–12.dp`
- **Content max width:** Centered fluid reading constraints (`widthIn(max = 360.dp–460.dp)`) on auth & onboarding screens for tablets and foldables

### Navigation Architecture

- **Persistent Top Resource Bar** (compact avatar, nickname, streak count, star balance, Themes & Voices button, Parent Dashboard shield)
- **4-Tab Material 3 Bottom Navigation Bar:**
  1. **Home** — Hero greeting, daily reading challenge, 7-day paw strip, animal guides carousel, pet snapshot, badge ribbon
  2. **Learn** — Segmented switch between **Stories** and **Animal Chat**, guide chips, live voice chip
  3. **Pet** — Segmented switch between **My Pet**, **Avatar**, and **Badges**
  4. **Club** — Moderated Kindness Clubhouse feed, quick stickers, AI-checked composer
- **Secondary Overlays:** Modal **Themes & Voices** bottom sheet, **Badge Celebration** dialog, and full-screen math-gated **Parent Dashboard**

---

## 5. Visual Assets & Illustration System

### Bundled Storybook Artwork (`app/src/main/res/drawable/`)

All raster artwork is pre-optimized for fast startup decoding (`SurfaceSyncGroup`-safe):

| Asset | Purpose |
| --- | --- |
| `img_storypaws_icon.jpg` | Custom adaptive launcher foreground & Auth screen emblem |
| `img_world_hero.jpg` | Auth, Onboarding & Home hero sunlit treehouse library |
| `img_animal_guides.jpg` | Group portrait banner of Barnaby Bear, Pip the Owl & Sunny Fox |
| `img_pet_garden.jpg` | Sunny garden backdrop behind the animated virtual pet |
| `img_clubhouse_banner.jpg` | Treehouse clubhouse header banner |
| `img_avatar_{fox,bear,owl,bunny,frog,cat}.jpg` | Six 360×360 realistic painterly animal portraits (`~26–39 KB` each) |

### Realistic Avatar Composition (`CustomAvatar`)

Rather than smiley glyphs, `CustomAvatar` layers three crisp elements inside a square bounding box:

1. **Outer Frame Ring:** `CLASSIC`, `RAINBOW` (sweep gradient), `GOLD_STARS` (gold ring + corner glints), or `MINT_LEAF`.
2. **Tinted Halo + Real Portrait:** Selected `AvatarBgColors` ring surrounding a `CircleShape`-cropped realistic animal portrait.
3. **Proportional Accessory Overlay:** Subtle `Canvas`-drawn **Explorer Hat**, **Flower Crown**, **Glasses**, **Star Hat**, or **Headphones** positioned to keep eyes and expressions clear.

### Dynamic Compose `Canvas` Art (`StoryPawsArt.kt`)

- **`StoryVisualCanvas`** — Gently animated gradient scenes keyed to `VisualScene` (`FOREST`, `SPACE`, `OCEAN`, `RAINBOW`, `GARDEN`, `FRIENDS`) synced in real time to story chapters and chat replies.
- **`VirtualPetCanvas`** — Continuously bobbing companion (`DRAGON`, `BUNNY`, `PUP`) evolving visually across 5 stages (*Cozy Egg* → *Tiny Hatchling* → *Sprout Buddy* → *Brave Explorer* → *Wonder Star*) with stage-scaled body size, wings/sprout/crown, orbiting sparkles, and mood-responsive eyes.
- **`BadgeMedallion`** — Color-coded circular achievement badges with lock state for unearned goals.
- **`WeeklyBarChart`** — Minimal rounded bar chart displaying the last 7 days of reading minutes for the Parent Dashboard.

---

## 6. Voice & Read-Aloud UX

To keep narration feeling warm and alive:

- Every reader screen (**Home** greeting, **Daily Challenge**, **Story** chapter card, **Animal Chat** guide replies) displays an accessible speaker action button (`Icons.Rounded.VolumeUp`).
- **Clear Synthesis Feedback:** While Gemini TTS generates speech, the button transitions cleanly to a compact circular progress indicator (`isGeneratingVoice`), then to `Icons.Rounded.Stop` during playback.
- **Voice Discovery:** A subtle `Voice: <Label>` chip sits alongside the animal guides inside **Learn**, and the full `VoicePickerSection` appears in both the **Themes & Voices** sheet and the **Parent Dashboard**.
- **Graceful Notice:** If the device is offline and falls back to local TTS, a friendly tinted pill explains why—never showing a scary error dialog.

---

## 7. Screen-by-Screen Highlights

| Screen | Core Experience |
| --- | --- |
| **Auth** | Full-bleed hero image fading into background, floating circular emblem, 3 feature pills (*AI Stories, Safe Club, Rewards*), single clear **Sign in with Google** CTA. |
| **Child Setup** | First-login welcome with live avatar preview, name input, 2×5 chunky age grid (`3–12`) displaying automatic reading-level pill, and realistic animal buddy portrait cards. |
| **Home** | Gradient-scrimmed hero greeting with golden **Read Story** CTA, Daily Reading Challenge with 7-day paw streak strip and quick minute buttons, animal guide cards with dual Story/Chat buttons, live pet evolution preview card, and badge medallion ribbon. |
| **Learn (Stories)** | Illustrated topic picker + custom story idea field → 3-chapter card with animated scene, chapter pill, voice button, **Word Spark** vocabulary callout, and branching choice buttons. |
| **Learn (Chat)** | Live scene header reacting to conversation topic, asymmetric chat bubbles with read-aloud icon & **Key Fact** chip, quick starter question chips, and rounded message bar. |
| **Pet / Avatar / Badges** | Garden showcase stage with stage/mood pills, XP bar & Pet/Feed buttons; live avatar studio with portrait thumbnail cards, color circles, accessory & frame chips; 2-column collectible badge grid. |
| **Kindness Clubhouse** | Shield-badged treehouse banner, tinted moderation feedback strip, approved message cards with badge pills & pink Cheer counters, quick safe stickers, and AI-checked composer (honoring parent pause state). |
| **Parent Dashboard** | Gentle math gate (`8 + 7 = ?`), 2×2 KPI tiles, 7-day bar chart, daily goal chips, auto-read & clubhouse toggles, full `VoicePickerSection`, recent lesson list, and softly styled **Sign Out** button. |

---

## 8. Accessibility & Quality Standards

- **Touch Targets:** Interactive elements preserve `>= 48.dp` touch areas (including `IconButton`, age buttons, background swatches, and preview controls).
- **Content Descriptions:** Meaningful labels on all functional icons, portraits, streak statuses, and audio state toggles (`"Preview Warm Storyteller"`, `"Stop reading aloud"`, `"Selected voice"`, etc.).
- **Automated Testing Identifiers:** Consistent `snake_case` `Modifier.testTag(...)` identifiers on primary actions, inputs, tabs, voice cards, and theme switches.
- **Window Insets & Edge-to-Edge:** `enableEdgeToEdge()` paired with `statusBarsPadding()` and `navigationBars` inset handling across all roots and dashboards.
- **Window Background Match:** `themes.xml` sets `#F8FBF4` (matching `MeadowBg`) so startup renders seamlessly without white/black flash.
