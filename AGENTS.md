# Working rules for CarSim

This file is the single source of rules for every coding agent, including Claude and Antigravity.

CarSim is a native Android game in Kotlin and Jetpack Compose. Before you start, read:

- `docs/handoff.md`: where the work stopped and what to do next
- `docs/roadmap.md`: what comes next
- `docs/game-design.md`: how the game should feel
- `docs/engineering-guide.md`: how the code is organized
- `docs/testing.md`: how to run the checks
- The newest file in `docs/engineering/`: what was done last, and its known gaps

## Before changing anything
- Work on the current roadmap step only. Stop for feedback when it is playable.
- Plan larger changes with the owner before editing.
- Explain things plainly. The owner knows cars well and has little programming experience.
- The budget is zero. Suggest free tools only.
- Start each piece of work on its own branch from `main`.

## A branch is complete only when the documentation is
Before you hand over any branch, update all of these in that same branch:

1. `CHANGELOG.md`: what changed, in plain language.
2. `docs/engineering/`: the record for this piece of work. Add a new numbered file for a new roadmap step.
3. `docs/roadmap.md`: the status of the step, and what is next. Also `docs/handoff.md`: where things stand now.
4. Every other document the change made wrong: `README.md`, `docs/engineering-guide.md`, `docs/testing.md`, `docs/game-design.md` and `docs/parts-and-rivals.md`.
5. `docs/decisions/`: a short record for any choice that would be hard to undo.
6. This file, if a rule changed.

GitHub fails a branch that changes code without updating the changelog and `docs/`. That check can't tell whether the documents are right, so read them again yourself.

## Code
- `sim` and `game` are plain Kotlin. They never use Android or Compose.
- Dependencies go one way: `app` uses `render`, which uses `game`, which uses `sim`.
- `render` draws what it is given and makes no game decisions.
- The engine view, dyno and races must all use the same physics functions.
- Add part options at the end of a category. Never reorder or remove them, because saves store their numbers.
- Old saves must keep loading with parts, tune and money intact.
- Keep heavy physics off the main thread.
- Add a library only when it is free and well maintained, and record why in `docs/decisions/`.
- `reference/html-game/` is the original game, kept for comparison. Do not edit it.

## Size limits
The build fails past these. They live in `config/detekt/detekt.yml`.

| What | Limit |
|---|---|
| File | 300 lines |
| Class | 200 lines |
| Function | 40 lines, or 60 for Compose functions |
| Functions in a file or class | 15 |
| Complexity of a function | 10 |
| Nesting | 4 levels |
| Parameters | 6, not counting ones with defaults |
| Line | 120 characters |

- When you reach a limit, split by responsibility. Do not raise the limit and do not add a baseline file.
- A `@Suppress` needs a `// Reason:` comment next to it. Treat it as a last resort.

## Interface
- No sideways overflow at 360 dp wide, and no text under 13 sp.
- Support touch, keyboard and gamepad for every action.
- Problems show on the engine first. Causes are explained on request.

## Checks before handing over
- `./gradlew detekt test verifyRoborazziDebug lintDebug` passes.
- You have looked at the screenshots that changed.
- Both GitHub workflows are green, including the emulators.
- New behavior has a test, and that test fails without the change.
- Say what was not tested, especially real devices and sound.

## Never
- Commit signing keys, passwords or tokens.
- Skip, disable or weaken a test to make a check pass.
