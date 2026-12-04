# Second Weekly Report — Main Body

**Reporting period:** Week 2  
**Prepared by:** GUYU  
**Technical scope:** Part III — obstacle-crossing and cross-surface transition planning, four-wheel magnetic-drive evaluation, floating magnetic-table alternative, and BLE 4.2 remote-control application development with firmware alignment  
**Companion material:** `Appendix - Illustrations/` (11 figures cropped from the Week-2 presentation and the magnetic-wheel design trade-off report)

> **Note on illustrations and language.** Every figure in this report is taken from the supplied Week-2 presentation or the magnetic-wheel design trade-off report. Chinese lettering that appears inside the images belongs to the original source material and is preserved without modification. Because the target repository uses English as its working language, a concise English annotation is supplied immediately beneath each figure to make the source content accessible to an English-speaking reader. Except for the unmodified screenshot content, all text in this document is written in English.

---

## 1. Executive Summary

Week 2 shifted the work from magnetic-circuit design basis to vehicle-level feasibility: how the machine crosses obstacles, how it transfers between vertical and horizontal ferromagnetic surfaces, how much torque the four drive wheels require, and how the operator commands the vehicle over Bluetooth Low Energy. The principal outcomes are as follows.

1. The fixed yoke-tray architecture was identified as the primary obstacle-crossing bottleneck. Because the magnetic table must maintain a small working air gap, even a small protrusion can lift or jam the tray; during a wall-to-ceiling transition the gap is necessarily enlarged and adhesion is lost.
2. A dual-track strategy was established. The main route is a four-wheel large-diameter magnetic-wheel design with a raised chassis; the alternative route is a multi-stage floating magnetic table released along a 30° wedge when an obstacle is encountered.
3. A radial stack for the magnetic wheel was defined: a φ3 mm D-shaft sleeve, a φ3–φ8 mm metal bushing, a PETG hub, a Q235/DT4 yoke ring of 1.0–1.5 mm, N42 10 × 4 × 3 mm magnets in two rows, and a φ56–φ60 mm rubber tyre. The driven hub uses a sleeve and set screw rather than a bearing, because the dominant magnetic load is axial along the motor shaft.
4. The yoke was shown to be indispensable. With a 2–4 mm equivalent rear air gap, a yoke-less array retains only approximately 25–50% of its pulling force. The best yoke-less variant evaluated (N42, 5 mm thick) reaches 162.7 N and a two-wheel obstacle factor of 5.0, which is only borderline; the yoked N38 baseline reaches 224.6 N and K2 = 6.9.
5. Replacing N38 with N42 increases the air-gap flux density by approximately 5.6% and the pulling force by approximately 11.5% without changing mass or dimensions. N42 is therefore recommended as a low-cost enhancement.
6. A torque envelope was derived by separating the absolute lower bound from a practical comfort zone. Vertical climbing requires 129 mN·m absolute and 300–400 mN·m comfortable; typical moving turns require 299 mN·m absolute and 500 mN·m comfortable; zero-radius pivot turning requires 924 mN·m absolute and at least 1100 mN·m comfortable.
7. An earlier motor figure was corrected: the GA12-N20 1:298 has a long-term safe limit of approximately 300 mN·m, not 480 mN·m; the 1:500 version reaches approximately 480 mN·m. Motor selection is based on the corrected values.
8. A three-surface torque matrix showed that straight travel and travelling turns are dominated by the vertical wall, while pivot turning is dominated by the flat steel floor because magnetic attraction adds to the vehicle weight in the normal direction.
9. The Android remote-control application was completed as a native APK. It uses BLE 4.2 GATT with service A100 and characteristics A101–A105, a 6-byte control frame with CRC8, and a 20 Hz update rate. A four-sector directional pad outputs throttle and steering intent; the firmware performs four-motor differential allocation. Release-to-stop and a latched STOP function were implemented in agreement with the firmware safety chain.
10. All force and torque values in this report are **analytical estimates or design-stage calculations**, not measured results. No hardware-in-the-loop test was performed in Week 2; experimental validation is scheduled for Week 3.

---

## 2. Work Programme and Deliverables of Week 2

