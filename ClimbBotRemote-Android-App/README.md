# ClimbBot Remote — Android Application

This directory contains the native Android remote-control application for the Track-B magnetic wall-climbing vehicle. The app connects to an ESP32-S3 controller over Bluetooth Low Energy and converts operator input into the project's protocol-v1 control frames.

## Statement

This folder is an individual working package prepared for GitHub upload. It records the current implementation of the Android client, its interface contract with the firmware, and the design reasoning behind the control interface. It is not the official publication medium of the project team. Validated material may be transferred to the team master repository through the project's formal procedure.

## Project Context

- **Institution:** Shenzhen Polytechnic University (SZPU)
- **Individual workspace:** [Geared-Utility-Yoke-Underactuated-WCR](https://github.com/GUYU198/Geared-Utility-Yoke-Underactuated-WCR)
- **Project team master repository:** [Track-B-Magnetic-wall-Climber](https://github.com/wanlin050/Track-B-Magnetic-wall-Climber)
- **Firmware target:** ESP32-S3-DevKitC N16R8
- **Author tag:** GUYU

## Current Release

| Item | Value |
|---|---|
| Version | 1.0.7 |
| Version code | 8 |
| Minimum Android version | 6.0 (API 23) |
| Target Android version | Android 17 (API 37) |
| Language | Java 17 |
| Build system | Gradle 9.9.3 + Android Gradle Plugin 9.5.3 |
| BLE version | BLE 4.2 base capability set |

## Features

- Native Android BLE GATT client for service `A100` and characteristics `A101`–`A105`.
- 6-byte control frame with CRC8, sent at 20 Hz using write-without-response.
- 14-byte telemetry frame and 14-byte device-information frame.
- A103 configuration read-back at connection time, serialized after A104 using GATT callbacks.
- On-screen link diagnostics covering GATT discovery, notification subscription, A104/A103 reads, control-write acceptance/busy/callbacks, last control frame, telemetry counters, and firmware `linkLost`/`estop` flags.
- Nine-grid directional control with arrow symbols:
  - `↑ / ↓` for forward and reverse;
  - `↖ / ↗ / ↙ / ↘` for travelling turns;
  - `↺ / ↻` for pivot turns;
  - `STOP` for latched emergency stop.
- Central STOP button with explicit confirmation dialog.
- Haptic and visual feedback on every interactive control.
- Minimum-permission design: no INTERNET, storage, WebView, or exported components other than the launcher activity.
- Layered architecture with protocol, transport, control, and UI separation.

## Architecture

| Layer | Package | Responsibility |
|---|---|---|
| Protocol | `com.magbot.climb.protocol` | Frame packing, CRC8, parsing, compatibility checks |
| Transport | `com.magbot.climb.ble` | BLE scanning, GATT lifecycle, 20 Hz control loop, notifications |
| Control | `com.magbot.climb.control` | Direction model, command mapping, safety policy, transport abstraction |
| UI | `com.magbot.climb.ui` | Nine-grid control rendering and touch handling |
| Application | `com.magbot.climb.MainActivity` | Screen assembly, state display, user interaction |

The phone sends only throttle and steering intent. Differential mixing is performed by the firmware, so the app does not need to know wheelbase, gear ratio, or motor count.

## Repository Layout

```text
ClimbBotRemote-Android-App/
├── README.md
├── CHANGELOG.md
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── .gitignore
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── java/com/magbot/climb/
│       │   └── res/
│       └── test/java/com/magbot/climb/
├── docs/
│   ├── UI_DESIGN.md
│   ├── PROTOCOL.md
│   ├── FIRMWARE_ALIGNMENT.md
│   ├── DIAGNOSTICS.md
│   └── TESTING.md
├── gradle/wrapper/
└── scripts/
    └── bump_version.py
```

## Firmware Interface

The BLE service and characteristics follow the ESP32-S3 firmware:

| Characteristic | UUID suffix | Property | Payload |
|---|---|---|---|
| Control | A101 | Write / Write without response | 6 bytes |
| Telemetry | A102 | Notify | 14 bytes |
| Configuration | A103 | Read / Write | 7 bytes |
| Device information | A104 | Read | 14 bytes |
| Command | A105 | Write | 3 bytes |

CRC8 uses polynomial `0x07`, initial value `0x00`, no final XOR, and no reflection. Multi-byte fields are little-endian. Full details are in [`docs/PROTOCOL.md`](docs/PROTOCOL.md).

## Build

```bash
./gradlew test
./gradlew assembleRelease
```

On Windows:

```bat
gradlew.bat test
gradlew.bat assembleRelease
```

The release build is intentionally unsigned. Before distribution, sign the generated APK with your own keystore. No keystore or password is included in this package.

## Versioning and Update Log

The full update history is maintained in [`CHANGELOG.md`](CHANGELOG.md), from the first release through the current version.

Run the helper script to increment `versionCode`, bump the patch component of `versionName`, and prepend a new entry to `CHANGELOG.md`:

```bash
python scripts/bump_version.py "Describe this change"
```

## Language Note

All repository documentation and newly added notes are written in English. The shipped application intentionally keeps Simplified Chinese as its default runtime UI language for the competition team; an English resource value is provided under `res/values-en/` for the application label.

## Limitations

- Hardware-in-the-loop testing with the ESP32-S3 controller was not performed in this workspace.
- The current firmware exposes two motor channels; the firmware still lacks independent GPIO mapping for a second TB6612 bridge. Confirm whether the two drivers are wired in parallel before assuming four-motor capability.
- The firmware bench-mode settings (`BENCH_MODE=1`, `ENC_INT_ENABLE=0`) keep rpm at zero, so the telemetry running bit may remain off even when motors turn open-loop.
- Configuration writing is implemented at the protocol level but not exposed in the UI.
- `CMD_SAVE_CONFIG` is defined by the firmware protocol but remains a TODO on the firmware side.

## Diagnostics

The v1.0.7 app displays a live diagnostic panel after connection. See [`docs/DIAGNOSTICS.md`](docs/DIAGNOSTICS.md) for field definitions and the fault-isolation table.

## Date

12/15/2026
