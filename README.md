# EasyRemind

An Android app for weekly class schedules, class reminders and a focus timer.

## Run the app

1. Open this folder in Android Studio.
2. Sync the Gradle project.
3. Select the app configuration and a phone or emulator.
4. Run the app.

The project uses Kotlin, Jetpack Compose and Room. It requires Android SDK 36
to build and supports devices running Android 7.0 (API 24) or later.
Use Android Studio's bundled JDK for Gradle.

## Project layout

- app/src/main/java/com/app/easyremind/data: local database and settings
- app/src/main/java/com/app/easyremind/ui: screens, components and view models
- app/src/main/java/com/app/easyremind/reminder: class notifications
- app/src/main/java/com/app/easyremind/focus: focus timer
- app/src/main/java/com/app/easyremind/util: time and timetable calculations
- app/src/test: unit tests
- app/src/androidTest: device tests
- releases: saved APK installers (build a fresh APK for current source changes)
- backups: exported schedule data
- docs: maintenance notes

## Current behavior

Start and End Time open the clock picker with AM/PM.
Save Class saves the entry and returns to the schedule.
The Grid view displays each class as one continuous block and supports
five-day and seven-day layouts.

Notification permission must be enabled for class reminders.

## Check the code

On Windows:

    .\gradlew.bat :app:assembleDebug :app:testDebugUnitTest

The APK is written to app/build/outputs/apk/debug/app-debug.apk.
The local.properties file holds the SDK path for this computer.

## Schedule backups

Export a current schedule before restoring another backup.
The sample backup is in backups/schedule_backup.json.
