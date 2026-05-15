# Kreeda-Prerana Scout

Android app implementation for the Project #88 PRD: an offline-first athlete performance tracker and grassroots talent discovery tool for PE teachers, coaches, and scouts.

## Implemented MVP

- Athlete profile CRUD with age, class, sport details, and local Room persistence.
- High-precision sprint timer using `SystemClock.elapsedRealtimeNanos()` with start, stop, lap, reset, and 0.01s display.
- Distance logger for long jump, high jump, shot put, and similar field events.
- Batch entry mode for up to 30 students in one event session.
- Automatic milestone badge awarding from preset School, District, and State benchmarks.
- Talent Curve chart with a visible District benchmark overlay and trend label.
- School leaderboard ranked by event performance.
- Offline-first Room database with unsynced flags.
- WorkManager Firebase Firestore sync worker scaffold.
- Kannada app-name localization and Material 3 Compose UI.

## Build

Open this folder in Android Studio, let Gradle sync, then run the `app` configuration.

Firebase dependencies are included, but this repo does not contain a real `google-services.json`. To enable live Firebase Auth/Firestore:

1. Create a Firebase Android app for package `com.mindmatrix.kreedaprerana`.
2. Place the downloaded `google-services.json` in `app/`.
3. Add `id("com.google.gms.google-services")` back to the `plugins` block in `app/build.gradle.kts`.

Without that file, the Room-backed offline app code remains usable for local development and demonstration.
