# CarSim Engineering Guide

Rendered pictures live in `render/src/main/res/drawable-nodpi/`. The scripts in `tools/art/` make them.

CarSim is a native Android game in Kotlin and Jetpack Compose. It is being rebuilt from the HTML version in `reference/html-game/`.

## Modules

| Module | Contents | May use |
|---|---|---|
| `sim/` | Parts, rivals, tracks and physics | Nothing else |
| `game/` | Career, story, symptoms, engine and race sessions, saves | `sim` |
| `render/` | Drawings, colors and the font | `game`, `sim` |
| `app/` | Screens, input, sound and storage | All of the above |
| `detekt-rules/` | Our own code rules | Nothing else |

`sim` and `game` contain no Android code. Their tests run in seconds without a phone, and a custom rule keeps it that way.

## Physics

A `Build` is one car: the option fitted in each category, and its `Tune`. Builds never change. Fitting a part or moving a setting makes a new one.

| Ask | Get |
|---|---|
| `EngineModel(build).point(...)` | One full-throttle point: torque, boost, mixture, knock, misfire, loads and damage |
| `Dyno.pull(build)` | A dyno sweep at the wheels |
| `Starting.startUp(build, celsius)` and `Starting.spark(build)` | Cranking, cold idle, and spark at each plug |
| `Driveline.shares(build)` | Power lost in each part of the driveline |
| `limitsOf(build)` and `effectiveTune(build)` | Which settings are unlocked, and the values in force |
| `build.fit(category, option)` | The car with a part fitted and its settings carried over sensibly |
| `Chassis.of(build)` | Cornering grip, balance, roll and load on each tire |
| `Races.run(build, track)` | A whole simulated race |
| `DragRace` | The hands-on drag race |
| `Races.odds(build, rival)` | The estimate behind the readiness meter |

Inside `sim`: `catalog` holds parts, rivals, presets and tracks. `engine`, `chassis` and `race` hold the physics. Numbers in the physics have names at the top of each file, so a value can be tuned without reading the formula.

## The game

`GameState` is the whole saved game: a career car, a sandbox car and how the player left the screens. It never changes. `GameViewModel.change { ... }` swaps in a new one and saves it.

| Package in `game` | What it does |
|---|---|
| `garage` | One car with its money, parts and wear. Buying, selling, undo, failures and repairs |
| `career` | Story jobs, which rivals are open, purses and the speed shop's bonuses |
| `faults` | `FaultFinder.check(build)` lists everything wrong with a car, in the player's words |
| `engine` | The live engine: key, starting, heat, wear, runs, recording and replay |
| `dyno` | One dyno pull in real time |
| `race` | `RoadRace` and `DragSession`, run one frame at a time |
| `save` | Reading and writing the save file |

**The live engine.** `EngineRoom` holds everything on the engine screen. `EngineControls` is what the player can do. `EngineLoop.tick(seconds)` moves it one frame and returns the wear to add to the car. Sounds are only asked for, as `SoundCue`. What they sound like is decided in `app`.

**The engine page.** `EngineStation` in `app/engine` owns the engine. Each frame it moves the engine on, adds the wear to the car and updates `EngineScreen`, which holds what the buttons show. `GameInput` handles the keyboard and gamepad.

**The parts shop.** `Garage` in `app/garage` holds what the shop shows and makes every purchase. `PartsMenu` and `PartPicker` draw it beside the running engine, so a fitted part shows at once. The same place holds the problem list, the tuning sliders (`Tuner`), deliveries (`Delivery`) and starting over (`Restarts`). `MenuKind` says which menu is open beside the engine.

**Saves.** The file is `career.json` in the app's private storage, with the original game's names and part numbers. Loading replaces anything missing or impossible and keeps the rest. A file that can't be read at all is kept as `career.unreadable.json`.

- Never rename a saved field, reorder part options or change an id.
- A new saved value needs a default, because older saves won't have it. Add it to `SaveWriter.kt`, `SaveReader.kt` and `SaveTest.kt`.

