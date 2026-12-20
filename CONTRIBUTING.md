# Contributing to StoryPaws

Thank you for helping make **StoryPaws** a safer, warmer, and more joyful learning app for young readers!

## Ground Rules

- **Child-first design:** Every story, chat prompt, sticker, error message, and control should remain gentle, positive, and easy for children ages 3–12 to understand.
- **Privacy by default:** Never store PII (email addresses, phone numbers, real addresses, school names, or social handles) inside Firestore user profiles or clubhouse messages.
- **Minimal permissions:** Avoid adding sensitive Android permissions unless strictly necessary.
- **Accessibility matters:** Keep interactive touch targets at least `48.dp`, include meaningful `contentDescription` labels, and preserve `snake_case` `Modifier.testTag(...)` identifiers.

## How to Contribute

1. **Fork & branch** from `main`:
   ```bash
   git checkout -b feat/your-short-feature-name
   ```
2. **Keep changes focused** and follow the existing Kotlin + Jetpack Compose + Material 3 patterns documented in [ARCHITECTURE.md](ARCHITECTURE.md) and [DESIGN.md](DESIGN.md).
3. **Update docs & schemas together:** If you add or change a Firestore field, update:
   - `app/src/main/java/com/example/data/Models.kt`
   - `app/src/main/java/com/example/data/StoryPawsRepository.kt`
   - `firebase-blueprint.json`
   - `firestore.rules` (keep new fields optional for existing documents where appropriate)
   - `firestore.test.js`
4. **Verify before opening a PR:**
   - Run the Firestore security rules suite:
     ```bash
     FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
     ```
   - Build the Android debug app:
     ```bash
     ./gradlew assembleDebug
     ```
5. **Open a Pull Request** using the provided PR template.

## Commit Style

Use concise, clear imperative messages (for example: `Add reader voice preview chip on Learn screen` or `Optimize avatar portrait drawables for faster startup`).

## Reporting Issues

Use the GitHub Issue Templates for bugs or feature ideas. For security or child-safety vulnerabilities, please follow [SECURITY.md](SECURITY.md) instead of filing a public issue.
