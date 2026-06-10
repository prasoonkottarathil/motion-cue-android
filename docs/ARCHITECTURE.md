# Motion Cue Architecture

Motion Cue is a native Android app built with Kotlin, Jetpack Compose, MVVM, Coroutines/Flow, Hilt, DataStore, and a foreground overlay service.

## Processing Pipeline

```mermaid
flowchart TD
    sensors[Sensor Acquisition] --> fusion[Sensor Fusion]
    fusion --> orientation[Orientation Estimation]
    orientation --> gravity[Gravity Removal]
    gravity --> world[World Coordinate Transformation]
    world --> filter[Noise Filtering]
    filter --> vehicle[Vehicle Motion Estimation]
    vehicle --> physics[Spring Damper Bubble Physics]
    vehicle --> horizon[Dynamic Horizon]
    physics --> overlay[Overlay Rendering]
    horizon --> overlay
    vehicle --> visibility[Motion Based Visibility]
    visibility --> overlay
```

## Core Components

- `domain/math`: immutable `Vector3` and `Quaternion` primitives for rotations and coordinate transforms.
- `domain/sensors`: Android sensor acquisition, complementary quaternion fusion, gravity compensation, world-frame acceleration, filtering, and moving/stationary detection.
- `domain/physics`: calibrated motion response constants, spring-damper bubble particles, and dynamic horizon smoothing.
- `overlay`: foreground service, `WindowManager` overlay, service-owned Compose lifecycle, overlay rendering, and start/stop helpers.
- `data/settings`: DataStore-backed customization settings shared by the app UI and overlay service.
- `ui`: Compose settings screen, light/dark theme selection, color picker, and customization controls.

## Coordinate Assumptions

The sensor pipeline treats the orientation quaternion as device-to-world. Gyroscope deltas are integrated into the quaternion, then gravity measurements correct pitch/roll drift in the device frame. Linear acceleration is calculated as:

```text
linearDeviceAcceleration = accelerometer - gravity
worldLinearAcceleration = orientation.rotate(linearDeviceAcceleration)
```

Vehicle motion channels are derived from filtered world acceleration with an adaptive horizontal vehicle axis. The estimator keeps a smoothed forward axis and aligns new horizontal acceleration observations to it so acceleration and braking contribute to the same vehicle heading estimate:

```text
horizontal = Vector3(world.x, world.y, 0)
forward = dot(horizontal, forwardAxis)
lateral = dot(horizontal, rightAxis)
vertical = world.z
```

These channels feed the physics model rather than directly moving dots. Each bubble keeps its own position and velocity, with acceleration force, damping, spring return, and displacement clamps.

## Calibrated Motion Response

Motion sensitivity is the single user-facing gain. A value of `1.0` is the calibrated baseline:

```text
subtle motion = 0.05-0.2 m/s^2
normal vehicle motion = 0.2-1.5 m/s^2
strong inputs clamp around 3.0 m/s^2
```

Bubble force is normalized against normal vehicle acceleration and then passed through a near critically damped spring model. Horizon tilt and vertical shift use the same sensitivity value, but remain capped to subtle visual ranges so they do not obscure the foreground app.

Gravity and gyro data are sufficient for pitch/roll compensation and short-term yaw tracking. Absolute vehicle heading cannot be guaranteed without an external reference such as GPS, magnetometer, or explicit calibration, so the app uses an adaptive inertial heading estimator and requires real-device validation.

## Overlay Behavior

The overlay is a foreground service using `TYPE_APPLICATION_OVERLAY`. Its window is non-focusable and not touchable, so taps pass through to the app underneath. The overlay seeds visible bubbles, a horizon, and a motion cube immediately when started, then observes settings and sensor samples through `Flow` to update motion cues.

Android requires the user to grant `SYSTEM_ALERT_WINDOW` manually. Some OEMs additionally require battery or autostart exemptions; those are covered in the device checklist.
