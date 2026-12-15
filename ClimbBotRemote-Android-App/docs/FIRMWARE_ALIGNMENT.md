# Firmware Alignment Notes

## 1. Target Firmware

The app is aligned with the ESP32-S3 firmware package located in the project's firmware workspace. Relevant source files are:

```text
include/protocol.h
include/ble_link.h
include/drive.h
include/pin_config.h
include/sensors.h
src/main.cpp
src/ble_link.cpp
src/drive.cpp
src/sensors.cpp
docs/app-integration.md
docs/code-walkthrough.md
```

## 2. Board Change

The controller is ESP32-S3-DevKitC N16R8. This change affects firmware pin mapping and build configuration, but not the BLE protocol visible to the app. The Android client therefore remains compatible as long as the firmware keeps service `A100` and protocol version `0x01`.

## 3. Motor Channels

The current firmware exposes two PWM channels and two encoder channels. A second motor-driver group is reserved but not active. The app therefore describes the platform as:

> Dual-channel differential drive; four-wheel expansion reserved.

It does not claim four active motor channels.

The firmware pin map defines only one TB6612 interface (`PWMA/PWMB`, `AIN1/AIN2`, `BIN1/BIN2`, shared `STBY`). The drive layer uses two-element arrays for direction and PWM. If the two TB6612 boards have independent inputs, the second board is not driven by firmware and the firmware must be extended to four channels. If the two boards are wired in parallel per side, the two-channel code can drive four motors, but this must be verified on the physical harness.

## 4. Timing Model

| Cycle | Rate | Owner |
|---|---:|---|
| Motor control loop | 100 Hz (10 ms) | Firmware |
| BLE control frame | 20 Hz (50 ms) | App |
| Telemetry notification | 20 Hz (50 ms) | Firmware |

These rates are intentionally different. The firmware consumes the most recent command every 10 ms, so a 20 Hz phone link is sufficient.

## 5. Safety Chain Alignment

Firmware priority:

```text
low battery > emergency stop > link timeout > stall > active stop > run
```

App-side behaviour:

- Releasing a direction cell sends `MODE_STOP` immediately.
- STOP sends `MODE_ESTOP` and latches the UI state.
- While latched, direction input maps to `MODE_ESTOP`, not `MODE_STOP`.
- Only the confirmed "Clear Fault" action sends `MODE_STOP` followed by command `4`.
- A 2-second app watchdog provides a fallback stop if no fresh operator input arrives.

The app does not use firmware telemetry `linkLost` or `estop` as a gate that silently replaces a direction command with STOP. That behaviour caused a deadlock in v1.0.6: if `linkLost` was already set, the app refused to send a valid control frame that could clear it. Motion safety remains enforced by the firmware safety chain and the app's latched STOP flow.

## 6. Connection Sequence

1. Scan with service UUID filter `A100`.
2. Connect and request high connection priority.
3. Discover services.
4. Enable A102 notifications and write CCCD `0x2902`.
5. After the descriptor callback, read A104 device information.
6. After the A104 callback, read A103 active configuration.
7. Start the 20 Hz control loop and update the diagnostic panel.

Only one GATT operation is outstanding at a time; the read and descriptor callbacks are serialized.

## 7. Bench Mode Caveat

The firmware currently enables bench mode and disables encoder interrupts. In this state:

- wheel speed may remain `0.0 cm/s`;
- encoder-ready status remains off;
- stall detection is disabled;
- low-voltage protection may be bypassed if the battery divider is not connected.

These are firmware-side conditions, not app defects.
