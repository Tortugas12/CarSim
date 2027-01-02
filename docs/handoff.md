# Handoff

Read this first. Keep it short and current: replace old content, do not pile it up.

Last green commit: 26177ae0b50eb125f8ffceb5517dcb13af0d8117

## Current branch
`claude/friendly-einstein-86qtv8`, in draft [pull request 1](https://github.com/Tortugas12/CarSim/pull/1).
Only the owner merges it. `main` holds only the original game, license and readme.

## Done
- Stages 1 to 4 of the Android app.
- The owner's shared rules and checks (`AGENTS.md`, `docs/decisions/0004-shared-rules-and-checks.md`).
- Releases now start only when a merge changes `VERSION` (`chore-release-on-version-change`).

## In progress
- Getting the new checks to pass. Stage 5 has not been started.

## Next step: stage 5, the garage
**Done when:** a full buy, fit and tune loop works.

**Port from:** `reference/html-game/game/ui-panels.js` and `views.js`. For part close-ups, see `BEST_VIEW` in `ui-panels.js` and `SPAN` in `ui-screens.js`.

**To build:**
- The parts picker, previews and tuning sliders
- The problem list, and its demonstrations on the running engine
- The delivery crate
- The header: money, story job, undo, career or sandbox, and the menu

**Already there in `game`:** `garage/` (money, parts, undo, repairs), `career/` (story, bonuses), `faults/FaultFinder`, and `engine/Demonstrations`. Part previews, results after fitting and slider limits still need writing.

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
- The rule guard and the release workflow do not run until they are on `main`.
- The shared rules ask for animated transitions. Stages 1 to 4 have not been reviewed against that rule.

## Lessons that save time
- The engine screen never becomes idle. On a real device, `ActivityScenario` and Compose's test rule can wait forever, so `EngineOnAndroidTest` uses UiAutomator.
- In Compose tests the page's clock stands still. Call `game.engine.frame(seconds)` to move the engine.
- Emulator tests can't run on the cloud machine used so far. They run on GitHub, and the job log names each failing test.
- After a deliberate visual change, record the screenshots again and look at them.
- Emulators draw the engine slowly, without a graphics chip. Measure speed properly in stage 9, with a release build.
