# Third Weekly Report — Main Body

**Reporting period:** Week 3 (3–9 December 2026)
**Prepared by:** GUYU
**Technical scope:** Part III — second-generation magnetic-wheel design, additive manufacture of the hub and of the load-bearing parts, yoke-ring fabrication, dimensional measurement of the electronics, full-vehicle assembly modelling, and the minimum-viable-product test ladder
**Companion material:** `Appendix - Illustrations/` (10 figures cropped from the Week-3 presentation)
**Version:** v1.0, issued 9 December 2026

> **Note on illustrations and language.** Every figure in this report is taken from the Week-3 presentation. Chinese lettering that appears inside the images belongs to the original source material and is preserved without modification. Because the target repository uses English as its working language, a concise English annotation is supplied immediately beneath each figure so that the source content is accessible to an English-speaking reader. Except for the unmodified screenshot and photograph content, all text in this document is written in English.

---

## 1. Executive Summary

Week 3 moved the project from design intent to physical hardware. The magnetic wheel was redesigned to a second-generation layout, one wheel was built to semi-finished state, the electronics were measured by hand, and the full vehicle was assembled in a single CAD model that now defines the chassis, the component bays, and the load-bearing brackets. The principal outcomes are as follows.

1. The second-generation magnetic-wheel model was completed. It provides fourteen circumferential magnet pockets, one for each N42 block, separated by radial ribs that carry tangential load from the magnets into the hub, and closed by retaining tabs at the outer rim that act as axial stops.
2. The shaft interface was changed from a plain sleeve with a radial set screw to an aluminium split-clamp collar. A single M3 clamp screw closes the collar around the D-shaft, giving a full-circumference friction grip instead of a point contact. This is a direct response to the axial magnetic load carried by the shaft.
3. The wheel hub was printed in PETG. The toolhead camera record shows a sparse internal lattice rather than solid walls, which reduces mass and print time while keeping the pocket walls and the hub bore solid. The part printed flat on the bed and required no support structure.
4. The Q235 yoke ring was produced by hand. Because no lathe was available in the workshop, a thin-wall steel tube was cut to width with side cutters and dressed afterwards. This is an interim method: roundness, edge squareness, and burr condition are the three quality risks it introduces.
5. One wheel was assembled to semi-finished state: printed base plate, single-row ring of NdFeB blocks, yoke ring behind the magnet row, and the split-clamp collar on the shaft axis. The assembly is mechanically coherent but is **not yet a finished wheel**: there is no tyre, no positive magnet retention beyond friction and adhesive, and no measured pull-off force.
6. A dimensional measurement campaign was carried out on the drive electronics using a 0.02 mm-resolution mechanical vernier caliper. The envelope of the dual-channel driver board is dominated by its terminal blocks and pin headers rather than by the PCB outline, so the vendor drawing alone was judged insufficient for the chassis layout.
7. The full vehicle was modelled as one assembly: a notched chassis plate, four geared magnetic-wheel sub-assemblies, two dual-channel TB6612 driver boards, one ESP32-S3 controller board, one LM2596 buck converter, a battery box, and a routed cable harness. The model reports an overall chassis height of **117.86 mm**.
8. The key load-bearing brackets were optimised before printing. Solid blocks were converted into ribbed shells with lightening pockets and integral screw bosses. The ribs raise the bending section height where the motor reaction acts, while the pockets remove material from low-stress webs.
9. Print orientation was chosen deliberately. All brackets and the chassis plate print flat on the bed so that the PETG layer planes lie in the plane of the main bending load; the rib roots are filleted to avoid the stress concentration that a sharp re-entrant corner would create in a layered material.
10. A batch of three brackets plus the chassis plate was printed on 9 December 2026. No dynamic test has yet been performed on the complete vehicle, and no measured force or mass value is reported in this document. Week 4 is reserved for assembly, centre-of-gravity adjustment, and the four-step minimum-viable-product test ladder.

---

## 2. Work Programme and Deliverables of Week 3

