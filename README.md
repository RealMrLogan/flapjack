# Hopper

Tap-to-fly Android game for kids. Built for low-end Android 13 tablets and adapts to phones. It is sideloaded only and launched from a parent launcher app.

- Package: `io.github.realmrlogan.hopper`
- Kotlin with plain platform Views. No AndroidX. minSdk 33.

## Build

Needs JDK 17 and the Android SDK (platform 35). Put the SDK path in `local.properties`.

```sh
JAVA_HOME=/path/to/jdk17 ./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug builds install as `io.github.realmrlogan.hopper.debug` ("Hopper Dev"), beside the release app, with separate progress.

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
