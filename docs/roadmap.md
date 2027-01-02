# CarSim Roadmap

Set on 2027-01-01. CarSim is a working title for an offline Android game about building, tuning, diagnosing and racing cars. The current work is the move from HTML to a native Android app. The electrical system comes next.

The original is playable as the [Tuning garage demo](https://claude.ai/artifact/KHMenZ8iHgYH1gsfGHwtCr), which is private to you, or by opening `reference/html-game/game/index.html`.

## Order and status

| Step | What | Status |
|---|---|---|
| 1 | Time, key and cold start | Built. Waiting for a playtest on real devices |
| A | Native Android app | In progress |
| 2 | Electrical system and diagnosis | Next |
| 3 | Custom cars and the garage | Planned |
| 4 | Road course racing by hand | Planned |
| 5 | Used cars and engine swaps | Planned |
| 6 | The remaining engine types | Planned |
| Later | Story expansion, 3D | Undecided |

Each step is one playable update, followed by feedback before the next begins. A step that grows too large gets split.

## Step A: Native Android app

Rebuild everything listed under "Already built" in Kotlin, in stages. Each stage must pass every check, including the emulators, before the next begins.

| Stage | What | Status |
|---|---|---|
| 1 | Android foundation and automatic checks | Done |
| 2 | Physics and a simple dyno | Done |
| 3 | Game logic and saving | Done |
| 4 | Engine view | Done |
| 5 | Garage: parts, tuning and problems | Built, waiting for your review |
| - | New cockpit design (before stage 6) | Built, waiting for your review |
| 6 | Dyno, gearbox and suspension | Planned |
| 7 | Racing | Planned |
| 8 | Sound | Planned |
| 9 | Full check against the original | Planned |

**Done when:** everything in the original works in the app, and you have played it on your own devices.

## Already built

This describes the original HTML game.

- Animated engine from the front, side and top, with 36 part categories and 148 options
- One physics model behind the engine view, the dyno and every race
- Live part previews, and tuning settings that unlock when a supporting part is fitted
- Problems shown on the engine first, with the cause explained on request
- Dyno with crank and wheel power, driveline losses, gearing, suspension geometry and alignment
- Hands-on drag racing with launch, shifts and nitrous
- A readiness estimate before every race
- Career with eight rivals, and a sandbox where parts are free
- Ignition key, cold starts, spark test, full-speed runs and slow-motion replay

## Step 2: Electrical system and diagnosis

**New parts:** battery, alternator, starter, and wiring and grounds. Fuel pumps, ignition, fans and the engine computer each draw current.

**How it works:** the battery drains and charges. Voltage affects cranking speed, spark strength and fuel pump flow. A weak alternator can therefore cause a high-rpm misfire or a lean mixture.

**Symptoms to recognize:**

| What the player notices | What it can point to |
|---|---|
| Rapid clicking | Battery too low to hold the starter engaged |
| Single click | Starter, or a bad connection to it |
| Slow crank | Weak battery, bad ground or a cold engine |
| Cranks but won't fire | No spark or no fuel |
| Starts, then dies | Alternator not charging, with a drained battery |
| Dim gauges, misfires at high load | Voltage falling because demand exceeds the alternator |

**Multimeter:** test points at the battery, alternator, starter, ground, coil and fuel pump. Each can be read with the key off, on, cranking or running.

**Wear:** parts age with use and give warning signs before they fail. Nothing breaks at random.

**Done when:** every fault gives its expected symptom and readings, fixing it clears both, and a player can find the cause with the meter alone.

## Step 3: Custom cars and the garage

- **Builder:** choose engine, body and drivetrain, with a live preview.
- **Bodies:** coupe, sedan and sports. They differ in weight, size, balance, center of gravity and drag.
- **Drivetrains:** front, rear and all-wheel drive. They differ in launch grip, power loss, weight and understeer.
- **Engines at this step:** the inline-four in two or three sizes, plus the inline-six.
- **Garage:** own several cars, each with its own parts, tune, wear and faults. Money and career progress are shared.
- **Existing saves:** the current car becomes the first one in the garage.
- **Rivals:** the same people, with varied engines and drivetrains.

**Done when:** every combination gives believable power, acceleration, lap times and prices, and old saves load with nothing lost.

## Step 4: Road course racing by hand

- The car steers itself. The player controls gas, brake and shifts, with automatic shifting as an option.
- Entering a corner too fast runs wide. Going too slow loses time. Braking late overheats the brakes.
- Suggested braking points can be turned off.
- Results show the time lost in each corner against the best the car can do.

**Done when:** a well-tuned suspension is something you can feel, and a careful driver beats a careless one in the same car.

## Step 5: Used cars and engine swaps

- **Listings:** cheap cars with a description, a few clues and hidden faults. You can inspect before buying, and the price reflects only what is known to be wrong.
- **Swaps:** any engine goes in any car, with mounts and wiring to pay for. The gearbox, driveshaft, axles and cooling keep the limits of the car's original engine, so a big swap needs supporting parts.

**Done when:** a bargain can turn out well or badly, and the clues were there either way.

## Step 6: The remaining engine types

Order, from simplest to most complex: flat-four (H4), V6, V8, V10, V12. Release one or two at a time. Each needs its own firing order, sound, drawings from three sides, sizes, weight and balance pass.

## Open decisions

| Question | Needed by |
|---|---|
| Do cold cranking time and the starter sound feel right, and is the replay easy to use? | Before step 2 |
| Are the green launch and shift zones too easy or too hard? | Before step 4 |
| Final name and app ID, and whether the repository stays public | Before any release |