The Part III work programme was structured into five work packages, each tied to a concrete engineering output.

| No. | Work package | Principal output |
|---|---|---|
| 3.1 | Obstacle-crossing and cross-surface transition planning | Identification of the fixed-tray bottleneck and definition of two development routes |
| 3.2 | Four-wheel magnetic-drive performance evaluation and mechanical design (main route) | Magnetic-wheel radial stack, magnet/yoke decision, torque envelope, motor shortlist |
| 3.3 | Floating magnetic-table optimisation (alternative route) | Multi-stage floating-table concept with 30° wedge release |
| 3.4 | BLE 4.2 remote-control app and firmware alignment | Native Android APK, protocol-v1 interface alignment, UI and safety interaction |
| 3.5 | Next-week plan | Prototype fabrication, chassis CAD, component fixtures, and brake feasibility task |

---

## 3. Obstacle-Crossing and Cross-Surface Transition: Dual-Track Planning

### 3.1 Limitation of the fixed magnetic tray

The previously considered fixed yoke-tray layout is mechanically simple but severely limited in obstacle situations. Its bottleneck is not the wheel but the magnetic table itself. To generate adequate adhesion, the magnetic face must remain close to the steel surface. A protrusion only a few millimetres high can therefore lift or jam the tray, interrupting motion before the wheels have a chance to climb it.

![Figure 1. Fixed magnetic tray encountering a step obstacle.](
<Appendix - Illustrations/Fig_01_Obstacle_Crossing_Bottleneck.png>)

**Figure 1.** Fixed magnetic tray encountering a step obstacle. *(Source: Part III, obstacle-crossing analysis; cropped.)*

> **English annotation of the source slide:** The two CAD views show a fixed magnetic tray passing over a stepped steel surface. The tray remains horizontal and its lower magnetic face is forced into contact with the edge of the step. The figure illustrates that the obstruction acts directly on the tray rather than on the wheels, so the limiting factor is the adhesion module rather than tyre traction.

During a cross-surface transfer, the limitation becomes more severe. When the vehicle moves from a vertical wall onto a ceiling or floor, part of the magnetic face must leave the original plane. The effective air gap increases sharply, and because pulling force decays rapidly with air gap, adhesion can be lost before the wheels have transferred their load.

![Figure 2. Vehicle configuration during a wall-to-ceiling transition.](
<Appendix - Illustrations/Fig_02_Cross_Surface_Transition.png>)

**Figure 2.** Vehicle configuration during a wall-to-ceiling transition. *(Source: Part III, cross-surface transition analysis; cropped.)*

> **English annotation of the source slide:** The CAD view shows the vehicle spanning a right-angle corner between a vertical and a horizontal ferromagnetic surface. One pair of wheels remains on the vertical surface while the other pair has reached the horizontal surface. The figure motivates the need for either individually articulated drive wheels or a compliant magnetic table.

### 3.2 Definition of two development routes

Two routes were defined in parallel so that the main concept can advance while a fallback remains available.

| Route | Concept | Intended strength | Current status |
|---|---|---|---|
| Main | Four large magnetic wheels with a raised chassis | Wheel-first obstacle contact; preserves magnetic gap during transition | Preferred scheme; detailed sizing performed |
| Alternative | Multi-stage floating magnetic table | Keeps a conventional tray layout but allows it to lift passively over obstacles | Concept-level design; theoretical benefit only |

---

## 4. Main Route: Four-Wheel Large Magnetic Wheels and High Chassis

### 4.1 Radial configuration of the magnetic wheel

The main route replaces the central tray with four independently driven magnetic wheels. Each wheel has a concentric radial stack. The nominal wheel diameter is φ60 mm, with a recommended magnet format of N42 10 × 4 × 3 mm arranged in two rows of 36 blocks per wheel.

![Figure 3. Four-wheel magnetic-drive concept traversing a step.](
<Appendix - Illustrations/Fig_03_Four_Wheel_Magnetic_Drive.png>)

**Figure 3.** Four-wheel magnetic-drive concept traversing a step. *(Source: Part III, main-route mechanical concept; cropped.)*

