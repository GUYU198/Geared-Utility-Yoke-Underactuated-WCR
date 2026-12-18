# Fourth Weekly Report — Main Body

**Reporting period:** Week 4 (10–16 December 2026)
**Prepared by:** GUYU
**Technical scope:** Part II — chassis and motor-bracket design and bonding, magnetic-wheel assembly and surface-adhesion test, full-vehicle assembly and bench-level Bluetooth connectivity test, and application optimisation and defect repair through version 1.0.7
**Companion material:** `Appendix - Illustrations/` (5 figures taken from the Week-4 presentation)
**Version:** v1.0, issued 16 December 2026

> **Note on illustrations and language.** Every figure in this report is taken from the Week-4 presentation. Chinese lettering that appears inside the images belongs to the original source material and is preserved without modification. Because the target repository uses English as its working language, a concise English annotation is supplied immediately beneath each figure so that the source content is accessible to an English-speaking reader. Except for the unmodified screenshot and photograph content, all text in this document is written in English.

---

## 1. Executive Summary

Week 4 converted the parts and models of Week 3 into an integrated bench vehicle. The chassis and motor brackets were designed and bonded, the magnetic wheels were completed with their rubber running layer and checked for adhesion on steel, the vehicle was assembled with its electronics, the phone-to-vehicle Bluetooth link was exercised on the bench, and the Android application was advanced to v1.0.7 with a control deadlock removed. The principal outcomes are as follows.

1. The chassis and motor brackets were designed and bonded. The brackets are ribbed wedge sections with screw bosses; the chassis plate carries the drive units, the electronics, and the wiring in one assembly.
2. The printed geometry was topology-optimised in consideration of the interlayer anisotropy of the printed material. The source states a theoretical structural strength of **140%–240%** of the strength of the as-deposited-direction baseline configuration. This is a modelling-stage estimate and has not been verified by mechanical test.
3. The current chassis was found to be too compact: not all electronic components fit within its envelope during assembly. The decision recorded for Week 5 is to move to a larger chassis rather than to continue packing the present one.
4. The magnetic-wheel configuration was frozen: **fourteen N42 blocks per wheel**, arranged in a single circumferential row, covered by a **0.5 mm rubber anti-slip layer**. This count is consistent with the fourteen-pocket hub layout recorded in Week 3.
5. A finished magnetic wheel was tested for adhesion on a metal surface. The wheel holds on the surface and the check is recorded as a qualitative pass with a photograph. **No pull-off force value was measured or reported**, so no numerical adhesion claim is made in this document.
6. The full vehicle was assembled with the mechanical structure and the electrical structure integrated. The bench harness uses breadboards, DuPont jumpers, ribbon cables, and a multi-cell battery pack; the drive modules are the ESP32-S3 controller and dual-channel TB6612 driver boards.
7. Motor forward and reverse rotation were checked during integration. The check confirms that both drive directions operate; it is a functional rotation check, not a torque or speed measurement.
8. A Bluetooth Low Energy connectivity check was carried out between the phone remote-control application and the assembled vehicle on the bench. The application screen shows the nine-grid arrow control with the red STOP button in the centre. The check is recorded as a bench-level connectivity observation; no latency, packet-loss, or range figure was recorded.
9. The application defect that had made the vehicle appear connected but unresponsive was diagnosed and removed in **v1.0.7** (version code 8, 14 December 2026). The app-side gate that converted a direction command into STOP whenever telemetry reported `linkLost` or `estop` was deleted; motion safety remains with the firmware safety chain and the app's own latched STOP flow.
10. A link-diagnostics panel was added, separating the link into eight observable stages (service discovery, A101 discovery, A102 notification subscription, A104 read, A103 read, control-write acceptance, telemetry arrival, firmware `linkLost`/`estop` state), so that a fault can be located to a specific layer rather than inferred from a "connected" label.
11. GATT operations during connection were serialised (notification descriptor, then A104, then A103) and failures are now reported explicitly. The control surface was changed from the earlier four-sector pad to a **3 × 3 nine-grid** with arrow symbols; diagonal cells command travelling turns at a 70% steering ratio so that both wheel outputs keep the same sign.
12. Verification: **27 JVM unit tests pass** (Protocol 17, DriveCommand 4, DpadGeometry 3, SafetyPolicy 3), and the release build passed APK Signature Scheme v1 and v2 verification. **All 27 tests are host-side JVM unit tests; they do not include real-device Bluetooth interoperability testing.** The on-vehicle Bluetooth check in item 8 was performed separately at bench level and is not covered by those tests.

---

