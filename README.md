# GymLog (Offline Android Gym Tracker)

A clean, **100% offline** native Android gym workout tracker built with **Kotlin + Jetpack Compose + Material 3 + Room**. Fixed to **kg** units, no accounts, no cloud, no ads, and no `INTERNET` permission.

## Features
- **Diary (Home):** Week calendar strip with workout dots, daily streak badge, quick-start for today's routine or freestyle session, resume banner for in-progress workouts, and full workout history (view/edit/delete/repeat).
- **Routines:** Preloaded starter splits (*Push Day*, *Pull Day*, *Leg Day*, *Full Body 3-Day*) plus a custom routine builder with day-of-week scheduling, exercise reordering, target sets/reps, and per-exercise rest timers.
- **Active Workout Logger:** Live session timer, `Set | Prev | kg | Reps | ✓` logging rows, warm-up/working/drop/failure set tags, tap-previous to copy last lift, swap/add/remove exercises mid-session, automatic **rest countdown notification + vibration** (works when screen is locked), PR detection, and post-workout summary.
- **Exercises Library:** 60+ seeded gym exercises grouped by muscle & equipment with form instructions, personal history, best records, estimated 1RM chart, and custom exercise creation.
- **Progress:** Strength line charts (Est. 1RM, Max kg, Session Volume), last 7 days volume bar chart by muscle group, PR leaderboard, and Body Weight (`kg`) log & trend line.
- **Settings & Backup:** Dark/Light/System theme, default rest timer, auto-start toggle, keep-screen-awake toggle, and offline **JSON backup/restore** + **CSV workout export**.

## Build Instructions (Android Studio)
This PC currently only has Java 8 and no Android SDK installed, so to compile the APK:

1. Install **Android Studio** (includes **JDK 17** and the **Android SDK**):  
   https://developer.android.com/studio
2. Open this folder (`workout progress`) in Android Studio.
3. Let Gradle sync automatically (it downloads dependencies for Kotlin 2.0.21, Compose BOM 2024.12.01, and Room 2.6.1).
4. In the SDK Manager, ensure **Android SDK Platform 35** is installed.
5. Run on your Android phone via USB debugging, or go to **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Project Structure
- `app/src/main/java/com/gymlog/app/data/local/` — Room entities, DAO, DB, and seeded exercises/routines
- `app/src/main/java/com/gymlog/app/data/repository/` — Workout logic, PR detection, DataStore settings, JSON/CSV backup manager
- `app/src/main/java/com/gymlog/app/timer/` — Foreground `RestTimerService` + state manager
- `app/src/main/java/com/gymlog/app/ui/` — Material 3 theme, Compose Canvas charts, navigation, and all screens