> **English annotation of the source slide:** The CAD view shows two large magnetic wheels on a raised chassis approaching a low step. The wheel circumference, rather than the vehicle underside, makes first contact with the obstacle. This is the central mechanical argument for the main route.

![Figure 4. CAD model of the magnetic wheel and hub.](
<Appendix - Illustrations/Fig_04_Magnetic_Wheel_CAD.png>)

**Figure 4.** CAD model of the magnetic wheel and hub. *(Source: Part III, magnetic-wheel mechanical design; cropped.)*

> **English annotation of the source slide:** The engineering screen capture shows the annular magnet array, the wheel hub, and the dimension annotations used to check the radial stack. The model was used to verify clearance, magnet arrangement, and hub geometry before prototype fabrication.

The radial stack adopted for analysis is summarised below.

| Layer | Inner diameter | Outer diameter | Material / specification |
|---|---|---|---|
| Motor shaft bore | — | φ3 mm | N20 3 mm D-shaft |
| Metal sleeve | φ3 mm | φ8 mm | Steel or copper bushing, radial M3 set screw |
| Wheel hub | φ8 mm | φ47 mm | 3D-printed PETG with six lightening holes |
| Yoke ring | φ47 mm | φ50 mm | Q235 soft iron, 1.5 mm radial thickness |
| Magnet ring | φ50 mm | φ56 mm | N42 10 × 4 × 3 mm, two rows of 36 blocks |
| Tyre | φ56 mm | φ60 mm | Rubber, 2.0 mm thickness |

A design correction was made at this stage: the driven wheel centre does **not** use a 608 bearing. A bearing is appropriate for an idler wheel rotating about a fixed axle, whereas the present design uses four direct-drive motors. The wheel hub must rotate with the motor shaft.

The dominant load is axial: each wheel is pulled towards the steel surface with approximately 56 N along the motor-shaft direction. This load is carried by the D-shaft, the M3 set screw, and the motor thrust face. Vehicle weight contributes only approximately 3 N per wheel in the radial direction, which the shaft and hub can carry directly. An external bearing is therefore unnecessary for the baseline design and would add mass without addressing the dominant load path.

### 4.2 Necessity of the yoke and magnet-grade decision

The yoke is not an optional structural accessory; it closes the magnetic circuit. With a yoke, the flux path is magnet N pole → air gap → steel wall → adjacent S pole → low-reluctance yoke → back to the N pole. Removing the yoke forces the return flux through the plastic hub and an equivalent rear air gap.

![Figure 5. Magnetic-wheel radial stack with dimension chain.](
<Appendix - Illustrations/Fig_05_Magnetic_Wheel_Radial_Stack.png>)

**Figure 5.** Magnetic-wheel radial stack with dimension chain. *(Source: magnetic-wheel design trade-off report; cropped.)*

> **English annotation of the source figure:** The circular end-section shows the concentric layers from the φ3 mm motor shaft to the φ60 mm tyre. Red and blue sectors denote alternating N and S magnet poles. The two magnet rows are projected as one alternating ring; in the axial direction they are offset by half a pitch to reduce cogging.

The effect of a rear air gap is quantified below.

| Equivalent rear air gap | 0 mm (with yoke) | 1 mm | 2 mm | 3 mm | 4 mm |
|---|---:|---:|---:|---:|---:|
| Air-gap flux density | 0.735 T | 0.610 T | 0.521 T | 0.455 T | 0.403 T |
| Force retention | 100% | 68.8% | 50.2% | 38.2% | 30.1% |

A practical plastic hub plus assembly clearance typically corresponds to a 2–4 mm rear gap, leaving only 25–50% of the designed force. Alternative yoke-less configurations were evaluated against the yoked N38 baseline of 224.6 N and K2 = 6.9.

| Configuration | Four-wheel force | Two-wheel obstacle factor | Assessment |
|---|---:|---:|---|
| Yoked N38 baseline | 224.6 N | 6.9 | Pass |
| Yoke-less N38, original | 85.8 N | 2.6 | Severe deficit |
| Yoke-less N42, original | 95.7 N | 2.9 | Insufficient |
| Yoke-less N38, 4 mm thick | 121.4 N | 3.7 | Insufficient |
| Yoke-less N42, 5 mm thick | 162.7 N | 5.0 | Borderline |
| Yoke-less N42, 40 blocks per row | 106.3 N | 3.3 | Insufficient |

