# Daily - Habit Tracker

Daily is a minimal Android-first habit tracker built as a local-first MVP.

## Stack

- Kotlin
- Android native
- Jetpack Compose
- Material 3
- Room for local persistence
- DataStore Preferences for `activeHabitId`
- One Activity, lightweight MVVM
- No backend, login, sync, analytics, or external services

## Run

From the project root:

```bash
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

## Install On A Connected Android Device

Enable USB debugging, connect the phone, then run:

```bash
./gradlew installDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat installDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Tests

```bash
./gradlew testDebugUnitTest
```

The unit tests cover:

- day status toggle order
- weekly progress counting
- streak behavior
- disabled future days

## Technical Decisions

- `unmarked` days are not stored. Room only stores `Completed` and `Missed`.
- `HabitDayMarkEntity` uses a composite primary key of `habitId + date`.
- Habit deletion is a hard delete with `ON DELETE CASCADE` for daily marks.
- DataStore stores only the active habit id.
- Calendar and streak rules live in pure Kotlin logic classes for fast tests.
- UI strings live in `strings.xml`; the MVP copy is English and can be localized later.
- The theme ignores light mode and keeps the app dark-only to match the mockups.
