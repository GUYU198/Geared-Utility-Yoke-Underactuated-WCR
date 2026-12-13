# Testing Record

## 1. Unit Tests

Run:

```bash
./gradlew test
```

Expected result: 24 tests passed.

| Test class | Tests | Scope |
|---|---:|---|
| `ProtocolTest` | 17 | CRC vectors, control frames, commands, telemetry flags, device info, config parsing |
| `DriveCommandTest` | 4 | Cardinal and diagonal mappings, stop and emergency-stop modes, clamping |
| `DpadGeometryTest` | 3 | Nine-grid cell mapping, boundary handling, out-of-grid handling |

The protocol suite includes the five CRC vectors from the ESP32-S3 firmware integration guide.

## 2. Build Verification

Run:

```bash
./gradlew assembleRelease
```

Verification commands:

```bash
aapt2 dump badging app-release.apk
apksigner verify --verbose app-release.apk
```

Expected manifest values:

| Field | Value |
|---|---|
| Package | `com.magbot.climb` |
| Version code | `7` |
| Version name | `1.0.6` |
| Minimum SDK | 23 |
| Target SDK | 37 |
| Compile SDK | 37 |

Expected signature result:

```text
Verifies
Verified using v1 scheme: true
Verified using v2 scheme: true
```

## 3. Permission Check

The manifest contains only Bluetooth-related permissions and legacy location permissions for older Android versions. It does not request INTERNET, external storage, contacts, or SMS permissions.

## 4. Hardware-in-the-Loop Status

No Android device or ESP32-S3 controller was connected during packaging. The following checks therefore remain for the integration session:

1. Scan for `MagBot-XXXX` and connect successfully.
2. Confirm A102 notifications arrive at approximately 20 Hz.
3. Confirm A104 reports protocol version `0x01` and firmware `0.2`.
4. Confirm A103 config read-back matches firmware defaults.
5. Verify `↑`, `↓`, diagonal, and pivot directions against actual wheel motion.
6. Verify STOP latch and the "Clear Fault" confirmation flow.
7. Verify link-timeout stopping by closing the app or moving out of range.