## 2. Work Programme and Deliverables of Week 4

The week was organised as five work packages running from mechanical completion to application release.

| No. | Work package | Principal output | Status |
|---|---|---|---|
| 2.1 | Chassis structure design and assembly | Ribbed motor brackets and chassis, designed, topology-optimised, printed and bonded | Completed; chassis envelope found too small |
| 2.2 | Magnetic-wheel assembly | Finished wheel with 14 N42 blocks and 0.5 mm rubber layer; adhesion check on steel | Completed; qualitative check only |
| 2.3 | Full-vehicle assembly and Bluetooth connectivity test | Integrated mechanical and electrical assembly; motor direction check; phone-to-vehicle BLE check | Completed at bench level |
| 2.4 | Application optimisation and defect repair (v1.0.7) | Deadlock removed, diagnostics added, GATT serialisation, nine-grid control, 27 unit tests | Released, version code 8 |
| 2.5 | Next-week plan | Larger chassis, soldered perfboard harness, steering-logic tuning, additional sensors | Planned |

---

## 3. Chassis Structure Design and Assembly

### 3.1 Design and bonding of the chassis and motor brackets

The chassis is a printed plate-and-box structure that locates the drive units at its sides and carries the electronics and battery on its upper surface. The motor brackets are separate printed parts, bonded to the chassis after printing. Each bracket is a wedge with a ribbed web, a flat mounting face drilled for screws, and a base flange that provides the bond area to the chassis.

![Figure 1. Printed chassis with bonded ribbed motor brackets.](<Appendix - Illustrations/Fig_01_Printed_Chassis_With_Bonded_Motor_Brackets.png>)

**Figure 1.** Printed chassis with bonded ribbed motor brackets. *(Source: Week-4 presentation, section 2.1, chassis structure design and assembly; cropped. Photograph timestamped 11 December 2026, 21:19.)*

> **English annotation of the source image:** The photograph shows the printed chassis held in one hand in front of a laptop screen that displays a CAD model of a wheel and drive-unit assembly. The chassis is a flat printed plate with several wedge-shaped brackets around its edges. Each bracket carries a set of parallel ribs on its inclined face, a flat face with four screw holes, and a base flange. The print shows a uniform matte surface typical of a filament-printed part.

Three features of this design are deliberate.

1. **Separate brackets, bonded afterwards.** Printing the brackets as separate parts allows each one to be printed flat, which keeps its ribs in the plane of the print bed, and it allows the bracket orientation to be adjusted after printing to suit the motor axis. The bond line then carries the bracket reaction into the chassis plate.
2. **Ribbed wedge section.** The motor reaction acts at the shaft height, above the chassis plate. The wedge raises the bracket material to that height while the ribs carry the bending load in compression and shear rather than in a thin solid web.
3. **Screw bosses on the mounting face.** The four holes per bracket face allow the motor clamp to be bolted rather than glued, so a drive unit can be removed for service without breaking the bonded bracket.

The bond between bracket and chassis is the one joint in this chain whose strength is not defined by the print orientation. It depends on surface preparation, adhesive selection, and bond-line thickness, and it should be treated as the first candidate for a mechanical check before sustained vertical-wall operation.

### 3.2 Interlayer anisotropy and topology optimisation

The source records that the modelled structure was topology-optimised according to the interlayer anisotropy of the printed material, and that the resulting theoretical structural strength reaches **140%–240%** of the strength of a structure loaded along the deposition direction.

The reasoning behind the optimisation is as follows. A filament-printed part is not isotropic: the bond between successive layers is weaker than the material within a layer. A design that treats the part as a homogeneous solid therefore places material where the stress is low and may orient load paths across layer boundaries where they are weak. Topology optimisation removes material from low-stress regions and reshapes the load paths so that the bending and shear demand falls along the stronger in-plane direction, with ribs and flanges carrying the load.

| Item | Recorded value | Basis | Status |
|---|---|---|---|
| Strength of optimised structure | 140%–240% of as-deposited-direction baseline | Theoretical structural calculation on the optimised model | Estimate; not verified by mechanical test |
| Loading direction of baseline | As-deposited (layer-stacked) direction | Source statement | Definition should be confirmed in the model documentation |
| Test evidence | None | — | Coupon or bracket test outstanding |

The range 140%–240% is wide, which is itself informative: the gain depends strongly on how the load path is aligned relative to the layers and on the built part's actual infill and layer parameters. The number is therefore cited as a design-stage estimate and a motivation for the rib layout, not as a measured property of the printed chassis. A three-point bend check on a printed coupon, or a load test on a spare bracket, would settle the range quickly.

