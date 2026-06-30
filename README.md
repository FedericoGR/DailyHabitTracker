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
- Read-only yearly overview bottom sheet with historical year navigation.
- Simple per-habit stats: current streak, best streak, monthly completed count, monthly completion rate, and total completed.
- Per-habit local daily reminders with exact time and custom message.
- Local JSON backup export/import.
- Empty state for first use.
- Local persistence across app restarts.

## Out Of Scope

- Login
- Backend
- Sync
- Analytics
- Social
- Achievements
- Settings
- Custom colors, icons, descriptions, or frequencies

## Reminders

Reminders are local and configured per habit. Each habit can have one daily reminder with an exact time and a custom notification message.

Android permissions used:

- Notifications: requested only when saving an enabled reminder.
- Exact alarms: required when Android restricts exact alarm scheduling. The app opens system settings instead of silently falling back to inexact alarms.

## Local Backup

Daily can export habits, daily marks, and per-habit reminder settings to a local JSON file through Android's file picker. Import shows a preview and, after confirmation, replaces the current local data with the backup contents.

Backups stay on the device or wherever the user saves the file. There is no cloud storage, account, backend, or sync.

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
- Habit deletion also cancels its local reminder.
- Backup import cancels existing reminders, replaces local Room data in one transaction, and reprograms imported reminders when Android permissions allow it.
- DataStore stores only the active habit id.
- Calendar, title, weekly progress, and streak rules live in pure Kotlin logic classes for fast tests.
- UI strings live in `strings.xml` and `values-es/strings.xml`; Android picks English or Spanish from the system language.
- The theme ignores light mode and keeps the app dark-only to match the mockups.
