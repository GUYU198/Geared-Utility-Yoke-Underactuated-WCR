# BLE Protocol v1

## 1. Transport

- Bluetooth Low Energy GATT.
- Service UUID: `0000A100-0000-1000-8000-00805F9B34FB`.
- Characteristic UUIDs use the standard 16-bit base with suffixes `A101`–`A105`.
- Default ATT MTU is 23 bytes; usable payload is 20 bytes.
- The largest frame in this protocol is 14 bytes, so no MTU negotiation or fragmentation is required.

## 2. UUIDs

| Name | Suffix | Property | Direction |
|---|---|---|---|
| Control | A101 | Write / Write without response | Phone → vehicle |
| Telemetry | A102 | Notify | Vehicle → phone |
| Configuration | A103 | Read / Write | Bidirectional |
| Device information | A104 | Read | Vehicle → phone |
| Command | A105 | Write | Phone → vehicle |

## 3. CRC8

```text
polynomial = 0x07
initial value = 0x00
final XOR = none
reflection = none
```

The firmware integration guide provides these vectors:

| Payload before CRC | Expected CRC |
|---|---:|
| `A5 00 01 32 00` | `A6` |
| `A5 01 00 00 00` | `08` |
| `A5 02 01 00 32` | `C7` |
| `A5 03 01 E2 00` | `26` |
| `A8 01` | `B7` |

## 4. Control Frame — 6 bytes

| Offset | Type | Meaning |
|---:|---|---|
| 0 | `uint8` | Header `0xA5` |
| 1 | `uint8` | Sequence, 0–255 |
| 2 | `uint8` | Mode: 0 stop, 1 run, 2 emergency stop |
| 3 | `int8` | Throttle, −100…100 |
| 4 | `int8` | Steer, −100…100 |
| 5 | `uint8` | CRC8 of bytes 0–4 |

The app writes this frame every 50 ms (20 Hz) with write-without-response.

## 5. Telemetry Frame — 14 bytes

| Offset | Type | Meaning |
|---:|---|---|
| 0 | `uint8` | Header `0x5A` |
| 1 | `uint8` | Sequence |
| 2–3 | `uint16` | Status flags, little-endian |
| 4–5 | `int16` | Left wheel rpm × 10 |
| 6–7 | `int16` | Right wheel rpm × 10 |
| 8–9 | `uint16` | Battery voltage in mV |
| 10 | `uint8` | Front distance in cm, 255 = invalid |
| 11 | `uint8` | Left distance in cm |
| 12 | `uint8` | Right distance in cm |
| 13 | `uint8` | CRC8 of bytes 0–12 |

### Status flags

| Bit | Meaning |
|---:|---|
| 0 | Running |
| 1 | Low battery |
| 2 | Stall |
| 3 | Communication timeout |
| 4 | Emergency stop latch |
| 5 | ToF ready |
| 6 | Camera ready |
| 7 | IMU ready |
| 8 | Encoder pulse detected |

## 6. Configuration Frame — 7 bytes

```text
0xA6 | maxRpm | accRpm | pwmCap% | kp×10 | ki×10 | CRC8
```

Firmware-accepted ranges:

| Field | Range |
|---|---|
| `maxRpm` | 5–37 |
| `accRpm` | 5–60 |
| `pwmCap` | 20–100 |
| `kp × 10` | 0–255 |
| `ki × 10` | 0–255 |

The app reads A103 once after connection. Writing configuration is implemented at the protocol level but not exposed in the UI.

## 7. Device Information Frame — 14 bytes

| Offset | Type | Meaning |
|---:|---|---|
| 0 | `uint8` | Header `0xA7` |
| 1 | `uint8` | Protocol version, currently `0x01` |
| 2 | `uint8` | Firmware major version |
| 3 | `uint8` | Firmware minor version |
| 4 | `uint8` | Wheel diameter in mm |
| 5 | `uint8` | Encoder pulses per motor-shaft revolution |
| 6–7 | `uint16` | Gear ratio |
| 8–9 | `uint16` | Single-phase pulses per output-shaft revolution |
| 10 | `uint8` | Maximum command rpm |
| 11 | `uint8` | PWM duty cap in percent |
| 12 | `uint8` | Sensor bitmap |
| 13 | `uint8` | CRC8 of bytes 0–12 |

The app uses the reported wheel diameter for speed conversion:

```text
speed_cm_per_s = rpm × π × wheel_diameter_mm / 60 / 10
```

## 8. Command Frame — 3 bytes

```text
0xA8 | command | CRC8
```

| Command | Value | Meaning |
|---|---:|---|
| Clear odometer | 1 | Reset travelled distance |
| Reset configuration | 2 | Restore firmware defaults |
| Self test | 3 | Rescan I2C sensors |
| Clear fault | 4 | Clear stall and emergency-stop latches |
| Save configuration | 5 | Reserved; firmware NVS write is TODO |