### 3.3 Compactness limit of the current chassis

Assembly exposed a limitation that is geometric rather than structural: the printed chassis is too small to accommodate all of the electronic components. The boards, the battery pack, and the wiring that were fitted during the bench build occupy more volume than the chassis envelope allows once everything is connected.

This has two consequences. First, the present chassis remains suitable for the bench assembly and the connectivity work, but it is not the basis for a carried vehicle. Second, the recorded Week-5 decision is to change to a larger chassis, which addresses the packing problem directly rather than by removing components. The topology-optimised bracket design remains usable on the larger plate; it is the plate envelope, not the bracket concept, that changes.

---

## 4. Magnetic-Wheel Assembly

### 4.1 Final configuration

The magnetic wheel was completed to its running configuration. Each wheel carries **fourteen N42 permanent-magnet blocks** around its circumference in a single row, and the outer running surface is covered by a **0.5 mm rubber anti-slip layer**.

![Figure 2. Finished magnetic wheel with rubber anti-slip layer.](<Appendix - Illustrations/Fig_02_Finished_Magnetic_Wheel.png>)

**Figure 2.** Finished magnetic wheel with rubber anti-slip layer. *(Source: Week-4 presentation, section 2.2, magnetic-wheel assembly; cropped.)*

> **English annotation of the source image:** The photograph shows a finished wheel standing on a desk. The outer surface is a black rubber layer with a knurled diamond tread, wrapped around the full circumference. Inside the rubber, the printed hub face is visible with a central D-shaped opening. Around the hub rim, the edges of the magnet pockets and the thin retaining features appear as a repeating pattern under the rubber lip.

![Figure 3. Finished magnetic wheel, top view.](<Appendix - Illustrations/Fig_03_Finished_Magnetic_Wheel_Top_View.png>)

**Figure 3.** Finished magnetic wheel, top view. *(Source: Week-4 presentation, section 2.2, magnetic-wheel assembly; cropped.)*

> **English annotation of the source image:** The top view shows the printed hub face with the keyed shaft opening at its centre and the regular infill texture of the printed surface. Around the rim, between the hub face and the rubber tread, the magnet positions are visible as evenly spaced segments around the circumference.

Three points complete the configuration record.

1. **Count.** Fourteen blocks per wheel is the figure recorded for this build, and it matches the fourteen-pocket layout of the hub model documented in Week 3. An earlier working count quoted twelve positions; that figure was a miscount and is superseded — the physical wheel and the current model both carry fourteen.
2. **Rubber layer.** The 0.5 mm rubber layer is the tyre. Its function is to raise the friction coefficient against the steel surface and to protect the magnet faces from direct abrasive contact; it also slightly increases the working air gap, which the magnetic design must tolerate. The tread pattern visible in Figure 2 is the texture of the applied rubber.
3. **Interface.** The hub retains the printed pocket ring and the keyed shaft opening recorded previously; the assembly stage added the rubber running layer and completed the wheel.

### 4.2 Surface-adhesion check

With the wheel completed, its adhesion to a metal surface was checked. The wheel holds on the steel surface under its own magnetic attraction, and the source records this as a photograph-based check of the finished wheel on the metal surface.

Two limitations are stated explicitly.

1. **No force value.** No pull-off force, no air-gap value, and no per-wheel load was measured with an instrument during this check. The observation is qualitative: the wheel adheres. It cannot be compared numerically with the Week-1 theoretical curves or with the Week-2 per-wheel targets.
2. **No test matrix.** The check was not repeated at several air gaps, nor on a vertical or overhead surface, nor with the wheel loaded by vehicle weight and motor torque. It is a first confirmation that the assembled magnet ring and yoke produce a working adhesion, not a validation of the design envelope.

A load-cell pull test at controlled shim gaps, on one wheel, is the natural next measurement, and it is the only way the adhesion claim can move from qualitative to quantitative.

### 4.3 Observations on the finished wheel

From the photographs, three items are worth recording before the wheels go into service.

1. **Rubber-to-hub joint.** The rubber layer wraps over the rim edge. Whether it is bonded or stretched over the hub is not stated in the source, but the joint at the rim is the place where a tread can peel under tangential drive load. Inspecting this joint after the first runs is recommended.
2. **Magnet retention under the rubber.** The rubber layer covers the magnet row, so the retaining tabs and the magnet edges are no longer directly visible. A magnet that shifts under load would show as a local bulge or uneven tread wear; periodic inspection of tread uniformity is therefore also an inspection of magnet retention.
3. **Air-gap sensitivity.** Because adhesion falls steeply with increasing gap, the 0.5 mm rubber thickness is a direct addition to the working gap. Its friction benefit and its magnetic penalty should be assessed together, ideally on the same pull test with and without the rubber layer.

