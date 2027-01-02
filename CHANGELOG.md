# Changelog

The newest changes come first.

## 0.10.0
- The 3D view, the gauges and the ignition key are now rendered pictures. This is the first part of replacing the drawings.

## 0.9.1
- A replay has its own Exit replay button, next to Play and Pause, to go back to the engine as it was.

## 0.9.0
- The engine page is rebuilt around the engine: a car key with OFF, ACC and IGN positions (hold IGN to start), separate Run and Stop buttons, separate Play
  and Pause buttons for replays, a time button, a Drive
  panel for holding rpm, free revving and starting, and the gauges and graph beside the engine on wide screens.
- Pages are on a side rail or a bottom bar. Dot's message and your savings sit behind the goal button, and Undo,
  Sandbox and restarting are in the menu at the top.
- A new 3D view shows the whole engine and replaces All. It opens by itself while you choose parts or tune, and the
  part you are working on stays solid while everything else turns see-through.
- Tap a part on the engine to open its shop page.
- Chassis settings show the whole car. Tuning draws wheel power before and after your change.
- The parts shop has a tab for each part of the engine.

## 0.8.2
- A new dark cockpit look begins: new colors, rounder buttons that are all one height, a proper close button, a
  switch for the Tune tabs, round slider knobs with a red trail, and a clear ring around whatever a keyboard or gamepad is on.

## 0.8.1
- The speed of time and tuning sliders now move under your finger.

## 0.8.0
- Emulator tests are skipped on pull requests that do not touch the app.
- A parts shop for the engine: buy, fit, sell and save up for parts, each with its own drawing.
- Pick a part to see it on the engine and read a rough guess of what it would change, before paying.
- The story so far, what you are saving for, restarting a career and ready-made sandbox cars.
- Big parts arrive in a crate, and every new part shows what it really changed.
- Tune the engine, gearbox and suspension with sliders, from the new Tune button on the engine page.
- See what is wrong with the car, ask Dot why, and have the engine show you the problem in slow motion.
- Money, Undo and the career or sandbox switch are at the top of every page.
- The emulator check now fails only for CarSim's own crashes and freezes.

## Shared rules and checks
- All coding agents now follow one stricter rule set in `AGENTS.md`: branch names, version numbers, tests,
  interface polish and what must happen before a pull request.
- Every pull request now builds a signed release app as well as a debug app to test with.
- GitHub now also scans for committed passwords, guards the rules on pull requests, publishes a release when a
  `release-` branch is merged, and plays the app on two more screen shapes.
- The version number now lives in the `VERSION` file.
- A release is now published only by merging a `release-` branch. Pull requests build an app to test with.
- The emulator check fails only for CarSim's own crashes and freezes, not for other apps on the emulator.

## 0.7.0, in progress: native Android app

- Started the Android app in Kotlin and Jetpack Compose. It opens, shows the workshop frame and switches between the five pages.
- Moved all parts, rivals, tracks and physics to Kotlin. Every result matches the original game.
- Added a simple dyno for the five ready-made cars.
- Moved the career, story, shop rules, problems, engine behavior and races to Kotlin. They match recordings of the original game.
- Added the engine page: the running engine from three sides, gauges, the rpm graph, the ignition key, runs, replay, slow motion and cold starts. It works by touch, keyboard and gamepad.
- Added saving. The app reopens on the page you left, and a damaged save never stops it from starting.
- Added size limits for files, classes and functions that fail the build.
- Added automatic checks on GitHub, including play-throughs on three emulated devices.

## 0.6.0: original HTML game

- The complete game in HTML and JavaScript, kept in `reference/html-game/`.
