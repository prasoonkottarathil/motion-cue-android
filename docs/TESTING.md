# Testing And Verification

This project includes JVM tests for deterministic math and physics, but overlay persistence and real vehicle motion must be verified on physical Android devices.

## Automated Checks

Run these after Gradle is available:

```powershell
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Covered by unit tests:

- Quaternion rotation and normalization.
- Gravity removal for stationary sensor input.
- Low-pass filtering response.
- Moving/stationary hysteresis.
- Spring-damper bubble displacement clamping and settling.

## Physical Device Checklist

Use at least two real Android devices, ideally one stock Android device and one OEM-skinned device.

### Permissions And Service

- Install the debug APK.
- Open the app and grant overlay permission.
- Start the overlay.
- Confirm bubbles, the horizon, and the motion cube appear immediately after tapping Start Overlay.
- Confirm the foreground notification remains visible.
- Lock/unlock the phone and confirm the service either remains active or resumes correctly according to OEM policy.

### Overlay Persistence

With the overlay enabled, confirm the dots/horizon remain visible and touch-through in:

- Android launcher/home screen.
- Recent apps / multitasking view.
- Browser.
- Social media app.
- Video player.
- E-book reader.
- Maps/navigation app.
- A game or full-screen app.

Record OEM-specific failures. Some devices suppress overlays over secure surfaces, permission dialogs, banking apps, or DRM-protected content; those restrictions are platform/vendor behavior.

### Sensor Accuracy

- Place the phone flat and stationary. The overlay should remain visible but show no large sustained displacement.
- Rotate the phone slowly while stationary. Dots should not show large sustained displacement because gravity is compensated.
- In a vehicle, hold the phone in portrait, landscape, tilted, and flat orientations. Acceleration/braking/turning cues should remain directionally consistent.
- During braking, forward/backward dot displacement should be smooth and inertial.
- During turns, lateral dot displacement should be visible near the screen edges.
- After motion stops, bubbles should settle naturally instead of snapping.
- Change Motion Sensitivity above and below the default `1.0` baseline and confirm response stays gradual.

### Dynamic Horizon

- During lateral turns, the horizon should tilt subtly and return smoothly.
- During acceleration/braking, the horizon should shift slightly.
- The line should remain low opacity and not obscure content.

### Customization And Themes

- Switch light, dark, and system theme modes.
- Change bubble color, horizon color, bubble size, count, opacity, motion sensitivity, thickness, and transparency.
- Stop and restart the overlay. Confirm settings persist.
- Force close and reopen the app. Confirm settings persist.

### Performance And Battery

- Run the overlay for 30 minutes with the screen on.
- Check for stutter in the foreground app.
- Verify the phone does not become unusually warm.
- Inspect Android battery usage after a longer trip.
- If battery use is too high, lower sensor sampling or reduce bubble count.

## Known Verification Limits

The IDE environment cannot prove cross-app overlay behavior, OEM restrictions, real vehicle acceleration quality, or battery impact. Those items must pass on physical devices before release.
