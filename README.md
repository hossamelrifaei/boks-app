# Boks app

The Boks app for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform. It uses [boks-backend](https://github.com/hossamelrifaei/boks-backend).

- `shared`: everything both apps share, screens included
- `androidApp`, `iosApp`: small wrappers that start the shared app

## Run it

Start the backend first (`npm run start:dev`). Emails arrive in the test inbox at http://localhost:8025.

- **Android:** open this folder in Android Studio and run `androidApp` on an emulator.
- **iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run it on a simulator.

On a real Android phone connected by USB, run `adb reverse tcp:3000 tcp:3000` and change the debug `API_URL` in `androidApp/build.gradle.kts` to `http://localhost:3000`.

## Before publishing

Set the address of the live backend: `boks.apiUrl` in `gradle.properties` for Android and `API_URL` in `iosApp/Configuration/Config.xcconfig` for iOS.

## Test

`./gradlew :shared:testAndroidHostTest`

Fonts and icons: DM Sans, Instrument Serif and Lucide. Their licenses are in `licenses`.

Based on the [KMP App Template](https://github.com/Kotlin/KMP-App-Template) by JetBrains (Apache License 2.0, see `LICENSE`).