---

## 5. Full-Vehicle Assembly and Bluetooth Connectivity Test

### 5.1 Integrated mechanical and electrical assembly

The vehicle was assembled with the mechanical structure and the electrical structure integrated at bench level. The drive chain consists of two geared DC motors with the finished wheels fitted, driven through TB6612 dual-channel driver boards from an ESP32-S3 controller, with a battery pack supplying the drive rail.

![Figure 4. Assembled vehicle on the bench during integration.](<Appendix - Illustrations/Fig_04_Assembled_Vehicle_On_Bench.png>)

**Figure 4.** Assembled vehicle on the bench during integration. *(Source: Week-4 presentation, section 2.3, full-vehicle assembly; cropped. Photograph timestamped 14 December 2026, 21:09.)*

> **English annotation of the source image:** The photograph shows the vehicle on a workbench. A white printed chassis box carries two geared motors on one side, each fitted with a wheel that has a knurled rubber tread. A flat ribbon cable runs from the motor pair to the electronics. The electronics are laid out on a breadboard beside the chassis, with an ESP32-S3 board and a TB6612 driver module connected by DuPont jumpers. A wrapped battery pack with printed cell markings lies in front. Insulation tape, pliers, and hand tools are on the bench around the vehicle.

The photograph also documents the harness state honestly: the electrical build is a breadboard prototype with plug-in jumpers and ribbon cable, not a soldered harness. That is adequate for bench commissioning and for isolating wiring errors, but it is not vibration-resistant, and the Week-5 plan replaces it with a soldered perfboard.

### 5.2 Motor direction check

Forward and reverse rotation of the motors were checked as part of the integration. The purpose of this check is to confirm that the wiring polarity, the driver channel assignment, and the direction convention in the control mapping agree: a single reversed motor pair would make a forward command produce a pivot turn instead of straight travel. The check confirms that both directions operate as commanded. It is a functional check at bench level; no current, speed, or torque value was recorded with it.

### 5.3 Phone-to-vehicle Bluetooth connectivity check

The application running on a phone was connected to the assembled vehicle over Bluetooth Low Energy and exercised on the bench.

![Figure 5. Phone application driving the bench harness.](<Appendix - Illustrations/Fig_05_App_Control_And_Bench_Harness.png>)

**Figure 5.** Phone application driving the bench harness. *(Source: Week-4 presentation, section 2.3, Bluetooth connectivity test; cropped.)*

> **English annotation of the source image:** The photograph shows a phone held in one hand above a workbench, with its screen showing the remote-control application in a dark theme. The control area is a nine-cell grid of arrow symbols around a central red STOP button. Status text and diagnostics run along the top and bottom of the screen. Below the phone, a breadboard carries an ESP32-S3 board and a motor driver board with indicator LEDs lit, and DuPont jumpers run to two geared motors carrying wheels. A hand holds one wheel assembly at the left of the frame.

What this check establishes: the phone discovers and connects to the controller, the application's control surface operates, and the drive path responds at bench level. What it does not establish, and what is therefore not claimed:

1. That the 27 JVM unit tests cover this link — they do not; they are host-side tests of frame construction, parsing, mapping, geometry, and safety policy.
2. That the link has been characterised for latency, packet loss, range, or reconnection time — no such figures were recorded.
3. That the safety chain (link-timeout stop, STOP latch, clear-fault flow) has been verified against the physical vehicle under fault injection. The unit tests cover the policy logic; the physical fault-injection test remains on the hardware-in-the-loop checklist.

---

## 6. Application Optimisation and Defect Repair — v1.0.7

### 6.1 Release sequence leading to v1.0.7

Work on the Android client continued from the baseline described in Week 2 through four releases during this period.

| Version | Date | Change |
|---|---|---|
| v1.0.4 | 10 Dec 2026 | Aligned with the ESP32-S3 firmware; platform description corrected to dual-channel differential drive with four-wheel expansion reserved; added A103 configuration read-back and connection-priority request; added `CMD_SAVE_CONFIG`, sensor status bits, and firmware CRC test vectors |
| v1.0.5 | 10 Dec 2026 | Replaced the four-sector circular control with a 3 × 3 nine-grid control area |
| v1.0.6 | 10 Dec 2026 | Replaced the eight outer Chinese text labels with arrow symbols |
| v1.0.7 | 14 Dec 2026 | Removed the app-side safety-policy deadlock; serialised GATT operations after service discovery; added explicit failure reporting; added live link diagnostics; added three safety-policy regression tests |

