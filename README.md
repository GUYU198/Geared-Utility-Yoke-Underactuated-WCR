# Geared-Utility-Yoke-Underactuated-WCR

This repository is the individual working workspace for a magnetic wall-climbing robotic vehicle that combines permanent-magnet adhesion with a geared, underactuated drive layout. The adhesion module uses an array of N42-grade NdFeB permanent magnets mounted on a Q235 low-carbon steel yoke, with the magnetic-circuit air gap controlled to balance adhesive force against motion resistance. The current bench platform uses a two-channel differential drive built on an ESP32-S3 controller with dual-channel TB6612 driver boards; the drive is currently two-channel differential, with encoder feedback and a four-wheel expansion path reserved for later stages. An Android remote-control application commands the vehicle over Bluetooth Low Energy using a fixed protocol-v1 frame set. By combining geared transmission with an underactuated layout, the platform is intended to remain compact and lightweight while adapting to ferromagnetic surfaces, including vertical walls and cross-surface transitions.

## Repository Contents

| Path | Contents |
|---|---|
| [`Project Weekly Report/`](<Project Weekly Report/README.md>) | Chronological weekly technical reports (Week 1 – Week 4 available; Weeks 5–6 planned). Each week holds one English main-body Markdown report and a dedicated `Appendix - Illustrations/` folder. Start with the [report index and conventions](<Project Weekly Report/README.md>). |
| [`ClimbBotRemote-Android-App/`](<ClimbBotRemote-Android-App/README.md>) | Native Android remote-control application, release v1.0.7 (version code 8, 14 December 2026): BLE 4.2 GATT client for service `A100`, protocol-v1 control/telemetry/configuration frames, nine-grid control surface, live link diagnostics, and 27 host-side JVM unit tests. See its [README](<ClimbBotRemote-Android-App/README.md>) and [CHANGELOG](<ClimbBotRemote-Android-App/CHANGELOG.md>). |
| [`Mechanial-Structure/`](<Mechanial-Structure/>) | 3D STL models: magnet array, magnet limit switch, and magnetic yoke iron. *(Directory name as committed.)* |
| [`Air Gap - Pull-off Force Curve/`](<Air Gap - Pull-off Force Curve/Theoretical Calculations and Reports/README.md>) | Theoretical derivation documents and report PDFs for the air-gap–pull-off-force model, with a scope note in the folder README. |

## Current Status (Week 4 report, 16 December 2026)

- **Magnetic wheel.** Completed to running configuration with fourteen N42 blocks per wheel and a 0.5 mm rubber anti-slip layer; the finished wheel holds on a steel surface in a qualitative check. **Pull-off force has not yet been measured.**
- **Structure.** Printed chassis and ribbed motor brackets designed, topology-optimised with respect to print-layer anisotropy (theoretical strength stated as 140%–240% of the as-deposited-direction baseline; not verified by mechanical test), printed and bonded. Recorded next steps: larger chassis and a soldered perfboard harness replacing the breadboard.
- **Electronics and drive.** Bench assembly with ESP32-S3 controller and dual-channel TB6612 driver; motor forward/reverse rotation and a bench-level phone-to-vehicle Bluetooth connectivity check were performed.
- **Application.** v1.0.7 removes the app-side control deadlock, adds live link diagnostics and serialised GATT operations, and passes 27 JVM unit tests on the build host with release build and APK signature v1/v2 verification. These tests **do not include real-device Bluetooth validation**; hardware-in-the-loop checks remain open.
- **Open measurements.** Pull-off force versus air gap, vehicle mass and centre-of-gravity position, structural strength of printed parts, and the hardware-in-the-loop safety-chain checklist.

## Statement:

This repository serves as an individual independent workspace, primarily intended to systematically retain the historical records and interim outcomes of various tasks conducted by the author in relation to the project, thereby enabling work traceability and version-controlled management. The documented content includes, but is not limited to: literature investigation, scheme design, theoretical reasoning and computation, personal experimental reports, 2D/3D mechanical model design, simulation data processing, drafts of figures/tables and documents, as well as issue logs. On this basis, content that meets the project requirements and has been sufficiently validated will be selected and timely integrated into the main repository as part of the formal project deliverables. All materials contained herein represent only the personal working process records of the author and shall not be regarded as the final conclusions or official publication medium of the project.

## [Project Team Master Repository](https://github.com/wanlin050/Track-B-Magnetic-wall-Climber)

## Institution: Shenzhen Polytechnic University (SZPU)

## (对中国地区读者：此处应为“深圳职业技术大学”，由于某些版本浏览器内嵌的翻译软件对语义进行模糊化翻译，导致可能被错误翻译为“理工”，应以此处为准。敬请见谅)

---

***Last updated: 12/18/2026***
