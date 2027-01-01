# Changelog

The newest changes come first.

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
