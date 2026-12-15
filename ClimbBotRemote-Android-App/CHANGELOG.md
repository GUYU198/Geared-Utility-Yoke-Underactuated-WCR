# Changelog

## 1.0.7 — 2026-12-14

### Fixed

- Removed the app-side safety-policy deadlock that silently converted user commands to `MODE_STOP` whenever telemetry reported `linkLost` or `estop`. The firmware safety chain remains the final authority, and the app's own latched STOP flow is retained.
- Serialized GATT operations after service discovery: enable the A102 notification descriptor first, then read A104, then read A103. This avoids rejected operations caused by issuing multiple reads and descriptor writes back-to-back.
- Added explicit failure reporting when the notification descriptor, A104 read, or A103 read is rejected by Android GATT.

### Added

- Live on-screen link diagnostics showing service/A101/notification/A104/A103 readiness, control-write attempts, GATT acceptance, busy count, callbacks, failures, last control frame, telemetry frame count, sequence gaps, CRC errors, and firmware `linkLost`/`estop` flags.
- Three regression tests for the safety policy: stale `linkLost` must not block RUN, firmware `estop` must not deadlock recovery, and low battery still limits speed.

## 1.0.6 — 2026-12-10

- Replaced the eight outer Chinese labels of the nine-grid control area with arrow symbols: `↖ ↑ ↗ / ↺ ↻ / ↙ ↓ ↘`.
- Reduced visual noise in the primary interaction zone while keeping the central STOP control and all control logic unchanged.

## 1.0.5 — 2026-12-10

- Replaced the four-sector circular controller with a 3×3 nine-grid control area.
- Top and bottom cells command forward and reverse; the four corner cells command travelling turns; the two horizontal cells command pivot turns; the centre cell is STOP.
- Updated direction geometry, command mapping, and unit tests.

## 1.0.4 — 2026-12-10

- Aligned the client with the ESP32-S3 firmware in `E:/firmware-s3`.
- Added A103 configuration read-back and a high-priority connection request.
- Added `CMD_SAVE_CONFIG`, INA219/ToF/camera/IMU status bits, and the firmware CRC test vectors.
- Changed the platform description from "four-wheel drive" to "dual-channel differential drive, four-wheel expansion reserved" to match the active firmware.

## 1.0.3 — 2026-12-01

- Added a strong confirmation dialog to the Clear Fault button.
- When connected, the dialog explains that the emergency-stop latch will be released; when not connected, a separate explicit prompt is shown.
- Dialog buttons also produce visual and haptic feedback, and the pressed-state contrast was corrected.

## 1.0.2 — 2026-12-01

- Corrected the emergency-stop latch behaviour after cross-checking the firmware weekly report: during a latch the app keeps sending `mode=2`, and only an explicit Clear Fault action sends `mode=0`.
- Made the Clear Fault button always tappable. A tap produces haptic feedback, temporarily changes the label to "Cleared ✓", updates the status line, and shows an explicit reason when Bluetooth is not connected.

## 1.0.1 — 2026-11-30

- Corrected the interface wording for the four-wheel vehicle and renamed the telemetry labels to left/right wheel groups.
- Added pressed-state whitening and haptic feedback to the Connect and Clear Fault buttons, and to the directional controller and STOP control.
- Established automatic version bumping and version logging for every build.

## 1.0.0 — 2026-11-30

- First release: four-sector central controller with a central STOP emergency button.
- BLE GATT client for the ESP32 controller, compatible with protocol v1.
- 20 Hz control frames, telemetry subscription, automatic stop on link loss, and an application watchdog.
- Low/medium/high speed levels, minimum permissions, and sandbox isolation.
- Prioritised Xiaomi 17 / HyperOS 4 / Android 17 compatibility with support down to Android 6.0.