No yoke-less combination reaches the robustness of the recommended scheme while preserving weight. A thin Q235 or DT4 steel strip of 1.0–1.5 mm is therefore retained. Because the yoke only requires low-carbon, magnetically permeable material, a rolled steel strip is substantially cheaper than machined steel tube.

The N42 upgrade was evaluated separately. N42 has a remanence of approximately 1.32 T versus 1.25 T for N38. Since air-gap flux density is approximately proportional to remanence and pull force scales with the square of flux density, the upgrade yields approximately 5.6% higher flux density and 11.5% higher force at unchanged mass and dimensions. The trade-off is slightly higher cost, greater brittleness during assembly, and lower temperature tolerance; the last factor is not critical in this operating environment.

### 4.3 Torque envelope: absolute lower bound versus comfort zone

Motor selection cannot be based on the absolute lower bound alone. The absolute lower bound is the ideal steady-state torque at which motion is just possible; operating there leaves no margin for start-up transients, plate seams, minor obstacles, or voltage sag. The comfort zone is the continuous torque that provides a practical safety margin.

The following values were derived for the worst-case 1.3 kg vehicle mass.

| Operating condition | Absolute lower bound | Comfort zone | Comment |
|---|---:|---:|---|
| Flat floor, straight travel | 35 mN·m | 100–150 mN·m | Rolling resistance dominates |
| Ceiling, straight travel | 32 mN·m | 100–150 mN·m | Magnetism counteracts gravity |
| Vertical wall, climb | 129 mN·m | 300–400 mN·m | Continuous-torque bottleneck |
| Vertical wall, descent | ≈0 | Motor braking required | Gravity exceeds rolling resistance |
| Moving turn, ρ = 0.5 m | 231 mN·m | 400 mN·m | Large-radius arc |
| Moving turn, ρ = 0.3 m | 299 mN·m | 500 mN·m | Typical turn |
| Moving turn, ρ = 0.2 m | 383 mN·m | 550 mN·m | Tight turn |
| Zero-radius pivot turn | 924 mN·m | ≥1100 mN·m | Four-wheel lateral scrubbing |

![Figure 6. Wheel torque requirements versus GA12-N20 capability.](
<Appendix - Illustrations/Fig_06_Torque_vs_Motor_Capability.png>)

**Figure 6.** Wheel torque requirements versus GA12-N20 capability. *(Source: magnetic-wheel design trade-off report; cropped.)*

> **English annotation of the source figure:** The bar chart compares four design conditions at 1.3 kg: ceiling travel, vertical climb, moving turn, and wall-to-ceiling transition. The corresponding wheel torques are 32, 129, 264, and 362 mN·m. The dashed line marks the GA12-N20 capability used in the earlier draft of the trade-off study.

![Figure 7. Absolute lower bounds and comfort bands by operating condition.](
<Appendix - Illustrations/Fig_07_Absolute_and_Comfort_Torque_Bands.png>)

**Figure 7.** Absolute lower bounds and comfort bands by operating condition. *(Source: magnetic-wheel design trade-off report; cropped.)*

> **English annotation of the source figure:** The horizontal bars show the absolute torque lower bound as a solid segment and the comfort extension as a lighter segment. Zero-radius pivot turning is clearly separated from all travelling-turn cases and lies far beyond the motor capability line.

A data correction was applied during the analysis. An earlier draft quoted a continuous capability of 480 mN·m for the GA12-N20 1:298. After checking the datasheet, the corrected capability set is: rated approximately 80 mN·m, manufacturer maximum approximately 186 mN·m, stall approximately 1500 mN·m, and long-term safe limit approximately 300 mN·m for the 1:298 version. The 1:500 version has a long-term safe limit of approximately 480 mN·m. All subsequent selection was based on the corrected values.

### 4.4 Three-surface torque matrix

A separating factor is the normal load N on each wheel. On a flat steel floor, magnetic attraction and weight act in the same normal direction, giving N = Fmag + mg/4. On a vertical wall, gravity is tangential and N = Fmag. On a ceiling, gravity opposes attraction and N = Fmag − mg/4. Rolling resistance and turning slip scale with N, so the most demanding surface depends on the motion type.

