# Handoff

Read this first. Keep it short and current: replace old content, do not pile it up.

Last green commit: 4dd2e51

## Current branch
`fix-exit-replay`, version 0.9.1.

## Done
- Stages 1 to 5 and the cockpit design (pull requests up to 8) are merged into `main`.
- A replay has an Exit replay button (pull request open). On phones the replay buttons sit over the bottom of the engine.

## In progress
- Blender artwork on `feat-rendered-art`: gauges and ignition key first, then the 3D engine.

## Next step
The owner asked that every drawing become a picture rendered in Blender: all engine views, the whole car, parts,
the crate, gauges, and the ignition and key. Text, buttons and graphs stay in code. Draft renders were shown and the
engine and dash drafts await the owner's answer. The draft scripts were not committed.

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
- The shared rules ask for animated transitions. Stages 1 to 4 have not been reviewed against that rule.

## Lessons that save time
- The engine screen never becomes idle. On a real device, `ActivityScenario` and Compose's test rule can wait forever, so `EngineOnAndroidTest` uses UiAutomator.
- In Compose tests the page's clock stands still. Call `game.engine.frame(seconds)` to move the engine.
- Emulator tests can't run on the cloud machine used so far. They run on GitHub, and the job log names each failing test.
- After a deliberate visual change, record the screenshots again and look at them.
- Emulators draw the engine slowly, without a graphics chip. Measure speed properly in stage 9, with a release build.