The version code at v1.0.7 is 8. One correction of wording is also recorded in v1.0.4: the platform is described as dual-channel differential drive with four-wheel expansion reserved, matching the firmware's active channel count, instead of claiming four active motor channels.

### 6.2 The control deadlock: symptom, mechanism, and fix

**Symptom.** The phone showed a connected Bluetooth link, telemetry could arrive, but pressing a direction did not move the vehicle.

**Mechanism.** The v1.0.6 safety policy in the app rejected a RUN command whenever the last telemetry frame reported `linkLost = 1` or `estop = 1`, and the link layer then replaced the rejected command with a STOP command. If the A101 control path was not actually delivering frames to the firmware, the firmware's own `linkLost` flag could never clear. The two conditions reinforced each other: no valid control frame could be sent while `linkLost` was set, and `linkLost` could not be cleared while no valid control frame arrived. Every direction press became a STOP.

**Fix in v1.0.7.** The app-side gate was removed. The app now sends the direction command generated from the control surface and leaves motion safety to the firmware safety chain and to the app's own latched STOP flow. This is the correct division of authority: the firmware owns the priority order low battery > emergency stop > link timeout > stall > active stop > run, and the app must not add a second, contradictory gate on top of it.

**Regression cover.** Three tests were added in the `SafetyPolicyTest` class:

| Test | Property verified |
|---|---|
| `staleLinkLostMustNotSilentlyBlockRun` | A stale `linkLost = 1` must not silently suppress a RUN command |
| `firmwareEstopFlagMustNotDeadlockRecovery` | A firmware `estop = 1` flag must not create a recovery deadlock |
| `lowBatteryStillLimitsSpeed` | A low-battery condition still limits the commanded speed to 40 |

An additional integration-level observation is preserved for the user: if telemetry keeps arriving while `linkLost` stays set, the control-write counters and the GATT acceptance count in the diagnostics panel will show whether the frames are leaving the phone and whether the peripheral accepted them.

### 6.3 Link diagnostics

A "connected" indication only proves that the GATT link exists. It does not prove that notifications are enabled, that control writes are accepted, or that the firmware safety chain permits motion. The v1.0.7 app therefore displays a diagnostic panel that separates the link into observable stages.

| Stage shown | What a missing stage means |
|---|---|
| Service (A100) | The firmware GATT service was not discovered |
| A101 | The control characteristic is missing or was not discovered |
| Notify (A102) | The telemetry notification descriptor was not enabled |
| A104 | The device-information read did not complete |
| A103 | The configuration read did not complete |
| Telemetry counters | Frames received, age of last frame, sequence gaps, CRC-rejected frames |
| Control-write counters | Write attempts, GATT-accepted writes, busy rejections, callbacks, failures |
| Last frame | Mode, throttle, and steering of the most recent command the app generated |
| Firmware flags | `linkLost` and `estop` as reported by the vehicle |

In a healthy state, within about two seconds of connection all five readiness marks are set, telemetry counts upward at about 20 frames per second, a direction press increases the control-write counter and shows `mode=1` with a non-zero throttle or steering value, and a release shows `mode=0`. If telemetry is present but `linkLost` remains set, the counter row shows where the control path stops: an increasing write-attempt count with zero GATT acceptances points to the Android GATT queue, while accepted writes with a persistent `linkLost` point to the firmware parser or safety chain.

### 6.4 GATT operation serialisation and configuration read-back

Two connection-sequence changes were made in v1.0.7. First, GATT operations after service discovery are serialised: the A102 notification descriptor is enabled first, then A104 is read, then A103 is read, with each step issued after the previous callback rather than back-to-back. This avoids rejections that occurred when multiple reads and descriptor writes were issued consecutively. Second, a rejection at any of those steps is now reported explicitly in the diagnostics panel instead of being silently ignored.

The configuration read-back is a seven-byte frame from A103; its fields are unpacked and can be round-tripped by the protocol layer. It gives the app the vehicle's active parameters rather than the defaults compiled into the application.

### 6.5 Nine-grid control surface and command mapping

The control surface changed from the earlier four-sector pad to a nine-cell grid. Each cell maps to a direction intent; the firmware performs the differential mixing, so the app still sends only throttle and steering.