The week was organised around five work packages, each tied to a tangible artefact rather than to an analysis.

| No. | Work package | Principal output | Status |
|---|---|---|---|
| 3.1 | Second-generation magnetic-wheel design | Revised wheel model with fourteen magnet pockets and split-clamp shaft interface | Model complete |
| 3.2 | Hub additive manufacture | Printed PETG hub with sparse lattice infill and solid pocket walls | Printed 6 Dec 2026 |
| 3.3 | Yoke-ring fabrication | Thin-wall Q235 ring cut and dressed from stock tube | One ring produced, quality unverified |
| 3.4 | Dimensional measurement and full-vehicle modelling | Caliper measurement record and single assembly model at 117.86 mm chassis height | Model complete |
| 3.5 | Load-bearing part optimisation and printing | Ribbed, pocketed brackets and notched chassis plate in PETG | Batch printed 9 Dec 2026 |

The deliverables are deliberately physical or model-based. Week 2 produced analytical envelopes; Week 3 produced parts that can be held, measured, and assembled. That distinction matters for the credibility of the later test programme, because every subsequent measurement will be traceable to a specific printed or machined component rather than to a concept.

---

## 3. Second-Generation Magnetic Wheel

### 3.1 Design revision

The second-generation layout defines fourteen circumferential pockets, one per magnet block, each bounded by a radial rib and closed at the outer rim by a retaining tab.

![Figure 1. Second-generation magnetic-wheel model.](<Appendix - Illustrations/Fig_01_Second_Generation_Wheel_Design.png>)

**Figure 1.** Second-generation magnetic-wheel model. *(Source: Week-3 presentation, magnetic-wheel section; cropped.)*

> **English annotation of the source image:** The render shows a cylindrical printed hub whose outer circumference is divided into deep rectangular magnet pockets, shown in blue, separated by grey radial ribs. A grey retaining tab sits above each pocket at the outer rim. The hub face is solid, with a central stepped bore and a keyed opening for the shaft interface. A radial dimension of approximately 48 mm is annotated on the model.

Three design decisions are expressed in this geometry.

1. **Fourteen discrete pockets.** Each block sits in its own pocket, so its angular position is fixed by the geometry rather than by manual spacing. Fourteen is still a count that can be checked one by one with a pole tester before the ring is closed, which keeps the polarity verification practical.
2. **Radial ribs as load paths.** Each rib runs from the hub face to the outer rim, so the tangential force that the magnets develop against the steel surface is carried in compression and shear through the rib rather than through the adhesive bond alone.
3. **Retaining tabs as axial stops.** The tabs overhang the outer edge of each pocket. They prevent the magnet from being drawn outwards by its own attraction to the steel surface, which is the dominant load direction on a wall.

The shaft interface changed at the same time. The earlier arrangement relied on a sleeve with a radial set screw, in which the screw bears on one point of the shaft. The second-generation wheel uses an aluminium split-clamp collar: a slit collar closed by a single M3 screw, which produces a uniform clamping pressure around the full circumference of the D-shaft. For an axial load carried along the shaft axis, this is the more appropriate joint, because it does not depend on a local bearing stress or on the shaft flats being perfectly aligned with the screw.

### 3.2 Additive manufacture of the hub

The hub was printed in PETG. The printer's toolhead camera recorded the part during the build, which provides a direct record of the internal fill strategy.

![Figure 2. Hub printing in progress, viewed from the toolhead camera.](<Appendix - Illustrations/Fig_02_Hub_Print_In_Progress.png>)

**Figure 2.** Hub printing in progress, viewed from the toolhead camera. *(Source: Week-3 presentation, hub printing record; cropped.)*

> **English annotation of the source image:** The photograph is taken from the print-head camera of a fused-filament printer. The white part under the nozzle is the wheel hub, printed flat. The visible top surface shows a regular triangular lattice rather than solid material, indicating sparse infill; the raised outer rim ring and the central bore are printed solid. The toolhead carries a camera module marked as such.