| Surface | Normal load | Straight | Arc, ρ = 0.5 m | Arc, ρ = 0.3 m | Pivot, upper bound | Pivot, geometric |
|---|---:|---:|---:|---:|---:|---:|
| Flat floor | 59.3 N | 36 mN·m | 143 mN·m | 215 mN·m | 979 mN·m | 692 mN·m |
| Vertical wall | 56.1 N | 129 mN·m | 231 mN·m | 299 mN·m | 926 mN·m | 655 mN·m |
| Ceiling | 53.0 N | 32 mN·m | 128 mN·m | 192 mN·m | 874 mN·m | 618 mN·m |

![Figure 8. Three-surface by three-motion torque matrix.](
<Appendix - Illustrations/Fig_08_Three_Surface_Torque_Matrix.png>)

**Figure 8.** Three-surface by three-motion torque matrix. *(Source: magnetic-wheel design trade-off report; cropped.)*

> **English annotation of the source figure:** Three grouped bar sets compare flat floor, vertical wall, and ceiling for straight travel, two travelling-turn radii, and two pivot-turn estimates. Straight travel and travelling turns are highest on the vertical wall, whereas pivot turning is highest on the flat floor.

Two conclusions follow. First, straight travel and travelling turns are governed by the vertical wall because gravity must be overcome tangentially. Second, zero-radius pivot turning is governed by the flat floor because the normal load is greatest there. The full-system peak is therefore the flat-floor pivot case at 979 mN·m using the conservative upper-bound model.

### 4.5 Motor shortlist and recommendation

| Motor | Ratio | Output speed | Wheel speed | Rated | Long-term limit | Stall | Mass | Coverage |
|---|---|---:|---:|---:|---:|---:|---:|---|
| GA12-N20 | 1:100 | 110 rpm | 29 cm/s | 30 | 120 | 170 | 10 g | Straight only |
| GA12-N20 | 1:298 | 37 rpm | 10 cm/s | 80 | 300 | 1500 | 15 g | Arcs, not pivot |
| GA12-N20 | 1:500 | 22 rpm | 5.8 cm/s | 130 | 480 | 2500 | 17 g | Arcs, pivot marginal |
| JGA25-370 | 1:171 | 53 rpm | 14 cm/s | 390 | 900 | 2450 | 120 g | Arcs, pivot time-limited |
| JGA25-370 | 1:500 | 18 rpm | 4.8 cm/s | 880 | 1800 | 3500 | 120 g | Full coverage |

All torque values are in mN·m. The weight constraint is decisive: four GA12-N20 motors weigh less than 70 g, while four JGA25-370 motors weigh approximately 480 g and would raise the vehicle to approximately 1.09 kg with little margin for electronics and structure.

The recommended configuration is therefore four GA12-N20 12 V 1:500 motors with encoders, driven by a TB6612 or DRV8833 four-channel driver. Straight travel, climbing, and travelling turns are covered with margin; pivot turning is treated as a time-limited emergency capability with a 2 s limit, a 5 s interval, and current limiting. If frequent zero-radius turning becomes a formal requirement, the JGA25-370 1:500 is the fallback at a substantial mass penalty.

---

## 5. Alternative Route: Floating Magnetic Table

### 5.1 Multi-stage compliant structure

As a fallback to the wheel-first main route, a multi-stage floating magnetic table was designed. In normal operation, upper nuts and spacers apply a controlled downward preload to the chassis, preserving the working air gap. When the vehicle encounters an obstacle, the magnetic table is lifted along a 30° wedge, allowing the structure to ride over the protrusion without losing contact with the steel surface.

![Figure 9. Multi-stage floating magnetic-table design.](
<Appendix - Illustrations/Fig_09_Floating_Magnetic_Table.png>)

**Figure 9.** Multi-stage floating magnetic-table design. *(Source: Part III, alternative route; cropped.)*

> **English annotation of the source slide:** The CAD views show an array of magnetic plates suspended above the vehicle frame by vertical guide elements. The multiple stages allow sequential lifting rather than a single large displacement of the whole magnetic table.

