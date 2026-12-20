# Security & Child Safety Policy

Protecting children and family accounts is the highest priority for **StoryPaws**.

## Safeguards Built Into StoryPaws

- **Google Sign-In Authentication:** Powered by Jetpack Credential Manager and Firebase Auth. Anonymous sign-in is not used.
- **Firebase App Check:** Requests to Cloud Firestore and Firebase AI Logic are protected by App Check (reCAPTCHA Enterprise in release builds, Debug provider during development).
- **Zero-Trust Firestore Rules:** Default-deny root policy, owner-isolated `/users/{userId}` and `/users/{userId}/lessons/{lessonId}` paths, strict schema validation (`hasAll` / `hasOnly`), bounded numeric/string limits, immutable `userId` and `createdAt` fields, and `+1` cheer-only cross-user updates in the clubhouse.
- **Two-Stage Clubhouse Moderation:** Custom messages pass both a fast on-device filter (blocking unkind language and private info patterns) and an AI safety check before publishing.
- **Parent Controls:** Grown-up check (`8 + 7 = ?`) gates reading goals, auto-read narration, voice settings, and clubhouse posting toggles.
- **Zero PII Profiles & Minimal Permissions:** Profiles avoid storing emails, phone numbers, or addresses, and `AndroidManifest.xml` requests only `android.permission.INTERNET`.
- **No Hardcoded Secrets:** StoryPaws uses Firebase AI Logic rather than embedding raw AI API keys in source code.

## Reporting a Vulnerability

If you discover a security bug, data exposure risk, or moderation bypass:

1. **Do not open a public issue.**
2. Report it privately through GitHub **Security Advisories** (*Security → Report a vulnerability*) on this repository, or contact the repository maintainers privately.
3. Include steps to reproduce, affected files/rules, and any suggested fix.

We will acknowledge reports promptly and prioritize fixes affecting child safety, authentication, or Firestore access control.