Two observations follow from the print record. First, the pocket walls and the bore are printed as solid perimeters, which is the correct choice: these are the surfaces that transmit magnet reaction and shaft torque, so they must not be porous. Second, the bulk of the hub is sparse lattice, which is acceptable because the hub face carries little load between pockets; its function is to locate the magnets, not to act as a structural disc.

The part required no support material. This is a consequence of the design rather than an accident: every overhanging feature is either a short bridge inside a pocket or a chamfered tab, both of which a fused-filament printer can produce without support. Support-free printing matters here because support removal on a magnet pocket would leave scratches and loose strands exactly where the magnets must seat.

### 3.3 Fabrication of the yoke ring

The yoke ring is the passive return path sitting immediately behind the magnet row, so its geometry sets the rear reluctance of the wheel. A ring of the required diameter and wall thickness was not available as a stock part, so it was produced by cutting a thin-wall steel tube to width.

![Figure 3. Hand fabrication of the yoke ring from stock tube.](<Appendix - Illustrations/Fig_03_Yoke_Ring_Hand_Fabrication.png>)

**Figure 3.** Hand fabrication of the yoke ring from stock tube. *(Source: Week-3 presentation, yoke-ring fabrication record; cropped.)*

> **English annotation of the source image:** The photograph shows a short section of steel tube held on a padded surface while a pair of side cutters is used to cut the tube wall. The cut is being made progressively around the circumference. The workpiece rests on a paper package used as a soft backing, and the tube end already shows a partially cut edge.

This is an interim fabrication route, adopted because no lathe was available within the workshop access window. It has three consequences that must be recorded honestly.

1. **Roundness.** A hand-guided cut follows the tube wall only approximately, so the finished ring is not guaranteed to be circular to the tolerance implied by the wheel model. An out-of-round yoke produces a non-uniform rear air gap and therefore a circumferential variation in holding force.
2. **Edge squareness.** The cut plane is not controlled, so the ring width varies around the circumference. This affects the axial register between the yoke and the magnet row.
3. **Burr and contamination.** The cut leaves a burr on the inner edge. If the burr is not dressed, it will score the printed hub and may prevent the yoke from seating flat against the magnet row.

The practical mitigation is procedural rather than dimensional: dress both edges, check wall width at four diametric positions with the caliper, and reject any ring whose width scatter exceeds the tolerance set by the rear-gap allowance. A laser-cut or turned ring remains the preferred route for the production wheels, and the hand-cut ring is accepted only for the first static and low-speed trials.

### 3.4 Assembled state and observed deficiencies

One wheel was assembled to semi-finished state to validate the stack-up before committing to a full set of four.

![Figure 4. Semi-finished magnetic wheel after assembly.](<Appendix - Illustrations/Fig_04_Semi_Finished_Magnetic_Wheel.png>)

**Figure 4.** Semi-finished magnetic wheel after assembly. *(Source: Week-3 presentation, semi-finished wheel record; cropped. Photograph timestamped 6 December 2026, 18:35.)*

> **English annotation of the source image:** The photograph shows the assembled wheel on a white surface. The white printed base plate forms the hub face. Around its circumference sits a single-row ring of narrow rectangular NdFeB blocks, seated side by side and alternating in orientation. A thin dark steel ring is visible at the inner edge of the magnet row as the yoke. At the centre, an aluminium split-clamp collar with a slit, a keyed bore, and one radial M3 screw bears the shaft interface. Individual magnet blocks show handling marks and surface contamination.

The assembly confirmed the stack-up, but it also exposed four deficiencies that must be closed before the wheel is considered a deliverable.

