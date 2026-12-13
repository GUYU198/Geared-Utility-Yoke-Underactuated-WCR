# UI Design Rationale

## 1. Design Goal

The control interface must be readable at a glance and operable with one thumb while the operator watches the vehicle. The guiding principles are:

1. **Low cognitive load** — direction should be understood without reading sentences.
2. **Thumb-first layout** — all controls fall inside one comfortable reach zone.
3. **Fail-safe interaction** — emergency stop is visually separated and requires confirmation.
4. **Consistent feedback** — every press produces visual and haptic acknowledgement.

## 2. Nine-Grid Layout

```text
┌─────────┬─────────┬─────────┐
│   ↖    │    ↑    │    ↗    │
│ forward │ forward │ forward │
│  left   │         │  right  │
├─────────┼─────────┼─────────┤
│   ↺    │  STOP   │   ↻     │
│ pivot  │  latch  │ pivot   │
│  left  │         │  right  │
├─────────┼─────────┼─────────┤
│   ↙    │    ↓    │    ↘    │
│ back   │  back   │ back    │
│  left  │         │  right  │
└─────────┴─────────┴─────────┘
```

The outer eight cells use arrow symbols rather than Chinese words. This removes dense text from the primary interaction zone and keeps direction recognition purely geometric.

## 3. Direction Mapping

| Cell | Direction enum | Throttle | Steer | Motion type |
|---|---|---:|---:|---|
| Top | `FORWARD` | +speed | 0 | Straight forward |
| Bottom | `BACK` | -speed | 0 | Straight reverse |
| Top-left | `FORWARD_LEFT` | +speed | -0.7 × speed | Travelling turn |
| Top-right | `FORWARD_RIGHT` | +speed | +0.7 × speed | Travelling turn |
| Bottom-left | `BACK_LEFT` | -speed | -0.7 × speed | Travelling turn |
| Bottom-right | `BACK_RIGHT` | -speed | +0.7 × speed | Travelling turn |
| Middle-left | `LEFT` | 0 | -speed | Pivot left |
| Middle-right | `RIGHT` | 0 | +speed | Pivot right |
| Centre | `NONE` | — | — | Reserved for STOP |

The firmware performs arcade mixing:

```text
left wheel  = throttle + steer
right wheel = throttle - steer
```

The diagonal cells use a 70% steering ratio so both wheel outputs keep the same sign. This preserves forward or reverse travel during a turn instead of degenerating into a pivot.

## 4. Visual Language

- **Background:** pure black `#000000`.
- **Cells:** neutral dark greys, arranged in an alternating checker pattern.
- **Active cell:** light grey with dark text for immediate press confirmation.
- **STOP:** red `#FF7272`, darkening to `#FF4D4D` while pressed.
- **Corner radius:** large rounded rectangles to keep the layout soft and avoid sharp visual corners.

The style is inspired by a dark minimal UI reference package. No reference page structure or component code was copied.

## 5. Interaction States

1. `ACTION_DOWN` on an outer cell selects that direction and emits a command.
2. `ACTION_MOVE` into another cell changes the active command immediately.
3. `ACTION_UP` or `ACTION_CANCEL` emits a release command and returns to neutral.
4. `ACTION_DOWN` on STOP triggers a confirmation dialog before clearing the latch.
5. All controls call `performHapticFeedback(VIRTUAL_KEY)`, respecting system haptic settings.

## 6. Safety Considerations

- Releasing any directional cell sends `MODE_STOP` immediately rather than waiting for the firmware timeout.
- STOP uses `MODE_ESTOP` and remains latched until the user explicitly confirms "Clear Fault".
- During an emergency latch, the app keeps sending `MODE_ESTOP` and ignores direction input, matching the firmware rule that only an explicit `MODE_STOP` releases the latch.
