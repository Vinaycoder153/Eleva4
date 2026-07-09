# Roadmap — Modules Architected but Not Yet Built

These are wired into the tech stack (dependencies added, folders created, DI-ready) but need screens/logic written. Suggested build order:

## 1. Study Planner + Pomodoro (`ui/screens/studyplanner/`)
- Add `StudySessionRepository` (mirror the pattern in `TaskRepositoryImpl`) over the existing `study_sessions` Room table.
- Pomodoro timer: a `CoroutineWorker`-free approach using a `ViewModel`-scoped `Job` with `delay()` ticks is fine for foreground timing; for background-accurate timing when the app is minimized, use a foreground `Service` with a notification (required by Android for anything running >few seconds off-screen).
- Weekly timetable: a simple `List<TimetableSlot>` (day-of-week, subject, start/end time) stored as its own Room table; render with a 7-column grid in Compose.

## 2. Full Analytics Dashboard (`ui/screens/analytics/`)
- The `vico` charting library is already a Gradle dependency — use `Chart` composables from `com.patrykandpatrick.vico:compose-m3`.
- Productivity score: suggested formula — weighted average of (tasks completed on time %, study minutes vs. weekly goal %, habit check-in rate %). Keep the weights in one named constant so they're easy to tune.
- Consistency score: rolling 30-day standard deviation of daily "activity" (any task/habit/DSA/study action) — lower variance = higher consistency.
- Pull data via `combine()` over the existing repository flows exactly like `DashboardViewModel` already does — no new data layer needed for v1.

## 3. Gamification (XP / Levels / Badges)
- Firestore `users/{uid}` doc already has `xp` and `level` fields (see `AuthRepositoryImpl.createUserProfileDocument`).
- Award XP from a single place: a small `XpService` that repositories call after a completion event (task done, habit check-in, DSA problem logged) — avoids scattering XP math across every feature.
- Level curve: simple and predictable beats "clever" — e.g. `xpForLevel(n) = 100 * n * (n+1) / 2`.
- Badges: define as a static list of `Badge(id, condition: (UserStats) -> Boolean)`; evaluate on each stats change and diff against previously-unlocked badge IDs stored in Firestore.

## 4. AI Assistant Chat Screen (`ui/screens/ai/`)
- `AiRepository` (data layer) is fully implemented — `askStudyAssistant()` and `generateDailyRecommendation()` both work today.
- Build a standard chat UI: `LazyColumn` of message bubbles + bottom input bar, backed by an `AiViewModel` holding `List<ChatMessage>` in a `StateFlow`, appending user message → calling `askStudyAssistant` → appending the response.
- Pass real context into `contextSummary` (current tasks, attendance %, streaks) instead of the placeholder strings used in `DashboardViewModel`, so answers are actually personalized.

## 5. Notifications (low attendance alerts, habit reminders, task due dates)
- Use `WorkManager` for scheduled/periodic checks (e.g. daily 8am job: query attendance summaries, fire a notification if any subject is below its required %).
- Use `AlarmManager` + exact alarms only if you need to-the-minute precision (task due-date reminders); otherwise prefer `WorkManager` for battery efficiency, per the "battery-efficient background tasks" requirement.
