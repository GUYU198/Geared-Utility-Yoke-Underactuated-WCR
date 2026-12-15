# Testing Record

## 1. Unit Tests

Run:

```bash
./gradlew test
```

Expected result: 27 tests passed.

| Test class | Tests | Scope |
|---|---:|---|
| `ProtocolTest` | 17 | CRC vectors, control frames, commands, telemetry flags, device info, config parsing |
| `DriveCommandTest` | 4 | Cardinal and diagonal mappings, stop and emergency-stop modes, clamping |
| `DpadGeometryTest` | 3 | Nine-grid cell mapping, boundary handling, out-of-grid handling |
| `SafetyPolicyTest` | 3 | Stale `linkLost` does not block RUN, firmware `estop` does not deadlock recovery, low battery still limits speed |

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
| Version code | `8` |
| Version name | `1.0.7` |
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
5. Confirm the diagnostic panel reports Service, A101, Notify, A104, and A103 as ready.
6. Press a direction and confirm the last control frame shows `mode=1` with a non-zero throttle or steering value.
7. Verify `↑`, `↓`, diagonal, and pivot directions against actual wheel motion.
8. Verify STOP latch and the "Clear Fault" confirmation flow.
9. Verify link-timeout stopping by closing the app or moving out of range.
10. If telemetry arrives but `linkLost` stays set, check A101 write acceptance and firmware CRC/length parsing.
11. If `linkLost=0` but no motor moves, measure GPIO6 STBY and PWM outputs and check the second TB6612 wiring.
