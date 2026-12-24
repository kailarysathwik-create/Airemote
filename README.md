# Airemote

[![Android build](https://github.com/kailarysathwik-create/Airemote/actions/workflows/android.yml/badge.svg)](https://github.com/kailarysathwik-create/Airemote/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

<img src="app/src/main/res/drawable/airemote_logo.png" alt="Airemote logo" width="96">

Airemote is a gesture-based remote control prototype for Android and TV interfaces. It uses camera-based hand landmarks to recognize gestures, move a cursor, and map hand poses to actions. The repository also includes a browser demonstration and project information pages.

**[Try the live hand-tracking demo](https://airemote.kpnstudios.com)**

## Project highlights

- **Touch-free interaction** — Point to move the cursor and pinch to select in the browser demo.
- **Hand tracking** — MediaPipe estimates 21 hand landmarks to support gesture recognition.
- **Android development** — Kotlin, CameraX, and Jetpack Compose underpin the TV interface and settings.
- **Custom camera concept** — A purpose-built webcam is planned as part of the startup. Its hardware prototype has yet to be built.
- **Open development** — MIT-licensed project code, automated Android builds, unit tests, and contribution guidance are available here.

## Try the demo

1. Open the [live demo](https://airemote.kpnstudios.com) in a browser with a webcam.
2. Go to the live gesture engine and select **Start Camera**.
3. Allow camera access, then show your hand in good lighting.
4. Point to move the cursor and pinch your thumb and index finger to select a tile.

Camera access is optional. The browser may need internet access to load the tracking libraries.

## Early hands-on feedback

The project was developed privately for about a year before its public GitHub release. During a college demonstration, 12 participants tried the working demo hands-on. The demonstration received positive informal feedback. A structured usability study and broader adoption data are still outstanding.

If you try the demo, you can share your experience through [GitHub Issues](https://github.com/kailarysathwik-create/Airemote/issues/new/choose). Please include your browser, device, and any reproducible observations. Avoid sharing camera images or personal information.

The [demo testing guide](.github/DEMO_TESTING.md) includes a hands-on checklist. Run `python -m unittest discover -s tests -v` for offline browser asset checks.

## Project status

- **Software demo** — A working demonstration is available in the repository.
- **TV app** — Development and fixes are ongoing. Some features remain incomplete.
- **Purpose-built webcam** — The startup concept includes a custom camera designed for the Airemote experience. A hardware prototype has not yet been built. The current software uses available cameras for development and demonstration.

The custom hardware is a planned part of the project. Its design and capabilities are still being developed.

### Development priorities

- Complete TV app navigation and validate gestures on physical Android TV devices.
- Improve network pairing security and test it across devices.
- Expand gesture regression tests and collect reproducible device feedback.
- Explore a hardware prototype for the purpose-built webcam when resources allow.

## Features

- Camera analysis with CameraX and MediaPipe Hand Landmarker
- Gesture recognition for pointing, pinching, fist holds, and volume-related poses
- A smoothed cursor and configurable gesture sensitivity
- Android TV-style interface, settings, and gesture feedback
- Local network discovery, WebSocket messaging, and pairing components
- Android accessibility service for supported system actions

## How it works

CameraX supplies frames to MediaPipe Hand Landmarker. The gesture state machine evaluates the landmarks and the cursor engine smooths pointer movement. The TV view model handles local actions, while network components provide a separate pairing and command path.

The browser demo is available by serving `www` locally. Device behavior depends on camera placement, lighting, and Android accessibility support.

## Project structure

```text
app/                    Android application
  src/main/java/        Kotlin source
  src/main/assets/      Hand landmark model
  src/main/res/         Android resources
gradle/wrapper/         Gradle wrapper
www/                    Static website and browser demo
.github/workflows/      Android build workflow
```

## Build the Android app

Install JDK 17 and the Android SDK with platform 34 and build tools 34.0.0. Open the project root in Android Studio, or set `ANDROID_HOME` to your SDK directory for command-line builds. Android Studio can also create a local `local.properties` file.

On Windows

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

On macOS or Linux

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/`. The app requires Android 7.0 or newer. Grant camera permission when prompted. Accessibility-based system actions require enabling the service in Android settings on a supported device.

Successful push builds also provide a debug APK and unit test report as [GitHub Actions artifacts](https://github.com/kailarysathwik-create/Airemote/actions/workflows/android.yml). These artifacts are intended for testing.

## Run the website

Visit the [live demo](https://airemote.kpnstudios.com), or serve the `www` directory locally and open `http://localhost:8000`.

```sh
python -m http.server 8000 --directory www
```

The browser demo uses external scripts and may require internet access and camera permission. Browsers generally require localhost or HTTPS for camera access.

## Prototype limitations

The Android entry point currently opens the TV interface and settings. Phone remote and pairing components are present in the source, but the role selector is not wired into the main navigation. Some update, media-key, and device features are simulated or incomplete. The OTA manager uses a placeholder update endpoint, and release builds are currently configured with the debug signing key. Configure production signing and review network security before distributing a release.

## Repository notes

Local SDK paths, build outputs, APKs, caches, personal photos, and separate concept materials are excluded by `.gitignore`. The tracked app and website use system fonts. Original local font files are excluded because their redistribution rights have not been verified. Third-party dependencies and model assets remain subject to their respective terms.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) for setup and contribution guidance. Read [SECURITY.md](SECURITY.md) before using network pairing or reporting a vulnerability.

## License

Original project code is available under the [MIT license](LICENSE).

## GitHub repository description

Gesture-based Android TV remote prototype using MediaPipe, CameraX, Kotlin, and WebSockets, with a browser demo.

Suggested topics: `android`, `kotlin`, `mediapipe`, `hand-tracking`, `gesture-recognition`, `android-tv`, `websocket`, `jetpack-compose`.
