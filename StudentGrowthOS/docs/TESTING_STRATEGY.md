# Testing Strategy

## 1. Unit tests (JUnit4 + Coroutines Test + Turbine) — `app/src/test/`
Target the **domain/data** layers, since they contain the real logic and have zero Android framework dependencies where possible.

- **Repositories**: fake/in-memory DAOs and a fake Firestore wrapper; assert offline-first behavior (write hits Room immediately; `isSynced` flips only after a successful remote write; a failed remote write leaves the row pending for retry).
- **Streak logic** (`HabitRepositoryImpl.recomputeStreak`, `DsaRepositoryImpl.observeCurrentStreak`): table-driven tests over synthetic check-in date sets — consecutive days, gaps, same-day duplicate check-ins, timezone-boundary days.
- **Attendance math** (`SubjectAttendanceSummary.percentage`, `classesNeededToReachTarget`): edge cases — 0 classes recorded (should show 100%, not divide-by-zero), already above target (0 needed), impossible-to-reach targets within a bounded loop.
- **ViewModels**: use Turbine to assert `StateFlow` emissions in response to fake repository flows, e.g. `DashboardViewModel` combining four flows correctly recomputes on any single source changing.

## 2. Instrumented / UI tests (Espresso + Compose UI Test) — `app/src/androidTest/`
- Compose semantics-based tests for each screen: render with a fake ViewModel (constructor injection makes this easy — swap Hilt bindings via a `@TestInstallIn` module), verify key UI states (empty list, populated list, loading, error banner).
- Critical user flows as instrumented tests: sign up → land on Dashboard; add a task → appears in list → check off → moves out of "active"; mark attendance → percentage updates live.
- Screenshot/regression testing (optional): Paparazzi or Compose Preview screenshot tests for the design-system components (`GlassCard`, `GradientButton`, `StatCard`) across light/dark themes.

## 3. Firestore rules tests
Use the [Firebase Emulator Suite](https://firebase.google.com/docs/emulator-suite) with `@firebase/rules-unit-testing` (Node script, run via CI) to assert:
- A user can read/write only documents under their own `/users/{uid}` tree.
- Any attempt to read/write another user's sub-collection is denied.
- Unauthenticated requests are denied everywhere.

## 4. Manual / exploratory QA checklist before each release
- Airplane-mode pass: create tasks/attendance/habits fully offline, then reconnect and confirm sync.
- Rotate device / process death mid-form (e.g. Add Task dialog open) — no data loss, no crash.
- Dark mode + dynamic color (Android 12+) on at least one OEM skin (Samsung One UI is the most divergent).
- TalkBack pass over Dashboard and one CRUD screen — every interactive element has a content description.
- Cold-start time budget: dashboard should render within ~1s on a mid-tier device with Room cache warm.

## 5. CI recommendation
GitHub Actions (or equivalent): on every PR run `./gradlew testDebugUnitTest`, `./gradlew lintDebug`, and the Firestore rules emulator tests; run instrumented tests nightly on a device farm (Firebase Test Lab) rather than per-PR to keep feedback fast.