| Deficiency | Observation | Consequence if untreated | Planned closure |
|---|---|---|---|
| Magnet retention | Blocks are held by friction and adhesive only; no mechanical stop is engaged on this sample | Magnets can migrate outwards under their own attraction on a wall | Retaining tabs of the second-generation hub; adhesive cure schedule |
| Block cleanliness | Handling marks and debris on the magnet faces | Reduced and uneven working-face flux; possible gap error | Cleaning procedure and gloves before final assembly |
| Ring regularity | Hand-cut yoke; width and roundness not verified | Non-uniform rear gap and therefore uneven holding force | Dimensional check at four positions; reject out-of-tolerance rings |
| Tyre and running surface | No tyre fitted yet | No defined rolling radius, no friction coefficient | Tyre bonding before the dynamic test ladder |

A fifth issue is procedural rather than mechanical: with fourteen blocks in a single row, a polarity error is easy to introduce and hard to detect by eye during assembly. The fourteen-pocket layout of the second-generation hub is intended to reduce exactly this exposure, because the pocket geometry fixes the position and the count is low enough to verify by hand.

---

## 4. Dimensional Measurement and Full-Vehicle Modelling

### 4.1 Why the electronics had to be measured by hand

The chassis layout is governed by the envelope of the drive electronics, not by the PCB outline. The driver board carries screw terminal blocks, a barrel jack, and a double row of pin headers, all of which project above the board surface. A layout derived from a vendor outline drawing would therefore be wrong in the vertical direction, which is precisely the direction in which the board must clear the chassis plate and the wheel.

The envelope was measured directly, using a stainless-steel mechanical vernier caliper with a 0.02 mm scale division.

![Figure 5. Measurement of the driver-board footprint.](<Appendix - Illustrations/Fig_05_Drive_Board_Footprint_Measurement.png>)

**Figure 5.** Measurement of the driver-board footprint. *(Source: Week-3 presentation, key-dimension measurement record; cropped.)*

> **English annotation of the source image:** The photograph shows a green dual-channel DC motor driver board held between the jaws of a mechanical vernier caliper. The board carries blue screw terminal blocks, a DC input jack, a large capacitor, a green pass sticker, and a double row of pin headers along one edge, with silkscreen markings for input and output sides. The instrument is a DELIXI DWGR-6019 mechanical vernier caliper.

![Figure 6. Measurement of the driver-board stack height.](<Appendix - Illustrations/Fig_06_Drive_Board_Stack_Height_Measurement.png>)

**Figure 6.** Measurement of the driver-board stack height. *(Source: Week-3 presentation, key-dimension measurement record; cropped.)*

> **English annotation of the source image:** The photograph shows the same board viewed edge-on between the caliper jaws, so that the caliper measures the total thickness of the assembly. The terminal block, the header pins, and the board substrate are visible in section; the caliper beam is marked with the same instrument designation.

The two measurements serve different purposes. The footprint sets the cut-out in the chassis plate and the spacing of the mounting standoffs. The stack height sets the clearance between the board and the underside of the wheel assembly on one side and the battery box on the other. Because both numbers were taken from the actual hardware, the CAD model can be trusted for interference checking before printing, which avoids re-printing a chassis plate for a millimetre-level error.

### 4.2 Chassis architecture

The measured dimensions were entered into a single assembly model that contains every component intended for the first build.

![Figure 7. Full-vehicle assembly model.](<Appendix - Illustrations/Fig_07_Full_Vehicle_Assembly_Model.png>)

**Figure 7.** Full-vehicle assembly model. *(Source: Week-3 presentation, full-vehicle structural design; cropped.)*

> **English annotation of the source image:** The screenshot shows a SolidWorks assembly named as the complete vehicle. Four wheel positions are visible, each with a ribbed magnetic wheel and a cylindrical geared drive unit. The chassis plate carries two green printed-circuit boards annotated in the model as TB6612 and ESP32, a converter module annotated as DC-DC 2596, a battery box, and several small mounting blocks. A dimension annotated on the right-hand side gives an overall chassis height of 117.86 mm. Two flexible cable runs are modelled in front of the plates.

The architecture can be read as four horizontal layers, from the steel surface outwards:

