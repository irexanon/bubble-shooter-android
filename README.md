# Bubble Shooter — Android 2D Arcade Game

A 60 FPS 2D arcade **Bubble Shooter** built in **Kotlin** and **Jetpack Compose**, featuring 120 levels across four vibrant worlds, tactical power-ups, daily rewards, English & Urdu support, and local Room progress persistence.

## Features

- **120 Levels Across 4 Worlds**
  - **Cosmic Night (1–30)**, **Sunny Meadow (31–60)**, **Twilight Glacier (61–90)**, and **Magma Volcano (91–120)**.
  - **4 Objective Modes:** Clear Skull-Bombs, Rescue Star Pets, Score Targets, and Clear All.
- **Special Bubbles & Tactical Boosters**
  - **Boosters:** Dynamite Bomb, Rainbow Orb, Piercing Lava Fireball, Lightning Row, and Undo Move.
  - **Board Mechanics:** Wall-bounce raycast aiming, bubble swap, ceiling drop pressure, and gravity-dropped floating clusters.
- **Economy, Retention & Play Store Readiness**
  - Daily Login Streak, Daily Quests & Missions, Lucky Spin Wheel, Lives Timer, and Cosmetics Shop.
  - First-launch Privacy Policy consent gate, in-app Privacy Policy & Terms reader, Support/Rate/Share shortcuts, and full local data deletion.

## Building & Signing Locally

### Debug Build
```bash
./gradlew :app:assembleDebug
```

### Signed Release Build
The release signing configuration in `app/build.gradle.kts` reads credentials from environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) or defaults to `my-upload-key.jks` at the project root:

```bash
export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
export STORE_PASSWORD="<your-keystore-password>"
export KEY_PASSWORD="<your-key-password>"
./gradlew :app:assembleRelease
```

The signed release APK is output to `app/build/outputs/apk/release/app-release.apk`.

## Running Unit Tests
```bash
./gradlew :app:testDebugUnitTest --tests "com.bubbleshooter.HexGridEngineTest"
```
