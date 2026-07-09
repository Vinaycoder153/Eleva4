# Database Schema

Two stores, kept in sync: **Room** (local, source of truth for UI) and **Cloud Firestore** (remote backup + cross-device sync). Room entity definitions live in `data/local/entity/`; this doc is the canonical reference for both.

## Room tables

### `tasks`
| Column | Type | Notes |
|---|---|---|
| id | String (PK) | UUID |
| userId | String | Firebase UID |
| title | String | |
| description | String | |
| category | Enum: STUDY, ASSIGNMENT, EXAM, PERSONAL, CODING, OTHER | |
| priority | Enum: LOW, MEDIUM, HIGH, URGENT | |
| dueDateEpochMillis | Long? | nullable |
| isCompleted | Boolean | |
| completedAtEpochMillis | Long? | |
| createdAtEpochMillis | Long | |
| isSynced | Boolean | dirty flag for Firestore push |

### `subjects`
| Column | Type | Notes |
|---|---|---|
| id | String (PK) | |
| userId | String | |
| name | String | |
| requiredAttendancePercent | Int | default 75 |
| colorHex | String | for chart theming |

### `attendance_records`
| Column | Type | Notes |
|---|---|---|
| id | String (PK) | |
| userId | String | |
| subjectId | String | FK → subjects.id (logical, not enforced by Room across tables here) |
| dateEpochMillis | Long | |
| status | Enum: PRESENT, ABSENT, CANCELLED, HOLIDAY | CANCELLED/HOLIDAY excluded from % calc |
| isSynced | Boolean | |

### `habits`
| Column | Type | Notes |
|---|---|---|
| id | String (PK) | |
| userId | String | |
| name | String | |
| emoji | String | |
| targetDaysPerWeek | Int | |
| currentStreak | Int | recomputed on each check-in |
| longestStreak | Int | |
| createdAtEpochMillis | Long | |
| isArchived | Boolean | soft delete |

### `habit_checkins`
Composite PK `(habitId, dateEpochDay)` — `dateEpochDay` is days-since-epoch (UTC), guaranteeing at most one check-in per habit per day and making streak math a simple consecutive-day walk.

### `dsa_problems`
| Column | Type | Notes |
|---|---|---|
| id | String (PK) | |
| userId | String | |
| title | String | |
| platform | String | default "LeetCode" |
| url | String | |
| topic | Enum: ARRAYS, STRINGS, LINKED_LIST, TREES, GRAPHS, DP, GREEDY, BACKTRACKING, MATH, OTHER | |
| difficulty | Enum: EASY, MEDIUM, HARD | |
| notes | String | solution notes |
| solvedAtEpochMillis | Long | used to compute daily streak |
| timeTakenMinutes | Int | |

### `study_sessions`
| Column | Type | Notes |
|---|---|---|
| id | String (PK) | |
| userId | String | |
| subjectId | String? | |
| startEpochMillis / endEpochMillis | Long / Long? | |
| durationMinutes | Int | |
| isPomodoro | Boolean | |
| pomodoroRounds | Int | |
| notes | String | |

## Firestore structure (mirrors Room, scoped per user)

```
/users/{userId}
    displayName, email, xp, level, createdAt
    /tasks/{taskId}
    /attendance/{recordId}
    /subjects/{subjectId}
    /habits/{habitId}
    /dsa_problems/{problemId}
    /study_sessions/{sessionId}
```

Sub-collections under `/users/{userId}/...` mean Firestore security rules can authorize an entire user's data tree with a single `isOwner(userId)` check (see `firestore.rules`).

## Sync strategy

1. All writes go to Room first → UI updates instantly via `Flow`.
2. New/changed rows are written with `isSynced = false`.
3. A sync pass (`TaskRepository.syncPendingTasks()`, `AttendanceRepository.syncPending()`, etc.) reads unsynced rows, pushes them to the matching Firestore path, then flips `isSynced = true`.
4. In production, trigger sync via a `WorkManager` `CoroutineWorker` with a network constraint, run periodically (e.g. every 15 min) and on app foreground — not implemented in this skeleton but the repositories already expose the hooks needed.
5. Conflict policy: last-write-wins by `createdAt`/timestamp fields — acceptable for a single-user-editing-their-own-data app. If you add multi-device concurrent editing, add a `updatedAtEpochMillis` and resolve on that instead.
