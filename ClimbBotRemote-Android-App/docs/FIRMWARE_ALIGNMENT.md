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

## 6. Connection Sequence

1. Scan with service UUID filter `A100`.
2. Connect and request high connection priority.
3. Discover services.
4. Read A104 device information.
5. Read A103 active configuration.
6. Enable A102 notifications and write CCCD `0x2902`.
7. Start the 20 Hz control loop.

## 7. Bench Mode Caveat

The firmware currently enables bench mode and disables encoder interrupts. In this state:

- wheel speed may remain `0.0 cm/s`;
- encoder-ready status remains off;
- stall detection is disabled;
- low-voltage protection may be bypassed if the battery divider is not connected.

These are firmware-side conditions, not app defects.