1. **Wheel layer.** The magnetic wheel contacts the steel surface directly. Its rolling radius and its magnet ring together define both the traction and the adhesion.
2. **Drive layer.** Each wheel is driven by a geared DC unit mounted inboard of the wheel. Locating the motor inboard keeps the magnetic field of the wheel away from the motor's own steel shell and shortens the cantilever on the shaft.
3. **Electronics layer.** Two dual-channel TB6612 driver boards sit on standoffs above the chassis plate, flanking the ESP32-S3 controller. Using two dual-channel boards gives four independent channels without a single high-current board, which spreads the heat sources and keeps each board's current path short.
4. **Power and harness layer.** An LM2596 buck converter provides the logic rail from the drive battery, and the battery box is placed to be reachable without dismantling the drive train. The harness is modelled with service loops rather than as straight runs, so that a wire is not tensioned when a board is lifted for service.

The 117.86 mm chassis height is the controlling vertical dimension. It is measured from the lowest structural point of the chassis to the top of the tallest component, and it must remain compatible with the wheel diameter chosen in Week 2; a chassis that is too tall relative to the wheel raises the centre of gravity and reduces the margin against tipping on a vertical surface.

### 4.3 Model-based checks before fabrication

The assembly was used for four checks that a drawing alone cannot support.

![Figure 8. Chassis model with the component tree visible.](<Appendix - Illustrations/Fig_08_Chassis_Model_With_Component_Tree.png>)

**Figure 8.** Chassis model with the component tree visible. *(Source: Week-3 presentation, full-vehicle structural design; cropped.)*

> **English annotation of the source image:** The screenshot shows the same vehicle assembly with the chassis plate displayed transparently, so that the internal mounting bosses and the drive units are visible through it. The feature tree at the left lists the chassis sketch and its extruded and cut features, followed by the component instances: a battery box, an ESP32-S3 board, two TB6612 driver boards, and four magnetic-wheel sub-assemblies together with the motor instances. The modelling date shown in the status bar is 8 December 2026.

1. **Interference.** The transparent view exposes any overlap between the wheel envelope, the motor can, the board headers, and the chassis bosses. This is the check that most often invalidates a printed chassis, and it can only be done with the real component envelopes in place.
2. **Assembly order.** The transparent view makes the insertion path of each board visible. A board that cannot be lowered onto its standoffs without removing a wheel is a design fault, not an assembly inconvenience, and it was corrected at model stage.
3. **Service access.** The battery box and the two driver boards were checked for removal clearance with the wheels fitted, because these are the items most likely to be replaced during commissioning.
4. **Harness routing.** The cable runs were checked for bend radius at the chassis edge and for clearance from the rotating wheel. A harness that touches a rotating wheel will fail within minutes of operation.

### 4.4 Mass and centre-of-gravity bookkeeping

The model is geometrically complete but has not yet been weighed. Two consequences must be stated explicitly.

1. The **1.3 kg design case** used in the Week-2 torque envelope is retained as the working assumption. It has not been superseded by a measured mass, and no claim is made that the printed vehicle meets it.
2. Centre-of-gravity position is estimated from the model, not measured. The battery box is the heaviest single item and is placed low and near the longitudinal centre, which is the correct bias for a wall-climbing vehicle, but the actual position must be established on a balance stand before any vertical-surface trial.

Both items are carried into the Week-4 plan as measurement tasks rather than as assumptions to be defended.

---

## 5. Optimisation and Printing of the Load-Bearing Parts

### 5.1 Load path in the printed brackets

The brackets that carry the drive units experience three loads simultaneously: the normal magnetic pull transmitted through the wheel, the tangential reaction of the motor torque, and the weight of the vehicle. In a printed polymer part, these loads are carried by a combination of the part geometry and the layer bond, and the layer bond is the weaker direction.

A solid block with a bearing bore would carry the load, but it wastes material in the low-stress webs and lengthens the print. The released geometry therefore converts the block into a ribbed shell.

### 5.2 Geometry of the revision

