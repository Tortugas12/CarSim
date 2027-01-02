# Stage 06: The cockpit design

The owner approved the mockups and the reasons are in `docs/decisions/0006-cockpit-design.md`. It is built before
the dyno, gearbox and suspension pages, and later records are numbered after this one.

## Steps
| Step | What | State |
|---|---|---|
| 1 | Colors, control sizes, corners, close button, segmented switch, slider, focus ring | Built |
| 2 | Frame and engine page: side rail, Run button, drive panel, time chip, goal chip, gauges | Next |
| 3 | Garage screens, with the worked-on part highlighted | Planned |
| 4 | Animated 3D view, whole-car view, tap a part, before-change line | Planned |
| 5 | Polish from the owner's notes | Planned |

## Step 1
- Shared sizes are in `app/ui/Tokens.kt`. Every control is 48 dp high, checked by `ControlSizeTest`.
- `focusRing` marks the focused control. It has not been tried with a real keyboard or gamepad.
- The story banner, header and damage card took the new colors. Their layout changes in step 2.
- Not tested: animations were not watched, and nothing ran on a real device.