| Cell | Direction | Throttle | Steering | Motion |
|---|---|---:|---:|---|
| Top | Forward | +speed | 0 | Straight ahead |
| Bottom | Reverse | −speed | 0 | Straight back |
| Top-left | Forward-left | +speed | −0.7 × speed | Travelling turn |
| Top-right | Forward-right | +speed | +0.7 × speed | Travelling turn |
| Bottom-left | Reverse-left | −speed | −0.7 × speed | Travelling turn |
| Bottom-right | Reverse-right | −speed | +0.7 × speed | Travelling turn |
| Middle-left | Pivot left | 0 | −speed | Pivot turn |
| Middle-right | Pivot right | 0 | +speed | Pivot turn |
| Centre | Reserved for STOP | — | — | Emergency stop latch |

The diagonal cells use a 70% steering ratio so that both wheel outputs keep the same sign, which preserves forward or reverse travel through the turn instead of degenerating into a pivot. Outside-lattice or boundary touch positions resolve to no direction, so a finger sliding off the grid produces a release rather than a spurious command. The eight outer cells are labelled with arrow symbols (`↖ ↑ ↗ / ↺ ↻ / ↙ ↓ ↘`) to reduce text density in the thumb zone. The central STOP button keeps the latched emergency-stop behaviour with a confirmation step for clearing the fault.

### 6.6 Verification and coverage limits

**Unit tests.** The v1.0.7 build passes 27 JVM unit tests. The suite grew from the 20 tests reported at the Week-2 release: Protocol tests increased from 13 to 17, DriveCommand tests from 3 to 4, the geometry class went from 4 tests to 3 as the four-sector geometry was replaced by the nine-grid geometry, and the new SafetyPolicy class contributes 3 tests.

| Test class | Tests | Scope |
|---|---:|---|
| `ProtocolTest` | 17 | CRC8 polynomial and firmware vectors, control frames (stop, forward, reverse, e-stop, clear-fault, save-config), config pack/unpack, telemetry parsing and rejection, A104 device info, wheel-diameter-based conversion, sensor bits |
| `DriveCommandTest` | 4 | Cardinal and diagonal mapping, travelling-turn semantics, stop versus e-stop modes, speed clamping to ±100 |
| `DpadGeometryTest` | 3 | Nine-cell mapping, in-cell resolution, out-of-grid return |
| `SafetyPolicyTest` | 3 | Stale `linkLost` does not block RUN, firmware `estop` does not deadlock recovery, low battery still limits speed |
| **Total** | **27** | Host-side JVM tests |

The full list of 27 test methods is reproduced in Appendix C.

**Release verification.** The release build was checked for APK Signature Scheme v1 and v2 verification, confirming that the package is signed and its contents unaltered since signing. The manifest reports package `com.magbot.climb`, version name 1.0.7, version code 8, minimum SDK 23 (Android 6.0), target and compile SDK 37 (Android 17).

**Coverage limits.** These 27 tests run on the JVM against the pure-Java protocol, control, and policy layers. They use no Android device, no Bluetooth adapter, and no vehicle. In particular they do not verify: actual GATT discovery or descriptor writes, real notification delivery, real write-without-response behaviour, radio range, reconnection, timing of the 20 Hz loop on a phone, or the physical safety chain under fault injection. Those items remain on the hardware-in-the-loop checklist, and the only physical evidence so far is the bench connectivity check described in Section 5.3.

---

## 7. Next-Week Plan

| No. | Task | Reason | Expected output |
|---|---|---|---|
| 1 | Replace the chassis with a larger design | The present chassis cannot accommodate all electronic components | New chassis model and print accommodating the full electronics set |
| 2 | Replace breadboard and DuPont wiring with a soldered perfboard harness | Bench wiring is not vibration-resistant and occupies excessive volume; a soldered board improves mechanical stability, shock resistance, and mass | Soldered perfboard assembly with the same channel assignment |
| 3 | Tune steering logic from the bench observations | The nine-grid mapping is verified in unit tests but not yet tuned against real turning behaviour | Updated steering parameters or mapping, with regression tests |
| 4 | Evaluate additional sensing: video transmission, dToF laser ranging, ultrasonic ranging | Provide forward-looking perception for obstacle negotiation and future autonomy | Selection assessment and interface definition |

Two items carried over from the Week-3 plan are still open and should be scheduled: a measured pull-off force for one wheel at controlled air gaps, and a measured vehicle mass and centre-of-gravity position. Neither was reported in the Week-4 material, and both are prerequisites for any vertical-surface or overhead trial.

---

## 8. Risk Register

