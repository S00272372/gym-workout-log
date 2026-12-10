# GymLog

Gym and workout log app for Android Studio

Artem Domashenko, S00272372

Prototype in Penpot: https://design.penpot.app/?screen=viewer&file-id=b91b2e38-9f03-8106-8009-129d4f11c8b7&page-id=b91b2e38-9f03-8106-8009-129d4f11c8b8&section=interactions&index=0&share-id=9a9b4840-107a-477e-8b98-bb6fba90066f

## Screenshots

<img src="docs/screenshots/home-light.png" width="180"> <img src="docs/screenshots/home-dark.png" width="180"> <img src="docs/screenshots/live-session.png" width="180"> <img src="docs/screenshots/workout-detail.png" width="180">

<img src="docs/screenshots/home-landscape.png" width="400">

## What it does

- add, edit and delete workouts with sets
- history and workout details with personal records
- live session that counts reps with the accelerometer, light sensor and rest timer
- progress photo with the camera
- weekly goal, streak and week chart on home
- daily reminder with WorkManager
- light and dark theme, portrait and landscape

## Built with

Kotlin, Jetpack Compose, Material 3, Room, WorkManager, CameraX

## How to run

Open the project in Android Studio and run it on an emulator (API 26 or newer).

Tests are in `app/src/test` and `app/src/androidTest`.
