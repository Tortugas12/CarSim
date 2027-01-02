# Stage 06: The cockpit design

The owner approved the mockups and the reasons are in `docs/decisions/0006-cockpit-design.md`. It is built before
the dyno, gearbox and suspension pages, and later records are numbered after this one.

## Steps
| Step | What | State |
|---|---|---|
| 1 | Colors, control sizes, corners, close button, segmented switch, slider, focus ring | Built |
| 2 | Frame and engine page: side rail, Run button, drive panel, time chip, goal chip, gauges | Built |
| 3 | Garage screens, with the worked-on part highlighted | Built |
| 4 | Animated 3D view, whole-car view, tap a part, before-change line | Built |
| 5 | Polish from the owner's notes | Waiting for the owner's notes |

## Step 1
- Shared sizes are in `app/ui/Tokens.kt`. Every control is 48 dp high, checked by `ControlSizeTest`.
- `focusRing` marks the focused control. It has not been tried with a real keyboard or gamepad.
- The story banner, header and damage card took the new colors. Their layout changes in step 2.
- Not tested: animations were not watched, and nothing ran on a real device.

## Steps 2 to 4
The owner asked for the remaining steps in one go, so they share one pull request.

- `CarSimApp` chooses a rail or a bar. `engine/Controls.kt` holds the controls, and `engine/Around.kt` says what a
  menu does to the drawing: the view, the part to light up, and whether the whole car is shown.
- The 3D view is drawn by `IsoView` (`Iso*.kt` in `render`) and the whole car by `CarView`. Both are
  `EngineDrawing`s, so problems, highlighting and taps work the same way in every view.
- The saved id of the 3D view is still `all`.
- The before-and-after graph in Tune uses `Dyno.pull`, the same function as the dyno.
- `CockpitTest` keeps the closed engine page to eleven buttons on an upright tablet.
- Not tested: animations were not watched, nothing ran on a real device, and no gamepad was tried.
- After trying it, the owner asked that the part in hand light up without moving, that Run, Stop, Play and Pause
  be separate buttons, and that the key have OFF, ACC and IGN positions. `engine/KeySwitch.kt` draws the key.
  `Key.Acc` stops the engine like Off and powers the gauges, which are dim when the key is off.
- The owner then asked for see-through instead of highlighting: while a part is chosen, the drawing is shown faintly
  and the chosen part is drawn again at full strength (`engine` in `EngineStage.kt`).
- Known gaps: the 3D and car drawings are simple shapes, and the engine is small on very short screens.