![Figure 9. Slicer preview of the optimised brackets and chassis plate.](<Appendix - Illustrations/Fig_09_Load_Bearing_Bracket_Slicer_Preview.png>)

**Figure 9.** Slicer preview of the optimised brackets and chassis plate. *(Source: Week-3 presentation, optimisation of key load-bearing parts; cropped. Material assignment shown as PETG.)*

> **English annotation of the source image:** The screenshot shows a slicer build-plate preview with five parts arranged on a textured plate. Four identical wedge-shaped brackets carry a row of parallel ribs on their inclined faces, with a screw boss at each end and two holes through the base. The fifth part is a large flat plate with a rectangular notch cut into one long edge. A material panel at the upper right assigns the whole plate to a single PETG spool on the primary nozzle.

The revision makes three changes, each with a specific mechanical purpose.

1. **Ribs instead of solid section.** Bending stiffness of a section scales approximately with the cube of its height, so raising the section height with ribs is far more efficient than thickening the web. The ribs are aligned with the direction of the motor reaction, so they act as compression members rather than as decoration.
2. **Lightening pockets between ribs.** The material removed lies in the webs between ribs, where bending stress is lowest. Removing it reduces mass and print time with only a small loss of stiffness, and the remaining rib roots retain the load path.
3. **Filleted rib roots and solid screw bosses.** A sharp re-entrant corner between a rib and a base plate concentrates stress, and in a layered polymer it also concentrates the peel load on a single layer interface. Fillets distribute that load over several layers. The screw bosses are printed solid so that clamp load is carried by continuous material rather than by infill.

### 5.3 Print strategy

![Figure 10. Printed batch of load-bearing parts on the build plate.](<Appendix - Illustrations/Fig_10_Printed_Load_Bearing_Parts_Batch.png>)

**Figure 10.** Printed batch of load-bearing parts on the build plate. *(Source: Week-3 presentation, printing record; cropped. Photograph timestamped 9 December 2026, 17:34.)*

> **English annotation of the source image:** The photograph shows the finished batch on the printer bed: three white ribbed brackets, each with a row of parallel ribs and two screw bosses, and one large white plate with a notch cut into one edge. The parts are printed in a single material, laid flat, and no support structure is present on the plate or on the parts. The build-plate surface shows the textured finish of the printer sheet.

The print was planned around four constraints.

1. **Orientation.** All parts print flat, so the layer planes lie in the plane of the main bending load. Printing a bracket upright would place the rib roots in the weakest interlayer direction.
2. **Support-free.** No support was generated. This removes the manual finishing step and, more importantly, removes the risk of a support scar at a screw boss or a rib root.
3. **Single material.** All parts are PETG, which keeps the batch in one job and avoids a material change mid-build. PETG was retained from the Week-1 material comparison for its toughness and its lower notch sensitivity relative to a brittle polymer.
4. **Batch economy.** One bracket design serves multiple positions, so the three brackets were printed together with the chassis plate on one plate, which also gives a directly comparable set of parts for inspection.

### 5.4 Inspection of the printed batch

The batch was inspected visually and dimensionally before release to assembly. The checks recorded were: flatness of the chassis plate at the notch, integrity of the screw bosses under a trial screw, absence of layer separation at the rib roots, and dimensional agreement of the bracket bore spacing with the model. Any part failing the boss or rib-root check is re-printed rather than repaired, because a repaired rib root cannot be shown to carry the design load.

The chassis plate in this batch is a trial part. It is dimensionally correct for the current electronics layout but will be revised once the harness is built and the battery box position is confirmed on the physical vehicle.

---

## 6. Repository and Record Management

The Week-3 artefacts were filed so that every claim in this report can be traced to a file. The personal repository is used as the working record; validated content is transferred to the team master repository.

