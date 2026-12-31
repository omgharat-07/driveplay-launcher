# DrivePlay Launcher (CarPlay-Style Android Head Unit Launcher)

A custom native Android Home Launcher (`CATEGORY_HOME`) built with **Kotlin + Jetpack Compose**, designed specifically for landscape aftermarket Android car stereos (`1024x600`, `1280x720`, Android 8.0+ / API 26+).

## Key Features
- **CarPlay-Style Left Dock Rail**: Live clock (12h/24h), Wi-Fi & Bluetooth status indicators, 3 quick-access pinned app slots (auto-populated with Navigation, Music/Radio, and Phone/CarLink on first boot), Grid Home reset button, and Settings shortcut.
- **Paged App Grid (`4x2` or `5x2`)**: Large, high-contrast squircle app icons with horizontal paging, page dots, press animations, and automotive-first smart sorting.
- **Universal Media Bar**: Uses Android `NotificationListenerService` + `MediaSessionManager` (with media-key fallback) to display album art, track title, artist, progress bar, and Play/Pause/Prev/Next controls for Spotify, YouTube Music, Bluetooth audio, and other media apps.
- **Long-Press App Actions**: Long-press any app to pin it to Dock Slot 1/2/3, move it to Page 1, hide factory bloatware apps, or open Android App Info.
- **Car Stereo Polish**:
  - 5 built-in dark CarPlay gradient wallpapers
  - Full-screen immersive mode (hides Android system bars)
  - Software night-driving dimmer overlay
  - 1-tap shortcuts to Android Default Home settings and Notification Access

---

## Project Structure
- `app/src/main/java/com/driveui/carlauncher/MainActivity.kt` — Launcher activity (`singleTask`, landscape, immersive system bar handling, Home button reset).
- `app/src/main/java/com/driveui/carlauncher/data/` — `AppRepository` (live package queries & icon rendering), `AppOrdering`, `LauncherPrefs`.
- `app/src/main/java/com/driveui/carlauncher/media/` — `MediaNotificationListener` & `MediaRepository`.
- `app/src/main/java/com/driveui/carlauncher/system/` — `SystemStatusRepository` (clock, Wi-Fi, Bluetooth state).
- `app/src/main/java/com/driveui/carlauncher/ui/` — `DrivePlayHomeScreen`, `SideDock`, `MediaBar`, `AppGrid`, `SettingsOverlay`, and `Theme`.

---

## Building the APK

### Option A: Cloud Build with GitHub Actions (No Android Studio Needed)
This project includes `.github/workflows/build-apk.yml` so GitHub can compile the APK in the cloud for free:

1. Create a new repository on GitHub (public or private).
2. Upload/push the contents of `driveplay-launcher` (including the hidden `.github` folder!) to the `main` branch.
3. Open the **Actions** tab on GitHub and click the **Build DrivePlay APK** run (or click **Run workflow**).
4. Once finished, scroll down to **Artifacts** and download **`driveplay-launcher-debug-apk`**.
5. Unzip it to get `app-debug.apk` and install it on your stereo via USB or ADB.

### Option B: Build Locally in Android Studio
> **Note:** Because this project was generated without a pre-installed local Gradle binary, `gradle/wrapper/gradle-wrapper.properties` is included (`Gradle 8.13` + `AGP 8.13.2`), while `gradle-wrapper.jar` is not committed.

1. Install **Android Studio** (with Android SDK API 36 and JDK 17).
2. Open this folder (`driveplay-launcher`) via **File > Open**.
3. Wait for Android Studio to sync Gradle. *(If you want to run `./gradlew` from the command line, run `gradle wrapper --gradle-version 8.13` once in the project root or use Android Studio's Gradle panel.)*
4. Build an installable APK via **Build > Build Bundle(s) / APK(s) > Build APK(s)** (debug APK output: `app/build/outputs/apk/debug/app-debug.apk`).

---

## Installing & Setting Up on Your Android Car Stereo

### Install the APK
- **Via USB Flash Drive**: Copy `app-debug.apk` to a USB drive, plug it into your stereo's USB port, and open it with the stereo's **File Manager** (allow "Install unknown apps" if prompted).
- **Via ADB (Wi-Fi or USB)**:
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```

### First-Time Setup on the Stereo
1. Open **DrivePlay Launcher**.
2. Tap the **Settings** gear icon at the bottom of the left dock:
   - Go to **Stereo Setup > Set as Default Home Launcher** and select **DrivePlay Launcher**.
   - Go to **Stereo Setup > Enable Universal Media Sync** (or tap **Enable** on the top media bar) and toggle **DrivePlay Media Sync** ON so Spotify / YouTube Music / BT metadata and controls work.
3. Long-press any unwanted factory/system app to **Hide** it, or **Pin** your favorite Maps, Music, Radio, or ZLink/Carlinkit apps to the 3 left dock slots.

### Aftermarket Head Unit Troubleshooting
Some Chinese Android stereos (such as FYT, TopWay, or TS10 firmware) override Android's standard Home setting after reboot. If that happens:
- Open **Settings > Car Settings / Factory Settings** on the stereo (common factory codes: `8888`, `1234`, `3368`, or `16176699`) and check for a **Default Launcher** or **UI Style** option.
