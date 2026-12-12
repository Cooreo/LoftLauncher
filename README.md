# Loft Launcher

A portrait Android Home app built with Kotlin and Jetpack Compose. Four illustrated rooms come furnished. Add your own, arrange objects and turn them into shortcuts. There is no account or server to set up.

## Build and try it

Use **JDK 17**, the **Android 35 SDK**, and the checked-in Gradle wrapper. Minimum device version: Android 9 (API 28).

```sh
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open **Loft Launcher** from your existing launcher first. The welcome tour and **Settings → System → Choose default home** both offer Android's Home chooser. You can return to another launcher under Android's **Default apps → Home app**. The upgrade installer is not needed to try Loft.

- **Swipe sideways** or use the arrows to change rooms. Tap the room name to create, rename or remove rooms.
- **Tap furniture** to open its portal. Choose apps to override automatic assignments. The trash can shows unassigned apps and does not uninstall anything.
- **Hold an object** or use the pencil to edit. Drag the object or its bottom-right resize handle. Add, swap or remove furniture on the bottom bar, then press Done.
- **Swipe up** for All apps. Hold an app to pin it, launch it or see Android's App info. Slide along the alphabetical index in A–Z mode. Swipe down at the top of the grid to dismiss.
- **Settings** controls architecture, palette, daily schedule, drawer sizing, charging effects, Home wallpaper, backups and updates. Tap a section title to collapse it.

## Verification

[Android CI](.github/workflows/android.yml) builds the debug APK, runs JVM tests and exercises the UI on an Android 15 emulator. The `loft-debug` artifact contains the APK and unit-test report. Artifacts are short-lived; binaries and signing credentials are not in the repository. To run the UI check locally, attach an **empty test device or emulator** (the test resets its Loft layout):

```sh
./gradlew connectedDebugAndroidTest
```

For release QA, also test a physical handset: incoming/ongoing calls, charging after wake, offline weather, the system installer, cutouts and wallpaper cropping. Check frame timing on the target device; emulated rendering does not establish a refresh-rate guarantee.

## Implementation map

| Package under `com.cooreo.loftlauncher` | Responsibility |
| --- | --- |
| `core/model`, `core/data` | Typed layout, assignments, serialized atomic JSON saves and recovery, process-lifetime launcher catalog and icon cache |
| `core/designsystem` | Resolution-independent art primitives and glass. API 33+ uses a refraction shader over a recorded scene. Older devices use a scaled backdrop. Text and icons render separately. |
| `core/system` | Weather, call state, photo decoding, Home wallpaper and verified updates |
| `feature/furniture` | One renderer, opening curve and panel per object. Register new `FurnitureModule`s in `common/Registry.kt`. |
| `feature/room` | Pager, 412-unit coordinate space, editing, architectural art, scheduling and charging |
| `feature/drawer`, `feature/settings` | Retained app drawer, welcome tour and virtualized preferences |

## Data and opt-ins

- The launcher scans **launchable activities** at process start, not every time the drawer opens. Favorites and recent launches are stored locally. The app does not need usage-access permission.
- `loft_config.json` lives in private app storage. A synced temporary file is atomically renamed, with the previous generation retained in `loft_config.json.bak`. Exported JSON can contain private app identifiers, links, coordinates and image references. Photos are not embedded; on another device, choose the files again. Restoring a backup does not override this device's weather location, call-state opt-in, mirroring opt-in or update channel.
- Weather is off until you supply coordinates. Those coordinates are sent to [Open-Meteo](https://open-meteo.com/) (weather data [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)). No device location permission is needed.
- Phone animation requests `READ_PHONE_STATE` only when enabled. It uses idle, ringing and active states, not call contents or contact details.
- Home mirroring replaces the **system** wallpaper with a still of the settled room, not the controls. It requests `FLAG_SYSTEM` only. Android may share Home wallpaper with the lock screen on devices without a separate lock picture. The overscan control compensates for OEM zoom differences. Disabling stops writes; it does not restore an earlier wallpaper.

## Updating a signed build

The in-app updater is for direct distribution. It checks public GitHub Releases in `Cooreo/LoftLauncher` **on request**. Use `vMAJOR.MINOR.PATCH` or an opt-in `vMAJOR.MINOR.PATCH-alpha.N` tag with a non-debug APK asset, matching `versionName`, higher `versionCode`, same package and same signing key. The updater checks the asset length, GitHub digest when supplied, package, version and signing certificates before creating a user-confirmed `PackageInstaller` session. No release is published by CI.

A new CI debug key is not a release key. A build signed with a different key cannot update an existing install. Export your configuration before replacing a differently signed build. The direct-distribution installer needs Android's per-source install approval; review distribution-channel requirements before publishing to an app store.
