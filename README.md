# Daily — Habit Tracker

Daily is a minimal Android-first habit tracker built as a local-first MVP. It is dark-mode-only, offline, and focused on daily habit marking without accounts or sync.

## Stack

- Kotlin
- Android native
- Jetpack Compose
- Material 3
- Room for local persistence
- DataStore Preferences for `activeHabitId`
- One Activity
- Lightweight MVVM
- Offline/local-first

## MVP Includes

- Create multiple habits.
- Select the active habit with horizontal chips.
- Edit the active habit title inline.
- Delete habits with confirmation.
- Monthly calendar with Sunday-first weeks.
- Day states: unmarked, completed, missed.
- Future days disabled.
- Weekly progress.
- Active streak pill.
- Read-only yearly overview bottom sheet.
- Empty state for first use.
- Local persistence across app restarts.

## Out Of Scope

- Login
- Backend
- Sync
- Analytics
- Social
- Achievements
- Reminders
- Settings
- Custom colors, icons, descriptions, or frequencies

## Test And Build

From Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

From macOS/Linux:

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Install On A Connected Android Device

Enable USB debugging, connect the phone, then run:

```powershell
.\gradlew.bat installDebug
```

Or on macOS/Linux:

```bash
./gradlew installDebug
```

## Technical Decisions

- `unmarked` days are not stored. Room only stores `Completed` and `Missed`.
- `HabitDayMarkEntity` uses a composite primary key of `habitId + date`.
- Habit deletion is a hard delete with `ON DELETE CASCADE` for daily marks.
- DataStore stores only the active habit id.
- Calendar, title, weekly progress, and streak rules live in pure Kotlin logic classes for fast tests.
- UI strings live in `strings.xml`; the MVP copy is English and can be localized later.
- The theme ignores light mode and keeps the app dark-only to match the mockups.
