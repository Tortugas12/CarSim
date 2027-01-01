# 03: Game logic and saving

**Goal:** everything the game decides, in Kotlin and without any screens, so the later stages only have to draw it.

## What was built
- The career: money, parts owned, the story, open rivals, purses, bonuses, failures and repairs.
- The list of problems a car can have, with symptom, cause and the parts that fix it.
- The live engine: key, cold starts, warm-up, runs, holding an rpm, recording, replay and fault demonstrations.
- Dyno pulls, road races and hands-on drag races, each run one frame at a time.
- Saving to the device. In the app, only the open page shows this so far.

## How it was tested
- A new tool runs the original game's code without a browser and records what it does. The Kotlin version repeats the same actions and must give the same numbers and the same words. `docs/testing.md` lists what is covered.
- Separate tests cover the shop, the ladder, debt, undo and both garages.
- Save tests cover a full round trip, a save written by the original game, damaged values, a half-written file and a device that can't save.
- The emulators close the app and reopen it on the saved page.

## Mistakes the recordings caught
- Cold-engine wear used the temperature from after the frame instead of before it.
- A destroyed engine stopped in place instead of spinning down.
- The rival's time in a drag race was off by a few millionths of a second, from ending one frame early.

## Worth knowing
- Wear changes many times a second. `GameState.withWear` skips the story check and the save for that reason.
- A demonstration, a preview and holding an rpm never wear the engine.
- kotlinx.serialization reads and writes the save. It is free and made by the makers of Kotlin.

## Known gaps
- Part previews, fitted-part results and slider limits come with the garage in stage 5.
- The readiness comparison before a race comes in stage 7.
