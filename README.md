# Hopper

Tap-to-fly Android game for kids. Built for low-end Android 13 tablets and adapts to phones. It is sideloaded only and launched from a parent launcher app.

- Package: `io.github.realmrlogan.hopper`
- Kotlin with plain platform Views. No AndroidX. minSdk 33.

## Build

Needs JDK 17 and the Android SDK (platform 35). Put the SDK path in `local.properties`.

```sh
JAVA_HOME=/path/to/jdk17 ./gradlew testDebugUnitTest assembleDebug
JAVA_HOME=/path/to/jdk17 ./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Release signing

Release builds read `~/.config/hopper-signing/keystore.properties`, which holds `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. If that file is missing, the release APK is built unsigned.

Keep the keystore backed up. Without it, installed copies can't be updated.

## Layout

`app/src/main/kotlin/io/github/realmrlogan/hopper/`

- `run/`: the game. `Run` is the pure, unit-tested simulation and `GameView` draws it.
- `cosmetics/`: the catalog, the shop rules (`Shop`, behind the `ProfileStore` port) and the wardrobe screen.
- `menu/`: the main menu.
- Root: shared style, icons, and the sprite drawing for each cosmetic kind.

## Launching from another app

```kotlin
packageManager.getLaunchIntentForPackage("io.github.realmrlogan.hopper")
```

The launcher also needs a matching `<queries><package android:name="io.github.realmrlogan.hopper"/></queries>` entry.
