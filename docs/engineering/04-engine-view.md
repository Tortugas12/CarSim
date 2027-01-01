# 04: Engine view

**Goal:** the running engine on the screen, looking and behaving as it does in the original.

## What was built
- The engine from the front, side and top, or all three at once. Every part changes its look with its level.
- A rev counter and four small gauges, and four lamps that show each cylinder firing.
- The rpm graph with power, torque and a colored bar for each problem. Dragging it sets a held rpm or looks back through a run.
- The ignition key, Hold rpm, Free rev, Run, Replay and the speed of time.
- The Starting menu, with three kinds of morning and the spark test.
- Parts that are failing glow red, and a label names the problem where it happens.
- The notice for a destroyed engine, and its rebuild.
- Keyboard: Space runs, K holds the starter, O turns the key. Gamepad: Start holds the starter, Select turns the key, the right trigger is the throttle, and the bumpers change pages.

## How it was tested
- `tools/reference/export-pictures.js` draws the original's three views in a browser, each in eight states. The Kotlin drawings are compared pixel by pixel. At most 1% of pixels may differ clearly, and the worst is under that.
- Screenshots of eight states of the page on four screen shapes, checked for cut-off, small or faint text.
- Tests press, hold, drag, type and use a gamepad, and check what reaches the engine and the saved game.
- On the emulators, a test outside the app plays in real time: a full run with replay, a cold start, a gamepad, and turning the screen while the engine runs.

## A mistake the emulator led to
- With a keyboard, Android gives the first button focus, and Space then pressed that button instead of running the engine. Our keys now come before the buttons, and Enter presses the focused one. `KeyboardTest` covers it.

## What the emulators taught
- `ActivityScenario` waits for an app to have nothing left to do. A running engine never does, so the test opens the app itself.
- Android keeps the first Space, Tab or arrow after a touch, to switch to keyboard control.
- The smallest screen shows less of a page, so a test should only look for what is visible there.

## Changed from the original
- On wide screens all buttons are on the right, under the graph. On a handheld this leaves room for the engine.
- A thin light edge around the front intercooler is now dark. In the original it was left over from the part drawn before it.
- After the app is closed with a destroyed engine, it is still destroyed. The original forgot until the next run.

## Worth knowing
- The engine is redrawn in every frame, but the buttons only when something they show has changed. `EngineScreen` holds just that.
- Compose's test tools hold the page's clock still. That is why those tests call `frame` themselves, and why the emulator test uses UiAutomator, a free library from Google.

## Known gaps
- Right after a touch, the first Space press only switches Android to keyboard control. The second one runs. This is how Android treats Space, Tab and the arrows in every app.
- Sound comes in stage 8.
- Part close-ups, previews, the problem list and its demonstrations come with the garage in stage 5.
- The held rpm can only be changed by touch or mouse so far.
