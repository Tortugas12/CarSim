# CarSim Engineering Guide

The game is plain HTML, CSS and JavaScript, with no build step and no libraries. Open `game/index.html` in a browser to play. The bundle `carsim-bootstrap-v1.zip` holds the code, tests and documents, ready to commit to a new repository.

## Repository layout

| Path | Contents |
|---|---|
| `game/` | The playable game |
| `docs/` | These documents |
| `tests/` | Physics checks, career simulation and browser scenarios |
| `AGENTS.md` | Working rules for Claude, Antigravity and other agents |
| `CLAUDE.md` | Points to `AGENTS.md` |

## Files in the game

Scripts share one global scope and load in this order.

| File | Responsibility |
|---|---|
| `parts.js` | Every part, with price, trade-offs and physics numbers |
| `rivals.js` | Rival builds, tracks, purses and dialogue |
| `sim.js` | All physics, with no page code. Also runs in Node |
| `draw.js` | Canvas helpers, gauges, front engine view, axles and tracks |
| `views.js` | Side and top engine views, driveline, part art and delivery crate |
| `ui-state.js` | Shared state, saving, story jobs, symptoms and engine failure |
| `ui-sound.js` | Synthesized engine and effect sounds |
| `ui-panels.js` | Parts picker, problems, starting and page controls |
| `ui-stage.js` | Time bar, rpm graph, stage buttons and dyno pulls |
| `ui-race.js` | Chances, payouts, drag racing and race results |
| `ui-engine.js` | Key, starting, warm-up, runs, recording and replay |
| `ui-screens.js` | Gauges and the drawing of each page |
| `ui-main.js` | Input, navigation, gamepad and the main loop |

## Physics

A build is `{ parts, tune }`. `parts` holds an option number for each category, and `tune` holds the settings. Option 0 is always the stock part.

| Function in `Sim` | What it gives |
|---|---|
| `point(b, rpm, spool, temp, nos)` | One full-throttle operating point: torque, boost, mixture, knock, misfire, loads and damage |
| `pull(b)` | A dyno sweep with crank and wheel figures |
| `startup(b, T)` and `spark(b)` | Cranking speed, time to catch, cold idle and spark at each plug |
| `drive(b)` | Driveline efficiency, part by part |
| `limits(b)` and `effective(b)` | Which settings are unlocked, and the values in force |
| `swap(b, k, i)` | Fits a part and carries settings over sensibly |
| `chassis(b)` | Cornering grip, balance, roll and tire temperatures |
| `run(b, track, driver)` | A complete simulated race |
| `dragCar`, `leave`, `shiftUp`, `pass` | The hands-on drag race |
| `odds(b, rival)` | The estimate behind the readiness meter |

The engine view, dyno and races all read from this model. Keep it that way, so they always agree.

## Saved games

Progress is stored in the browser under `kitsune-demo-2`. Anything missing from an older save falls back to the stock part. Option numbers are saved, so new options are added at the end of a category and existing ones are never reordered or removed.

Step 3 introduces `kitsune-demo-3`, with the car and its engine stored separately. It converts from version 2 and leaves the old save untouched.

## Values to replace for other engines and cars

| Fixed today | Where | Replace with |
|---|---|---|
| Displacement of 2.389 L | `DISP` in `sim.js`, and the crank text in `ui-panels.js` | Engine table |
| Four injectors | `* 4 / 60` in `Sim.point` | Cylinder count |
| Firing order 1-3-4-2 | `SEQ` in `ui-engine.js` and `views.js` | Engine table |
| Four lamps, misfire records and plugs | `live` in `ui-state.js`, `toggleRun` in `ui-stage.js`, `drawEngine` in `ui-screens.js`, `Sim.spark` | Cylinder count |
| Weight of 1,245 kg plus driver | `Sim.mass` | Body table |
| Wheelbase, track width and 55% front weight | `Sim.chassis` | Body and drivetrain tables |
| Rear-wheel drive grip | `Sim.step` and `Sim.dragCar` | Drivetrain table |
| Firing pulses in the engine sound | `audio()` in `ui-sound.js` | Firing angles |

Put engine types in a new `engines.js`, bodies and drivetrains in `cars.js`, and the electrical model in `electrics.js`. Keep all three free of page code.

## Step 2 technical outline

1. Add `battery`, `alternator`, `starter` and `wiring` to `parts.js`, each with a healthy, worn or upgraded option as it suits the part.
2. Write `electrics.js` as pure functions: current demand, alternator output by rpm, battery charge, and voltage at each test point.
3. Give `Sim.point` a voltage input that scales ignition strength and fuel pump flow. At normal voltage, results must match today's.
4. Give `Sim.startup` a voltage input that scales cranking speed and time to catch.
5. Save battery charge and part wear per car.
6. Add voltage to the gauges, symptoms to `symptoms()`, and the multimeter to the Starting sheet.
7. Add a test for each fault: the symptom, the readings, and both clearing after the repair.

## Tests

Run `npm install` and `npx playwright install chromium` once. The physics and career checks need only Node.

| Command | What it checks |
|---|---|
| `npm test` | Stock power, every part, every rival, track times, cold starts |
| `npm run catalog` | Prints every preset and rival with power, loads and times |
| `npm run career` | Plays a simulated career and prints its pacing |
| `npm run test:general` | Locked tuning, old saves, sound, engine failure, gamepad, races |
| `npm run test:drag` | Drag races by touch, keyboard and gamepad |
| `npm run test:starting` | Key, cold start, spark test, runs, replay and holding an rpm |

Browser tests save screenshots in `tests/out/`. Look at them after a visual change, because they catch overlaps that the checks miss.

## Devices to support

| Device | Shape | Input |
|---|---|---|
| Samsung Z Fold 7 | Narrow outer screen, nearly square inner screen | Touch |
| AYN Odin 3 | Small landscape screen | Gamepad and touch |
| Lenovo Android tablet | Large screen | Touch |
| Windows desktop | Development | Keyboard and mouse |

Nothing may overflow sideways at 360 pixels wide, and no text may be smaller than 13 pixels.

## Updating the private demo

Claude can update the existing demo link from a session that has access to it. The link belongs to the Claude account that made it, so Antigravity cannot update it. Opening `game/index.html` locally works everywhere.