## Drawings

Drawings live in `render` and never decide anything. They draw the state they are given.

| Piece | What it does |
|---|---|
| `Pen` | Draws shapes, pipes and words. `pen.part(category) { ... }` marks what belongs to a part, so the part can be drawn again by itself to make it glow |
| `EngineDrawing` | One side of the engine: `FrontView`, `SideView` or `TopView`. `places` says where each part is, for labels |
| `EngineScene` | Everything the drawings need to know about one moment |
| `StageLayout` | Where the engine and gauges go for a given screen size |
| `EngineStage` and `RevGraph` | The two composables that the engine page shows |

Coordinates inside an engine drawing are the original's. Coordinates in gauges and graphs are in dp.

## How to add things

**The 3D view:** draw each part inside `part(category) { ... }` in `Iso*.kt` (or `CarView.kt`) and add its place to
`IsoView.places`. While a part is worked on, the rest fades
and that part is drawn again at full strength.

**A part's drawing:** draw it inside `part(category) { ... }` in each view where it can be seen, and add its place to `places`. `Build.colorOf(category)` gives the color of its level.

**A part option:** add a `PartOption` at the end of its category in `sim/.../catalog/`. Never put it in between, because saves store positions. Then update `docs/parts-and-rivals.md`.

**A part category:** add its numbers to `PartSpec.kt` or `DrivePartSpec.kt`, its options to a catalog file, and the category to the end of `Catalog.categories`.

**A rival:** add it to `SeriousRivals.kt` and to the list in `Rivals.kt`.

**A track:** add its corner points to `Tracks.kt` and to `Tracks.all`.

**A story job:** add it to the end of `Story.jobs`. Saves store the position.

**A fault:** add it to `Fault.kt`, and write how to recognize it in one of the files in `faults/`.

**A setting:** add it to `Setting.kt`, and its limits to `Limits.kt`.

## Values to replace for other engines and cars

| Fixed today | Where |
|---|---|
| Displacement of 2.389 L | `AirPath.kt` |
| Four injectors | `FuelSystem.kt` |
| Four plugs | `Starting.kt` |
| Firing order and idle speeds | `Cylinders.kt` and `EngineCar.kt` in `game/engine` |
| Weight of 1,245 kg plus driver | `Build.kt` |
| Wheelbase, track width and 55% front weight | `Chassis.kt` and `CorneringBody.kt` |
| Rear-wheel drive grip | `RaceStep.kt` and `DragRace.kt` |

## Outline for the electrical system

1. Add battery, alternator, starter and wiring categories.
2. Write the electrical model in a new `sim/.../electrics/` package: demand, alternator output by rpm, charge, and voltage at each test point.
3. Give `Conditions` a voltage that scales spark strength and fuel pump flow. At normal voltage, results must match today's.
4. Give `Starting.startUp` a voltage that scales cranking speed and time to catch.
5. Save battery charge and part wear for each car.
6. Add voltage to the gauges, the new symptoms, and the multimeter.
7. Test each fault: its symptom, its readings, and both clearing after the repair.

## Other folders

| Path | Contents |
|---|---|
| `config/detekt.yml` | Every code limit |
| `gradle/libs.versions.toml` | The version of every tool and library |
| `tools/reference/` | Records answers from the original game |
| `scripts/` | The documentation check and the emulator run |
| `.github/workflows/` | What GitHub runs on each push |
| `docs/engineering/` | A record of each stage of work |
| `docs/decisions/` | Why the big choices were made |

## Colors and text

Use `Palette` for every color and `Saira` for every text. Both are in `render`. Text is at least 13 sp.

## Devices to support

| Device | Shape | Input |
|---|---|---|
| Samsung Z Fold 7 | Narrow outer screen, nearly square inner screen | Touch |
| AYN Odin 3 | Small landscape screen | Gamepad and touch |
| Lenovo Android tablet | Large screen | Touch |
| Android Studio emulator | Any | Keyboard and mouse |

The oldest supported version is Android 10.