| Artefact | Location | Purpose |
|---|---|---|
| Second-generation wheel model and printable geometry | Personal repository, mechanical-structure folder | Design record and reproduction of the hub |
| Yoke-ring and magnet-array geometry | Personal repository, mechanical-structure folder | Reference geometry for the magnetic stack |
| Theoretical air-gap and lateral-force documents | Personal repository, air-gap folder | Continuity with the Week-1 derivation |
| Week-3 report and illustration set | `Project Weekly Report/Week 3/` | This document and its ten figures |
| Slicer projects for the bracket batch | Local working set, pending commit | Reproducible print settings |

Personal repository: `https://github.com/GUYU198/Geared-Utility-Yoke-Underactuated-WCR`
Team master repository: `https://github.com/wanlin050/Track-B-Magnetic-wall-Climber`

The repository description still reflects the dual-motor, encoder-differential concept. The present assembly model contains four driven wheel positions, so the description will be corrected once the drive configuration is frozen after the Week-4 bench test. Recording the discrepancy now is preferable to leaving an inaccurate description in the project's public entry point.

---

## 7. Next-Week Plan

The next week is organised as a minimum-viable-product ladder rather than as a set of parallel tasks. Each rung is only attempted after the previous rung has produced a recorded result, so that a failure can be attributed to a specific subsystem.

| Rung | Test | Success criterion | Fallback if it fails |
|---|---|---|---|
| 1 | Bench no-load test: four drive units on a stand, wheels clear of any surface | All four channels run in both directions; encoder feedback consistent; no driver overheating | Re-check channel allocation and current limit before any surface test |
| 2 | Rubber-tyre flat-floor run with the magnetic wheels removed | Straight-line tracking and steering response within the chassis envelope; no mechanical interference | Revise bracket geometry or harness routing |
| 3 | Magnetic-wheel assembly run on a horizontal steel plate | Stable rolling, no magnet migration, no yoke scrape | Re-work yoke ring, add retention, re-check gap |
| 4 | Obstacle crossing and cross-surface transition | Step traversal and wall-to-floor transfer completed under supervision | Revert to the floating-table alternative recorded in Week 2 |

In parallel with the ladder, four supporting tasks are scheduled.

1. **Vehicle assembly and centre-of-gravity adjustment.** Assemble the full vehicle, weigh it, and establish the centre-of-gravity position on a balance stand. Adjust the battery position until the centre of gravity lies low and near the longitudinal centre.
2. **Static pull-off measurement.** Measure the holding force of one assembled wheel at controlled air gaps, using the guarded procedure required by the Week-1 safety boundary. The measurement will be compared with the theoretical curves rather than reported in isolation.
3. **Application control-logic revision.** Refine the throttle and steering mapping so that the low-speed range used on vertical surfaces has finer resolution than the flat-floor range.
4. **Failsafe revision.** Specify and implement an explicit loss-of-signal alarm in place of a silent timeout: telemetry staleness beyond the warning threshold raises an operator alarm; beyond the protection threshold the firmware performs an autonomous controlled stop; a prolonged loss latches the emergency state until an explicit clear action. Each threshold will be recorded as a design parameter, not left implicit in code.

---

## 8. Risk Register

| Risk | Evidence status | Mitigation / validation |
|---|---|---|
| Hand-cut yoke ring out of round or non-square | Observed geometry, not measured | Check width at four diametric positions; dress burrs; adopt laser-cut or turned rings for production |
| Magnet migration under axial magnetic load | Observed on the semi-finished sample | Engage the retaining tabs of the second-generation hub; define adhesive cure schedule |
| Polarity error during magnet assembly | Procedural, observed risk | Fourteen-pocket hub fixes position and count; verify with a pole tester before closing the wheel |
| Chassis plate printed before harness is built | Model-based only | Treat the current plate as a trial part; revise after harness routing is fixed |
| Rib-root layer separation in printed brackets | Visual inspection only | Fillet roots, print flat, reject and re-print any part with a suspect root |
| Mass and centre of gravity unmeasured | Not measured | Weigh and balance the assembled vehicle before any vertical-surface test |
| Repository description inconsistent with drive configuration | Documentation only | Correct the description once the bench test freezes the configuration |
| No dynamic test performed yet | No test data | Execute the four-rung ladder in sequence, with a recorded result at each rung |

