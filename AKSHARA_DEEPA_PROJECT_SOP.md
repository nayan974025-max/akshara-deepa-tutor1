# Akshara-Deepa Android App SOP

## Document Control

- Document ID: AD-SOP-001
- Version: 1.0
- Date: 2026-05-06
- Author: Project Team
- Approver: Faculty Guide

## Purpose

This SOP defines the complete development, testing, and demo process for the Akshara-Deepa Android app. The app is an offline SSLC learning companion built in Kotlin with Jetpack Compose, Room, DataStore, Navigation Compose, MVVM, and WorkManager.

## Scope

Covered in this SOP:

- Offline syllabus and quiz database setup.
- Dashboard, syllabus tracker, quiz mode, review, analytics, and profile/settings screens.
- Mastery scoring, gap-area detection, daily goal tracking, and reminders.
- Local test and debug APK verification.
- Project review/demo preparation.

Not covered:

- Cloud login, server sync, payment, or admin dashboards.
- Publishing to Google Play.
- Real student production data migration.

## Prerequisites & Tools

- Android Studio with JDK 17.
- Android SDK platform matching the project compile SDK.
- Kotlin and Gradle sync access.
- Test device or emulator running Android 8.0 or newer.
- Project folder: `C:\Users\shrir\Downloads\Akshara-Deepa Tutor`.

## Architecture

- `MainActivity`: Starts the Compose app.
- `AksharaDeepaApp`: Creates the app container.
- `AppContainer`: Provides database, repository, preferences, and reminder scheduler.
- `AppDatabase`: Room database for chapters, questions, quiz attempts, user progress, and daily goals.
- `TutorRepository`: Single offline data source for screens and business logic.
- `AppViewModel`: MVVM state holder for dashboard, quiz, settings, and progress actions.
- `ScoringEngine`: Local formulas for quiz score, chapter mastery, subject mastery, and gap detection.
- `DailyReminderWorker`: WorkManager notification for daily study reminder.

## Step-by-Step Procedure

1. Open the project in Android Studio.
2. Let Gradle sync complete.
3. Verify package name is `com.aksharadeepa.tutor`.
4. Review the database layer:
   - Confirm `ChapterEntity`, `QuestionEntity`, `QuizAttemptEntity`, `UserProgressEntity`, and `DailyGoalEntity` exist.
   - Confirm DAO files expose chapter, question, quiz attempt, user progress, and daily goal operations.
   - Confirm `SeedData` inserts offline chapters and questions.
5. Run unit tests:
   ```powershell
   .\gradlew.bat test
   ```
6. Build the debug APK:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
7. Install and open the app on a device or emulator.
8. Demo the Home Dashboard:
   - Show overall progress card.
   - Show daily streak and subject mastery.
   - Show strength map and gap areas.
9. Demo the Syllabus Tracker:
   - Expand a subject.
   - Mark a chapter complete.
   - Return to Home and verify progress changes.
10. Demo Quiz Mode:
    - Start a quiz from a chapter or bottom navigation.
    - Select answers.
    - Use previous/next navigation.
    - Submit before the timer ends.
11. Demo Review:
    - Show final score.
    - Show correct and incorrect answers.
    - Show explanations.
    - Return home and verify mastery/gap updates.
12. Demo Analytics:
    - Open Strength Map & Analytics.
    - Show radar chart, gap areas, and strengths.
13. Demo Settings:
    - Edit student name.
    - Change quiz duration, question count, daily goal, reminder hour, font size, notifications, sound, and theme.
    - Save settings.
14. Reset progress only when preparing a clean demo.

## Exceptions & Troubleshooting

- If Gradle sync fails, check internet access and Android SDK installation.
- If `JAVA_HOME` is missing, set it to Android Studio JBR.
- If notification permission is denied, reminders may not display on Android 13 or newer.
- If the dashboard shows zero progress, complete a chapter or submit a quiz.
- If gap areas are empty, take a quiz and score below 50% in a chapter.
- If the APK does not install, uninstall older builds with a different signature and reinstall.

## Success Criteria

- `.\gradlew.bat test` passes.
- `.\gradlew.bat assembleDebug` succeeds.
- App opens without crashing.
- All main screens are reachable from navigation.
- Offline seed data appears without internet.
- Quiz submission updates review, mastery, progress, and daily goal.
- Settings persist after app restart.

## Review Checklist

- App name shown as Akshara-Deepa.
- No external AI-tool names appear in source, docs, UI, package names, or filenames.
- Screens visually match the provided dashboard, quiz, review, syllabus, and analytics references.
- Demo device has notification permission enabled if reminders are shown.
- Debug APK is available at `app\build\outputs\apk\debug\app-debug.apk`.