![Figure 10. Wedge-assisted obstacle crossing detail.](
<Appendix - Illustrations/Fig_10_Wedge_Assisted_Crossing.png>)

**Figure 10.** Wedge-assisted obstacle crossing detail. *(Source: Part III, alternative route; cropped.)*

> **English annotation of the source slide:** The two CAD views compare the magnetic-table position before and after wedge contact. The 30° inclined surface converts horizontal motion into vertical lift of the magnetic stage. The stated benefit is theoretical and has not yet been measured.

The floating-table concept has the advantage of retaining the existing tray-style adhesion layout, but it introduces additional mechanical complexity and more degrees of freedom in the adhesion module. At present it is retained as an alternative route rather than the preferred scheme.

---

## 6. BLE 4.2 Remote-Control Application and Firmware Alignment

### 6.1 System scope

A native Android remote-control application was developed to command the ESP32-based vehicle over Bluetooth Low Energy. The application covers forward, backward, left, and right directional control plus an emergency-stop function. It is not a diagnostic tool: its purpose is to translate operator intent into the agreed protocol frames and to present telemetry returned by the firmware.

![Figure 11. Android remote-control application interface.](
<Appendix - Illustrations/Fig_11_BLE_Remote_App_Interface.png>)

**Figure 11.** Android remote-control application interface. *(Source: Part III, BLE app development; cropped.)*

> **English annotation of the source screenshot:** The phone screen shows the central grey four-sector directional pad, the red central STOP button, connection controls, the clear-fault control, speed selection, and telemetry readouts. The layout follows a neutral grey-and-black visual language with a red emergency control.

### 6.2 GATT interface and protocol alignment

The firmware exposes one BLE GATT service and five characteristics. The application uses the same service and characteristic UUIDs as the firmware and the protocol-v1 source definitions.

| Characteristic | Short UUID | Property | Payload | Purpose |
|---|---|---|---|---|
| Control | A101 | Write / Write without response | 6 bytes, 20 Hz | Throttle and steering command |
| Telemetry | A102 | Notify | 14 bytes, 20 Hz | Wheel speeds, voltage, status flags |
| Configuration | A103 | Read / Write | 7 bytes | Online parameter adjustment; protocol implemented, UI not yet exposed |
| Device information | A104 | Read | 14 bytes | Firmware version, wheel diameter, gear ratio, CPR |
| Command | A105 | Write | 3 bytes | Odometer reset, configuration reset, self-test, clear fault |

The control frame contains a sequence byte, a mode byte, a throttle byte, a steering byte, and a CRC8 byte. The CRC polynomial is 0x07 with an initial value of zero. The application writes the control characteristic without response at 20 Hz; a lost frame is acceptable because the next frame supersedes it. Telemetry is consumed through notifications. Device information is read once at connection time so that wheel speed conversion uses the reported wheel diameter rather than a hard-coded 62 mm value.

BLE 4.2 base capabilities are used. The default ATT MTU is 23 bytes, giving 20 bytes of usable payload, while the largest frame in this protocol is 14 bytes; therefore no fragmentation occurs. BLE 5.x-specific features such as 2M PHY, extended advertising, and large MTU negotiation are intentionally not used, because they offer no benefit for 14-byte control frames and would increase multi-device compatibility risk.

### 6.3 Control semantics and safety behaviour

The mobile application sends only throttle and steering intent. Four-motor differential allocation is performed by the firmware. This keeps the phone side independent of the mechanical drive layout and preserves the protocol if the wheel arrangement changes.

The safety behaviour was aligned with the firmware safety chain:

- Releasing the directional pad generates an immediate stop frame;
- The central STOP button generates mode = 2 and latches the emergency state;
- While the latch is active, the application continues to send mode = 2 and ignores directional commands;
- Only an explicit clear-fault action sends mode = 0 together with the A105 clear-fault command, matching the firmware rule that the emergency latch is released only by an explicit mode = 0;
- A 2 s application-level watchdog provides a fallback stop if no new operator input arrives;
- The firmware-side 500 ms communication timeout remains the primary loss-of-link protection.