---

## 9. Concluding Statement

Week 3 produced the first hardware of the project. The magnetic wheel now exists as a printed hub with a defined pocket layout and a clamp-type shaft interface, one wheel has been assembled to semi-finished state, the yoke ring has been produced by an interim hand method whose limitations are documented, the electronics envelope has been measured rather than assumed, and the complete vehicle is modelled at a chassis height of 117.86 mm. The load-bearing brackets were optimised for stiffness per unit mass and printed flat in PETG without support.

The honest position at the end of the week is that nothing has yet been measured in motion or in adhesion. The value of the week lies in converting analysis into parts whose behaviour can now be tested, and in recording the deficiencies of the first articles — magnet retention, ring regularity, and unverified mass — while they are still cheap to correct.

---

*Source materials: Week-3 technical presentation (Part III only), the second-generation wheel model, the full-vehicle assembly model, and the print records of 6 and 9 December 2026. Companion illustrations are stored in `Appendix - Illustrations/`.*

---

## Appendix A — Illustration Manifest

All illustration files are stored in `Appendix - Illustrations/` and are referenced in this document with forward-slash relative paths.

| Figure | File name | Source section | English annotation summary |
|---|---|---|---|
| 1 | `Fig_01_Second_Generation_Wheel_Design.png` | 3.1 | Fourteen magnet pockets, radial ribs, rim retaining tabs, central keyed bore |
| 2 | `Fig_02_Hub_Print_In_Progress.png` | 3.2 | Toolhead-camera view of the PETG hub; sparse lattice with solid rim and bore |
| 3 | `Fig_03_Yoke_Ring_Hand_Fabrication.png` | 3.3 | Thin-wall steel tube cut to width with side cutters |
| 4 | `Fig_04_Semi_Finished_Magnetic_Wheel.png` | 3.4 | Assembled wheel: printed base, magnet ring, yoke ring, split-clamp collar |
| 5 | `Fig_05_Drive_Board_Footprint_Measurement.png` | 4.1 | Caliper across the dual-channel driver board footprint |
| 6 | `Fig_06_Drive_Board_Stack_Height_Measurement.png` | 4.1 | Caliper across the board stack height including terminals and headers |
| 7 | `Fig_07_Full_Vehicle_Assembly_Model.png` | 4.2 | Four drive units, TB6612 and ESP32 boards, DC-DC module, 117.86 mm chassis height |
| 8 | `Fig_08_Chassis_Model_With_Component_Tree.png` | 4.3 | Transparent chassis with component tree and wheel sub-assemblies |
| 9 | `Fig_09_Load_Bearing_Bracket_Slicer_Preview.png` | 5.2 | Ribbed brackets and notched chassis plate; PETG assignment |
| 10 | `Fig_10_Printed_Load_Bearing_Parts_Batch.png` | 5.3 | Printed batch of three brackets and one chassis plate on the build plate |

---

## Appendix B — Note on Quantitative Claims and Dates

1. **Dimensions.** The chassis height of 117.86 mm is read directly from the assembly model and is a CAD value, not a measured value on the printed part. It will be verified with a caliper after assembly.
2. **Model counts.** The count of fourteen magnet pockets is taken from the rendered second-generation model; it matches the fourteen blocks visible in the single-row ring of the assembled sample (Figure 4).
3. **Calipers.** The footprint and stack-height readings were taken with a 0.02 mm-resolution mechanical vernier caliper. Only the measurement method and its purpose are reported here; the recorded values are held in the CAD parameter set and will be tabulated when the chassis revision is frozen.
4. **Mass, force, and torque.** No mass, pull-off force, or torque value in this report is measured. The 1.3 kg design case is inherited from the Week-2 envelope and remains an assumption.
5. **Dates.** The report covers 3–9 December 2026. The hub print record is timestamped 6 December 2026, the assembly model 8 December 2026, and the bracket print batch 9 December 2026.
