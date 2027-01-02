# Stage 5: the garage

In progress on the branch `feat-garage`.

## Built so far
- **The parts shop**, opened with **Parts** on the engine page. Every engine shelf in the original's five groups,
  then the parts on one shelf, cheapest first, with tier, numbers, what it helps and what it strains.
- **Buy, fit, sell and save for.** In the sandbox everything is already owned.
- **Part drawings** on every shelf and card, ported from the original into `render/parts/`.
- **Previews:** picking a part shows it on the running engine, marked **Preview**, without wearing it. Under it,
  Dot's guess says roughly what it would change. The guess is worked out off the main thread (`game/garage/Guess.kt`).
- **Problems:** a button in the corner of the engine view counts what is wrong and opens the list. Each problem
  says what you notice, and Dot explains why when asked, with the shelves that would cure it. **Show me** holds the
  engine where it happens, slowed down and harmless, then returns to the list.
- **Tune:** a button on the engine view opens every tuning slider, in Engine, Gearbox and Suspension groups. A
  locked one says which part it needs and opens that shelf. A drag counts as one change to undo. See
  `docs/decisions/0005-tune-button.md`.
- **Delivery and results:** a part from $700 up arrives in a crate, which takes the place of the page until it is
  bolted in. Every purchase then shows what really changed, and for a big engine part, how much of it is still held
  back and by what (`game/garage/Results.kt`, worked out off the main thread).
- **Story and money:** the job banner shows who is talking and the goal. A new job starts open. The saving-up
  bar fills as money comes in. The shop ends with restarting the career (asked twice), or in the sandbox, ready-made
  cars to start from.
- **Header:** money, **Undo** and the career or sandbox switch, on every page.
- **Shared motion** in `app/ui/Motion.kt`: content settles in, and shelves give when pressed.

## Where it lives
- `game/garage/SpecText.kt` and `PartGroups.kt`: words and grouping, with no Android code.
- `render/parts/`: `PartPicture` draws any part of any shelf, including the driveline and chassis ones not sold yet.
- `app/garage/`: `Garage` (what the shop shows and does), `Header`, `PartsMenu`, `PartPicker`.

## Waiting for later stages
- The results after a big part do not run a dyno pull (dyno page, stage 6).
- The 150 and 225 whp story jobs need a dyno pull on the player's car, so the story stops there until stage 6.
- Rival races, which the story asks for, arrive in stage 7.

## Tested
- `PartsMatchOriginalTest` compares all 476 part drawings with the original's, made by
  `tools/reference/export-part-pictures.js`. It fails when a drawing is changed on purpose.
- `SpecTextTest`, `GarageTest`, `GuessTest`, `TuningTest` and `ResultsTest` for the rules.
- `PartsPageTest`, `ProblemsPageTest`, `TuneMenuTest`, `DeliveryTest` and `CareerScreenTest` on four screen shapes,
  with pictures looked at.
- Not tested: the animations have not been watched, and nothing has run on a real device.

## Changed from the original
- The results stay until closed with OK, and show for small parts too. The original's small notice left after
  five seconds, and a big part went to the dyno to run a pull, which waits for the dyno page.
- The problem button does not change to "Why? ..." while a fault is happening.
- Opening a shelf from a problem and going back leads to all shelves, not back to the list.
- A problem has no "Tune timing" button yet.
- A quarter-mile change under 0.05 s reads "Slightly quicker" or "Slightly slower". The original showed "0".
- The buttons for a part open inside its card, not in a bar at the bottom.
- Tuning is one menu behind a button, not on the Dyno, Gearbox and Suspension pages.
- The story banner and savings show on the Engine page only. The original showed them everywhere, but on a small
  phone they pushed the Dyno page's result off the screen. Revisit when the Dyno page is built (stage 6).
- On a short screen the story goal and the savings sit in the header instead of on their own rows.
