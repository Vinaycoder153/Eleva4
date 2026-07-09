# Deployment Guide

## 1. Firebase project setup
1. Create a project at console.firebase.google.com.
2. Add an Android app with package name `com.studentgrowthos.app`; download `google-services.json` into `/app`.
3. **Authentication** → Sign-in method → enable Email/Password and Google.
4. **Firestore Database** → create in production mode, pick a region close to your primary user base.
5. Deploy security rules: `firebase deploy --only firestore:rules` (using the `firestore.rules` file at repo root — never launch with test-mode "allow read, write: if true" rules).
6. **Storage** → enable, and write equivalent owner-only rules for any user-uploaded files (e.g. profile photos).

## 2. Secrets management
Never hardcode the Gemini API key or Firebase web client ID in source:
- Put `GEMINI_API_KEY=...` in `local.properties` (already gitignored) and read it in `app/build.gradle.kts`:
  ```kotlin
  val geminiApiKey = gradleLocalProperties(rootDir).getProperty("GEMINI_API_KEY") ?: ""
  buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
  ```
- For production, prefer **not** calling Gemini directly from the client at all — proxy through a Firebase Cloud Function that holds the key server-side and can rate-limit per user. The `AiRepository` interface already isolates this so swapping the implementation later is a one-file change.
- `google-services.json` is safe to ship in the APK (it's not a secret), but still keep it out of public repos as a matter of hygiene.

## 3. Signing & release build
1. Generate an upload keystore: `keytool -genkey -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload`.
2. Configure signing in `app/build.gradle.kts` `signingConfigs { release { ... } }`, sourcing the keystore path/passwords from environment variables or a local, gitignored `keystore.properties` — never commit them.
3. Enable Play App Signing (recommended) so Google manages your final signing key.
4. Build: `./gradlew bundleRelease` → produces `app/build/outputs/bundle/release/app-release.aab`.

## 4. Play Console checklist
- Complete Data Safety form (this app collects: account info, task/attendance/habit data tied to the user — declare Firebase Auth + Firestore usage accurately).
- Privacy Policy URL required (mandatory given Firebase Auth + personal data collection).
- Content rating questionnaire.
- Target API level must meet Play's current minimum (Android 14/API 34+ target as of 2025–2026 policy; keep `targetSdk` current each year).
- Internal testing track first → closed testing (12+ testers, 14 days) if you're a new developer account, per Play's current policy → production.

## 5. Post-launch operational basics
- Enable Firebase Crashlytics (add the SDK + plugin) before your first public release — flying blind on crashes is the #1 avoidable mistake.
- Enable Firebase Performance Monitoring for cold-start and network trace visibility.
- Set Firestore budget alerts in Google Cloud Billing — a free-tier student app can blow through the Firestore free quota fast if listeners aren't scoped/cleaned up correctly.
- Version your Firestore document shapes; when you add fields, make repository code tolerant of missing fields from older app versions still in the wild.
