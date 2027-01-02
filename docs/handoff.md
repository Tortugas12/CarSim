# Handoff

Read this first. Keep it short and current: replace old content, do not pile it up.

Last green commit: 16c25aced731f443ead0707c254d10b82c668ae2

## Current branch
`fix-speed-slider`, version 0.8.1. Pull requests 1 to 3 are merged.

## Done
- Stages 1 to 4 and the shared rules are merged into `main`.
- Emulator tests skip pull requests that do not touch the app (`chore-skip-emulators`, pull request 6).
- Stage 5, the garage, is built on `feat-garage` (`docs/engineering/05-garage.md`).
- Only merging a `release-` branch publishes a release (`chore-release-on-version-change`).

## In progress
- A UI overhaul before stage 6, approved by the owner. First this slider fix, then mockups for the owner to approve.
  No app code for the new design until they do.

## Next step
The owner is reviewing the mockups (claude.ai artifact "CarSim cockpit redesign", private to the owner). They liked
the layout and asked for: the worked-on part highlighted, an animated isometric view replacing "All" that opens when
choosing parts or tuning, parts pulled out of a see-through engine, a whole-car view for chassis settings, tap a part
to open it, and a before-change line on the graph. Build the new layout first, the 3D view as its own step.

## The stages after that

| Stage | What | Port from | Done when |
|---|---|---|---|
| 6 | Dyno, gearbox and suspension | `ui-stage.js`, `ui-screens.js` | All pages are complete |
| 7 | Racing: drag by hand, road courses, readiness, payouts | `ui-race.js` | Every rival can be raced by touch, keyboard and gamepad |
| 8 | Sound: live engine sound and effects | `ui-sound.js` | Misfires, cranking and slow motion change the sound in tests |
| 9 | Full check: speed, accessibility, device layouts, feature comparison | All | A parity checklist is complete and an APK is ready |

Each stage ends with green checks, tests, screenshots that were looked at, emulator tests, a record in `docs/engineering/`, and updates to the changelog and roadmap. Do not start one until the one before is green.

## At the end of stage 9, tell the owner
- The list of things to playtest on the Z Fold 7, Odin 3 and Lenovo tablet.
- The repository is public. The license forbids reuse, but anyone can read the code.
- Progress in the HTML game does not carry over to the app.
- Keeping progress between test builds needs a signing key. `docs/testing.md` has the steps.

## Known problems and what was not tested
- Nothing has run on the owner's real devices.
- The pull request for this branch needs the owner's labels `test-change-approved` (the header, engine view and an emulator test
  changed) and `guard-change-approved` (the emulator audit changed).
- The shared rules ask for animated transitions. Stages 1 to 4 have not been reviewed against that rule.

## Lessons that save time
- The engine screen never becomes idle. On a real device, `ActivityScenario` and Compose's test rule can wait forever, so `EngineOnAndroidTest` uses UiAutomator.
- In Compose tests the page's clock stands still. Call `game.engine.frame(seconds)` to move the engine.
- Emulator tests can't run on the cloud machine used so far. They run on GitHub, and the job log names each failing test.
- After a deliberate visual change, record the screenshots again and look at them.
- Emulators draw the engine slowly, without a graphics chip. Measure speed properly in stage 9, with a release build.
