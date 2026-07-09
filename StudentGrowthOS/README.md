# Student Growth OS

A premium, offline-first Android app for student productivity, academics, and personal growth — built with Kotlin, Jetpack Compose, MVVM + Clean Architecture, Room, Firebase, and Gemini AI.

> **Scope note:** This repository is a real, compilable architectural foundation with several fully implemented feature modules (Auth, Dashboard, Tasks, Attendance, Habits, DSA Tracker). Study Planner/Pomodoro, full Analytics dashboards, and Gamification are architected and documented (see `docs/`) with clear extension points, but not fully built out — that's genuinely months of work for a small team. Treat this as the skeleton a real startup would fork and build the rest of the product on top of, not a finished Play Store submission.

## 1. Architecture

Clean Architecture in 3 layers, MVVM on top:

```
UI (Compose Screens) --> ViewModel --> Repository (interface, domain layer)
                                            |
                              -----------------------------
                              |                           |
                        Room (local, offline)      Firestore (remote, sync)
```

- **Presentation**: Jetpack Compose screens + `ViewModel`s (Hilt-injected), one `UiState` data class per screen, unidirectional data flow via `StateFlow`.
- **Domain**: Repository *interfaces* + domain models. No Android or Firebase imports here — keeps business logic testable in plain JUnit.
- **Data**: Room (`entity/`, `dao/`, `database/`) for local-first persistence, Firebase (`repository/*Impl.kt`) for auth + cloud sync, Gemini SDK wrapper for AI.

**Why offline-first:** every write goes to Room immediately (instant UI feedback, works on the metro/no signal). Rows carry an `isSynced` flag; a sync routine (call from `WorkManager` periodic work in production) pushes dirty rows to Firestore opportunistically. Firestore's own offline persistence cache is also enabled as a second safety net.

## 2. Folder structure

```
app/src/main/java/com/studentgrowthos/app/
├── di/                     Hilt modules (Database, Network/Firebase/Gemini, Repository bindings)
├── data/
│   ├── local/
│   │   ├── entity/         Room @Entity data classes (schema — see docs/DATABASE_SCHEMA.md)
│   │   ├── dao/             Room @Dao interfaces
│   │   └── database/       AppDatabase + TypeConverters
│   ├── remote/             (reserved for Retrofit/Ktor if you add non-Firebase APIs)
│   └── repository/         *RepositoryImpl.kt — Room + Firestore glue, sync logic
├── domain/
│   ├── model/              (pure Kotlin domain models, if you outgrow using entities directly)
│   ├── repository/         Repository interfaces (contracts consumed by ViewModels)
│   └── usecase/            (reserved — extract multi-step business logic here as it grows)
├── ui/
│   ├── theme/              Color.kt, Type.kt, Theme.kt — MD3 + glassmorphism gradient
│   ├── navigation/         Screen.kt (routes), NavGraph.kt
│   ├── components/         GlassCard, GradientButton, StatCard — reusable design system
│   └── screens/<feature>/  <Feature>ViewModel.kt + <Feature>Screen.kt per module
├── util/                   (reserved — formatters, notification helpers, WorkManager workers)
├── MainActivity.kt
└── StudentGrowthOSApp.kt   @HiltAndroidApp entry point
```

Docs live in `/docs`: database schema, testing strategy, deployment guide, and a roadmap for the modules not yet fully implemented (Study Planner/Pomodoro, Analytics, Gamification, AI Assistant screen).

## 3. Tech stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 (dynamic color, dark/light) |
| Architecture | MVVM + Clean Architecture + Repository pattern |
| DI | Hilt |
| Local DB | Room (offline-first) |
| Cloud | Firebase Auth, Cloud Firestore, Firebase Storage |
| AI | Google Gemini (`generativeai` SDK) |
| Navigation | Navigation Compose |
| Async | Kotlin Coroutines + Flow |
| Testing | JUnit4, Turbine, Espresso, Compose UI Test |

## 4. Getting started

1. Install Android Studio (Koala or newer), JDK 17.
2. Create a Firebase project → add an Android app with package `com.studentgrowthos.app` → download `google-services.json` into `app/`.
3. Enable **Email/Password** and **Google** sign-in methods in Firebase Console → Authentication.
4. Create a Cloud Firestore database (production mode) and deploy `firestore.rules` (see Deployment Guide).
5. Get a Gemini API key from Google AI Studio. Add it to `local.properties`:
   ```
   GEMINI_API_KEY=your_key_here
   ```
   and expose it via `buildConfigField` in `app/build.gradle.kts` (see `docs/DEPLOYMENT_GUIDE.md` — never commit real keys).
6. Sync Gradle, run on a device/emulator with API 26+.

## 5. What's fully implemented vs. architected-only

**Fully implemented (compiles, runs, offline-first, synced to Firestore):**
- Email/password + Google sign-up/sign-in, Firestore user profile creation
- Dashboard with live stats + Gemini-generated daily tip
- Task management (CRUD, priority, completion tracking)
- Attendance tracker (subject-wise %, eligibility prediction — "attend the next N classes")
- Habit tracker (daily check-in, streak calculation)
- DSA tracker (log problems, topic/difficulty, streak, notes)

**Architected + documented, not yet built (see `docs/ROADMAP.md`):**
- Study Planner (timetable + Pomodoro timer)
- Full Analytics dashboard (productivity/consistency scores, charts via Vico — dependency already added)
- Gamification (XP/levels/badges — schema fields already on the `users` Firestore doc)
- Dedicated AI Assistant chat screen (the `AiRepository` backing it is done; needs a chat UI)