| Risk | Evidence status | Mitigation / validation |
|---|---|---|
| Adhesion claim is qualitative only | Photograph-based check on a steel surface; no force value | Perform a load-cell pull test at controlled shim gaps, with and without the 0.5 mm rubber layer |
| Rubber tread peeling at the rim joint | Visual inspection only | Inspect the rubber-to-hub joint after first runs; consider mechanical retention at the rim |
| Magnet migration hidden under the rubber | Not observable directly | Inspect tread uniformity periodically; check the retaining features at each tyre change |
| Bonded bracket joints not mechanically validated | Bonded printed parts, no test | Shear/pull check on a spare bonded bracket before sustained wall operation |
| Topology-optimisation strength gain is theoretical | Model calculation, 140%–240% range | Coupon bend test or bracket load test to establish a measured value |
| Chassis too small for electronics | Observed at assembly | Move to a larger chassis in Week 5 |
| Breadboard wiring unreliable under vibration | Observed bench build | Soldered perfboard replacement in Week 5 |
| Bluetooth link tested only at bench level | Bench observation, no metrics | Hardware-in-the-loop checklist: discovery, notifications, control writes, STOP latch, clear-fault, link-timeout fault injection |
| Unit-test coverage mistaken for system validation | 27 JVM tests exist | Report the coverage limit explicitly; keep device tests separate from unit tests |
| Mass and centre of gravity not measured | No record in Week-4 material | Weigh and balance the assembled vehicle before wall trials |

---

## 9. Concluding Statement

Week 4 produced a complete bench vehicle and a released remote-control application. The chassis and motor brackets were designed, topology-optimised for the anisotropy of the printed material, printed and bonded; the magnetic wheels were completed with fourteen N42 blocks and a 0.5 mm rubber anti-slip layer and shown to adhere to a steel surface; the mechanical and electrical structures were integrated; motor direction and the phone-to-vehicle Bluetooth link were exercised on the bench; and the application reached v1.0.7 with a control deadlock removed, diagnostics added, and 27 passing unit tests.

The limits of that result are as clear as the result itself. The chassis is too small for the electronics and will be replaced; the wiring is still a breadboard prototype; adhesion, structural strength, mass, and centre of gravity have not been measured; and the 27 tests are host-side JVM tests that do not include real-device Bluetooth verification. Week 5 addresses the first two items directly and should schedule the measurements that turn this bench demonstration into a qualified design.

---

*Source materials: Week-4 technical presentation (Part II only), the ClimbBot Remote Android application repository (v1.0.7, CHANGELOG, TESTING, DIAGNOSTICS, FIRMWARE_ALIGNMENT, UI_DESIGN), and the Week-4 unit-test record. Companion illustrations are stored in `Appendix - Illustrations/`.*

---

## Appendix A — Illustration Manifest

All illustration files are stored in `Appendix - Illustrations/` and are referenced in this document with forward-slash relative paths.

| Figure | File name | Source section | English annotation summary |
|---|---|---|---|
| 1 | `Fig_01_Printed_Chassis_With_Bonded_Motor_Brackets.png` | 3.1 | Printed chassis with ribbed wedge motor brackets and bonded base flanges; timestamp 11 Dec 2026 |
| 2 | `Fig_02_Finished_Magnetic_Wheel.png` | 4.1 | Finished wheel with knurled 0.5 mm rubber tread and printed hub face |
| 3 | `Fig_03_Finished_Magnetic_Wheel_Top_View.png` | 4.1 | Top view of the finished wheel showing keyed bore and magnet positions around the rim |
| 4 | `Fig_04_Assembled_Vehicle_On_Bench.png` | 5.1 | Assembled vehicle with geared motors, rubber-tread wheels, ribbon cable, breadboard electronics, battery pack; timestamp 14 Dec 2026 |
| 5 | `Fig_05_App_Control_And_Bench_Harness.png` | 5.3 | Phone showing nine-grid arrow control with red STOP; breadboard harness with ESP32-S3 and driver board powering two motors |

---

## Appendix B — Note on Quantitative Claims and Dates

1. **Adhesion.** The Week-4 material records an adhesion check on a metal surface with a photograph; it contains no force reading. No pull-off value is reported here. The theoretical curves of Week 1 and the design targets of Week 2 remain unverified against this wheel.
2. **Strength gain.** The 140%–240% figure is a theoretical structural estimate on the topology-optimised model. The baseline ("deposition-direction structure") must be read from the model documentation, and no mechanical test supports the range.
3. **Magnet count.** Fourteen N42 blocks per wheel is the assembly figure and is consistent with the fourteen-pocket hub model. Earlier working notes that mentioned twelve positions are superseded.
4. **Rubber layer.** 0.5 mm is the thickness stated for the anti-slip layer; it was not measured on the finished wheel.
5. **Unit tests.** All 27 tests in Appendix C are JVM unit tests run on the build host. They cover protocol, command mapping, nine-grid geometry, and safety policy only. They do not include real-device Bluetooth testing.
6. **Bench connectivity.** The on-vehicle Bluetooth check is recorded qualitatively. No latency, packet-loss, range, or reconnection data were recorded.
7. **Dates.** Reporting period 10–16 December 2026. The chassis photograph is timestamped 11 December 2026, 21:19; the assembled-vehicle photograph 14 December 2026, 21:09; application v1.0.7 is dated 14 December 2026; the presentation is dated 16 December 2026.

