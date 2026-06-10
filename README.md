# Motion Cue

Motion Cue is a native Android application that provides subtle visual motion cues as a system-wide overlay. It uses fused accelerometer, gyroscope, and gravity sensor data to render peripheral motion dots, a dynamic horizon, and a motion cube that respond to acceleration, braking, and turns.

Built with Kotlin, Jetpack Compose, MVVM, Hilt, Coroutines/Flow, DataStore, and Android foreground services.

## Preview

| Intro Screen | Main Content | Bubble Overlay |
| --- | --- | --- |
| ![Intro screen](ss/1.jpg) | ![Main content page](ss/2.jpg) | ![Bubble overlay enabled](ss/3.jpg) |
| Animated brand splash before entering the app. | Controls, permissions, customization, and live telemetry. | System-wide visual cues rendered above other apps. |

## Key Features

- System-wide, touch-through Android overlay using a foreground service.
- Motion Dots driven by fused sensor data and spring-damper physics.
- Dynamic Horizon that subtly tilts and shifts with vehicle motion.
- Motion cube for an additional compact movement reference.
- Immediate overlay startup with smooth, calibrated motion response.
- Single Motion Sensitivity control for predictable tuning.
- Customizable bubble color, size, count, opacity, horizon color, horizon thickness, and overlay transparency.
- Light, dark, and system theme support.
- Persistent settings with Android DataStore.

## How It Works

Motion Cue continuously processes device sensor data through a motion-estimation pipeline:

```text
Accelerometer + Gyroscope + Gravity
        -> Sensor fusion and orientation estimation
        -> Gravity removal
        -> World-frame acceleration
        -> Filtering and vehicle motion estimation
        -> Bubble, horizon, and cube rendering
```

The overlay remains visible across app switching, the launcher, browsers, media apps, and other supported surfaces after the user grants Android overlay permission.

## Requirements

- Android 8.0 or later (API 26+)
- Physical Android device with an accelerometer
- Gyroscope recommended for smoother orientation tracking
- Android overlay permission (`Display over other apps`)
- JDK 17 and Android Studio or Gradle for development

## Setup

Clone the repository and open it in Android Studio:

```bash
git clone https://github.com/prasoonkottarathil/motion-cue-android.git
cd motion-cue-android
```

If a Gradle wrapper is not present, generate one from Android Studio or use a local Gradle installation.

## Build And Test

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

Unit tests cover deterministic math and physics components such as quaternion rotation, gravity compensation, filtering, motion detection, and bubble settling behavior.

## Usage

1. Install and open Motion Cue.
2. Grant the `Display over other apps` permission when prompted.
3. Tap `Start overlay`.
4. Adjust visual style and Motion Sensitivity from the main screen.
5. Use the app during travel and verify overlay behavior on your device.

Some OEMs restrict overlays in secure apps, permission screens, banking apps, DRM content, or games. Physical-device testing is required before production distribution.

## Project Structure

```text
app/src/main/java/com/motionsync/app/
├── data/settings/     DataStore-backed settings
├── di/                Hilt dependency injection
├── domain/math/       Vector and quaternion primitives
├── domain/physics/    Bubble, horizon, and motion response models
├── domain/sensors/    Sensor acquisition, fusion, filtering, estimation
├── overlay/           Foreground overlay service and renderer
├── ui/                Compose screens, controls, and theme
├── MainActivity.kt    Navigation and permission flow
└── MainViewModel.kt   UI state, telemetry, and settings updates
```

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Testing and verification](docs/TESTING.md)

## Notes

Motion Cue provides visual motion references designed to support travel comfort. It is not a medical device and does not guarantee prevention or treatment of motion sickness.
