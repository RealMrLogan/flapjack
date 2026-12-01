# Flapjack

Tap-to-fly Android game for kids. Built for low-end Android 11+ tablets (including Fire tablets) and adapts to phones. It is sideloaded only and launched from a parent launcher app.

- Package: `io.github.realmrlogan.flapjack` (never change it once released, or installed copies stop updating)
- Kotlin with plain platform Views. No AndroidX. minSdk 30 (Android 11, so Fire tablets on Fire OS 8 work).

## Build

Needs JDK 21 and the Android SDK (platform 37). Put the SDK path in `local.properties`.

```sh
JAVA_HOME=/path/to/jdk21 ./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug builds install as `io.github.realmrlogan.flapjack.debug` ("Flapjack Dev"), beside the release app, with separate progress.

## Releasing

Merging to `main` releases automatically: `.github/workflows/release.yml` runs the tests, then builds a signed APK. It publishes the APK as GitHub Release `v1.<run>` with the asset `flapjack-1.<run>.apk`, then notifies the [Toybox](https://github.com/RealMrLogan/toybox) store. Changes that only touch docs (`*.md`) don't release.

- **Version numbers:** `versionCode` is `1000 + the release workflow's run number`, passed in as `-PversionCode`, and `versionName` is `1.<run number>`. Local builds stay at 1 / `1.0`.
- **Secrets:** the repo owner sets these in GitHub Actions secrets. Contributors don't need any of them, and pull requests run CI without them.
  - `FLAPJACK_KEYSTORE_B64`, `FLAPJACK_KEYSTORE_PASSWORD`, `FLAPJACK_KEY_ALIAS` and `FLAPJACK_KEY_PASSWORD`: the release key.
  - `TOYBOX_DISPATCH_TOKEN`: optional. Without it, the store is not notified.
- **Never change** the signing key, the package name or the `versionCode` scheme. Installed copies only update when all three stay compatible; otherwise players have to uninstall and lose their progress. The release workflow fails if the APK isn't signed with the expected key.

## Layout

`app/src/main/kotlin/io/github/realmrlogan/flapjack/`

- `run/`: the game. `Run` is the pure, unit-tested simulation and `GameView` draws it.
- `cosmetics/`: the catalog, the shop rules (`Shop`, behind the `ProfileStore` port) and the wardrobe screen.
- `menu/`: the main menu.
- Root: shared style, icons, and the sprite drawing for each cosmetic kind.

## Launching from another app

```kotlin
packageManager.getLaunchIntentForPackage("io.github.realmrlogan.flapjack")
```

The launcher also needs a matching `<queries><package android:name="io.github.realmrlogan.flapjack"/></queries>` entry.

## License

MIT, see [LICENSE](LICENSE). The bundled Fredoka and Nunito fonts are under the SIL Open Font License (`app/src/main/assets/fonts/OFL-*.txt`).