---

## Appendix C — Unit-Test Inventory (v1.0.7, 27 tests)

All tests are JVM unit tests executed on the build host. Summary: `ProtocolTest` 17, `DriveCommandTest` 4, `DpadGeometryTest` 3, `SafetyPolicyTest` 3; total 27, all passing at the v1.0.7 build.

| # | Class | Test method | Verification content |
|---:|---|---|---|
| 1 | Protocol | `crc8_matchesFirmwarePolynomial` | CRC8 polynomial 0x07 matches the firmware |
| 2 | Protocol | `buildCtrl_stopFrame` | Stop frame bytes `A5 00 00 00 00 1E` |
| 3 | Protocol | `buildCtrl_forwardFrame` | Forward 100% control frame |
| 4 | Protocol | `buildCtrl_backFrame_usesTwosComplement` | Reverse −100 encoded as two's complement `0x9C` |
| 5 | Protocol | `buildCtrl_estopFrame` | Emergency-stop frame with mode = 2 |
| 6 | Protocol | `buildCmd_clearFaultFrame` | Clear-fault command frame `A8 04 AC` |
| 7 | Protocol | `buildConfig_frame` | Seven-byte configuration frame packing |
| 8 | Protocol | `parseConfig_roundTrip` | Configuration frame packed then parsed returns identical fields |
| 9 | Protocol | `parseTelemetry_littleEndianAndFlags` | Telemetry little-endian parsing: flags, speed, voltage, distance |
| 10 | Protocol | `parseTelemetry_rejectsBadCrc` | Telemetry frames with wrong length or wrong CRC are rejected |
| 11 | Protocol | `parseInfo_versionAndWheelDiameter` | A104 protocol version, firmware 0.2, wheel diameter, CPR, sensor bits |
| 12 | Protocol | `parseInfo_futureVersionStillMarkedIncompatible` | A future protocol version is still flagged incompatible |
| 13 | Protocol | `rpmToCmS_usesReportedWheelDiameter` | Linear-speed conversion uses the reported wheel diameter, not a hard-coded 62 mm |
| 14 | Protocol | `esp32s3IntegrationGuideCrcVectors` | Five CRC test vectors from the firmware integration guide |
| 15 | Protocol | `saveConfigCommandIsDefined` | `CMD_SAVE_CONFIG = 5` and its command frame |
| 16 | Protocol | `parseTelemetry_sensorFlags` | ToF, camera, IMU, and encoder status bits |
| 17 | Protocol | `parseInfo_ina219SensorBit` | INA219 bit in A104, with CPR, gear ratio, and PWM limit |
| 18 | DriveCommand | `fourDirectionsMapToThrottleSteer` | Throttle and steering for forward, reverse, pivot-left, pivot-right |
| 19 | DriveCommand | `diagonalDirectionsAreTravellingTurns` | The four corner directions are travelling turns with both wheel values of the same sign |
| 20 | DriveCommand | `stopAndEstopUseDistinctModes` | STOP and emergency stop use distinct mode values |
| 21 | DriveCommand | `speedIsClampedToProtocolRange` | Commands beyond ±100 are clamped to the protocol range |
| 22 | DpadGeometry | `nineCellsMapToDirections` | All nine grid cells map to the intended directions |
| 23 | DpadGeometry | `insideCellStillResolvesToSameDirection` | A touch inside a cell resolves to the same direction |
| 24 | DpadGeometry | `outsideGridReturnsNone` | A touch outside the nine-grid area returns no direction |
| 25 | SafetyPolicy | `staleLinkLostMustNotSilentlyBlockRun` | A stale `linkLost = 1` cannot silently block forward travel |
| 26 | SafetyPolicy | `firmwareEstopFlagMustNotDeadlockRecovery` | A firmware `estop = 1` cannot cause a recovery deadlock |
| 27 | SafetyPolicy | `lowBatteryStillLimitsSpeed` | Under low battery the speed is still limited to 40 |