An interface conflict was identified during cross-checking: an earlier application behaviour could emit mode = 0 after the STOP button had been pressed, which would have released the firmware latch prematurely. This was corrected so that directional input during a latch cannot clear it. The corrected behaviour is recorded in the project version log.

### 6.4 Android compatibility and isolation

The application targets Android 17 (API 37), compiles against API 37, and supports Android 6.0 (API 23) and later. Xiaomi 17 with HyperOS 4 was treated as the primary compatibility target. The application requests only Bluetooth-related runtime permissions on Android 12 and later, with location permission retained only for Android 11 and below. On HyperOS devices, a clear prompt is shown when the system location switch is off, because some HyperOS builds still require it for BLE scanning.

The application has no network permission, no external-storage access, no WebView, and no exported component other than the launcher activity. Backup and device transfer of application data are disabled. Bluetooth data remains in process memory and is not written to disk.

### 6.5 Verification status

The following checks were completed in Week 2:

- 20 JVM unit tests passed: 13 protocol tests, 3 control-mapping tests, and 4 directional-geometry tests;
- Release compilation succeeded with Android Gradle Plugin 9.5.3 and Gradle 9.9.3;
- The APK was signed with RSA 2048 and verified under APK Signature Schemes v1 and v2;
- Manifest inspection confirmed `minSdk 23`, `targetSdk 37`, `compileSdk 37`, and the absence of unrelated permissions;
- Version stamping and version-log generation were verified across successive builds.

No physical Android device or ESP32 controller was available in the development environment, and the Android emulator does not provide real Bluetooth hardware. Consequently, hardware-in-the-loop validation of scanning, connection, characteristic writes, notifications, and emergency-stop behaviour remains outstanding.

---

## 7. Next-Week Plan

| No. | Task | Expected output |
|---|---|---|
| 1 | Design and print the magnetic-wheel hub | Single-wheel prototype with N42 magnets and 1.0 mm yoke |
| 2 | Draft chassis CAD from electronics dimensions and layout | Custom PC chassis drawing and fabrication file |
| 3 | Model and print component-holding fixtures | Mounts for board, battery, and driver modules |
| 4 | Evaluate a caliper brake concept | Feasibility assessment for long-duration stationary holding on vertical surfaces |
| 5 | Validate single-wheel pull-off force | Measured force against the ≥60 N per-wheel target |
| 6 | Conduct phone-to-ESP32 BLE integration test | Verified A101 write, A102 notify, A104 read, STOP latch, and clear-fault behaviour |

---

## 8. Risk Register and Validation Requirements

| Risk | Evidence status | Mitigation / validation |
|---|---|---|
| Fixed tray jamming on small protrusions | Analytical and geometric reasoning only | Prototype the main four-wheel route first; compare against the floating-table alternative |
| Insufficient adhesion during cross-surface transfer | Analytical only | Measure pull-off force at controlled air gaps after prototype fabrication |
| Motor torque overestimated in earlier draft | Corrected using datasheet | Selection based on 300 mN·m for 1:298 and 480 mN·m for 1:500 |
| Pivot turn overheats motor or gearbox | Estimated worst case 979 mN·m | Limit pivot to 2 s, with a 5 s interval and current limiting; degrade to multi-step arcs |
| Yoke procurement cost or lead time | Assumed available as steel strip | Source Q235/DT4 strip or standard thin-wall sleeves before bulk fabrication |
| BLE interface mismatch remains hidden without hardware | Static verification only | Execute the Week-3 phone-to-ESP32 integration checklist |
| N42 magnets are brittle during assembly | Material property | Avoid impact fitting; use controlled insertion and protective tooling |

---

## 9. Concluding Statement

Week 2 converted the magnetic design basis into a vehicle-level engineering plan. The main route now has a defined wheel stack, a justified yoke and magnet choice, a corrected motor-torque envelope, and a BLE control interface aligned with the firmware. The alternative floating-table route remains available if prototype testing disproves the wheel-first assumption. All quantitative claims remain design-stage estimates until the Week-3 experimental campaign is completed.

---

*Source materials: Week-2 technical presentation (Part III only) and magnetic-wheel design trade-off report. Companion illustrations are stored in `Appendix - Illustrations/`.*
