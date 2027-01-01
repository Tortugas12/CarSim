# 01: Android foundation

**Goal:** an app that opens, and checks that can be trusted, before any game code is moved.

## What was built
- Five modules, with the one-way dependencies described in the engineering guide.
- The app frame: header, page area and bottom bar with the five pages.
- Colors from the original, and its font bundled so that the app works offline.
- Four code rules of our own: file length, Compose function length, no Android in the core, and no unexplained suppressions.
- Two GitHub workflows, **Checks** and **Emulator**.

## How it was tested
- Each of our code rules has tests for what it must and must not catch.
- The layout checks are tested against text that is too small, too wide or cut off.
- The documentation check is tested in a throwaway repository.
- Screens were drawn at four sizes: phone, unfolded Fold, handheld and tablet.

## Worth knowing
- Compose's `hasVisualOverflow` reports short text in a wide row as cut off. `LayoutChecks.kt` measures the lines instead.
- Compose 1.13 needs Android SDK 37.1 to build. The phone does not need it.

- Maven Central refuses some large test downloads with error 429, both locally and on GitHub. The build asks Google's official mirror first. The setting is in `settings.gradle.kts` and `app/build.gradle.kts`.

## Known gaps
- The pages are empty.
