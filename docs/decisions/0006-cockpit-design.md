# 0006: A modern cockpit design

Date: 2027-01-02

## Context
The owner found the app sloppy: too many buttons, mismatched sizes, and a design that hid how deep the game is.
Mockups were made on a private page, "CarSim cockpit redesign", and the owner approved them.

## Decision
- Near-black layers, thin lines, one red accent. Amber for warnings and previews, teal for cooling and air.
- One control height (48 dp), one family of rounded corners, Saira throughout.
- The engine page leads with the engine and one Run button. Everything else is one tap away.
- The tablet is designed first; Fold, phone and handheld follow from it.
- An animated isometric "3D" view replaces "All" and opens when choosing parts or tuning. The part being worked on
  is highlighted and lifts out of a see-through engine. Chassis settings show the whole car. Tapping a part opens it.
- Tuning shows the power from before the change as a faint line.
- Icons are our own line drawings, as in the mockups, so no icon library is added.

## Consequences
- The layout is built first, with highlighting in the current views, and the 3D view as its own step after it.
- It is a fixed-angle drawing in code, not real 3D.
- Most saved screen pictures change with each step.
