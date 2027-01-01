# 02: Physics and a simple dyno

**Goal:** the same physics as the original, in code that is easy to read and change.

## What was built
- The whole physics model in `sim`, split by subject. Every number in a formula has a name.
- The parts, rivals, presets and tracks, converted by script so that nothing was retyped.
- A dyno page for the five ready-made cars. It proves the path from physics to screen, and stage 6 replaces it.

## How it was tested
- 461 cars recorded from the original are compared with the Kotlin version: limits, engine points, dyno pulls, cornering, cold starts, races on all five tracks, drag races with deliberate mistakes, odds and time lost. All match to about nine digits.
- A simulated career takes the same 43 races, beats the same seven rivals and spends the same $64,465.
- The emulators run the dyno and expect the same 117 wheel horsepower.

## Worth knowing
- `clamp` is not `coerceIn`. Some limits can arrive in the wrong order, and `coerceIn` would crash.
- The first dyno page had an invisible label and a graph with no height, and every check passed. The layout checks now look at real contrast and at the size of drawings.
- In a scrolling page, a drawing needs a fixed height. A minimum height is not enough.
- Tap ripples run in real time even when a test's clock is stopped. They made the saved pictures fail at random, so tests turn them off.
- The emulators' pictures can't be opened from a Claude cloud session unless its network settings allow GitHub's file storage. Logs can be read.

## Known gaps
- The reference covers the physics only. Game rules come in stage 3.
