# CarSim Game Design

CarSim is a puzzle game about real car building. Every upgrade should solve one problem and expose the next. The player wins through the car they built, how they tuned it and how well they drive it.

## Rules that always hold

- **Parts must interact.** A part that affects nothing else does not go in.
- **Power is calculated.** Parts never carry a flat horsepower bonus.
- **Symptoms come first.** The player sees and hears the problem. The cause is explained only when asked.
- **Failures warn first.** Ignoring a warning can destroy the engine, and a rebuild costs money.
- **Faults have a reason.** They come from wear or from the player's choices.
- **Tuning is earned.** A setting stays locked until a part that makes it adjustable is fitted.
- **Losing pays nothing.** Beating the same rival again pays less the easier the win is.
- **Readiness is visible.** Before a race, the player can tell whether they are behind, close or far ahead.
- **Big upgrades feel big.** Saving for a part, its delivery and its first run are all moments.
- **No money grab.** No ads, paywalls, microtransactions, loot boxes or timers. The game is single-player and works offline.

## Who it is for

It is built first for its creator, a car enthusiast, with release as an option. It should satisfy people who know what knock and caster are, and still let a newcomer learn by trying things.

## The loop

1. Race a rival and earn money.
2. Find what holds the car back, from symptoms, the dyno and the race report.
3. Preview parts on the running engine, then buy or save up.
4. Tune what the new part unlocked.
5. Deal with the next weak link it exposed.

**Example chain:** a turbo outruns the injectors. Larger injectors allow more boost, and the engine starts to knock. Better fuel or lower compression cures the knock, and the clutch slips. A stronger clutch holds, and the tires spin.

## Engine view

- With no menu open, the whole engine is shown with its gauges and rpm graph.
- Choosing a part or changing a setting switches to the 3D view and turns everything else see-through, with a live preview of the one
  being considered. Tapping a part opens its shop page.
- **Run** does one full-speed pull from idle to the rev limit. The graph fills with power, torque and the rpm ranges where problems occur.
- Each run is recorded. Dragging along the graph moves through it, and Replay plays it in slow motion.
- The speed of time slider affects idling, starting, holding an rpm and replays. Runs, dyno pulls and races are always real time.
- The key has OFF, ACC and IGN positions. IGN is held until the engine catches, and ACC powers only the dash.

## Problems the player can meet

| Problem | What they see or hear | Common causes |
|---|---|---|
| Misfire | Dead cylinder, pops, uneven revs | Weak spark, mixture far off |
| Knock | Sharp pinging | Too much timing, boost or compression for the fuel |
| Running lean | Blue flame, high air-fuel reading | Injectors or pump at their limit |
| Overloaded bottom end | Deep knocking, glowing part | Torque or rpm beyond the rods, pistons or crank |
| Head gasket leaking | White smoke, rising coolant temperature | Boost beyond the gasket and studs |
| Valve float | Clatter, falling power at high rpm | Valve springs too soft |
| Clutch slipping | Revs rise without more pull | Torque beyond the clutch |
| Overheating | Temperature climbs on long pulls | Radiator too small for the power |
| Oil starvation | Oil light in long corners | More cornering grip than the oil pan can handle |
| Cold engine | High idle, rough running | Revved before it warmed up, which adds wear |

## Racing

**Drag:** the player holds the launch rpm, leaves on green, hits each shift and chooses when to use nitrous. Too much launch power spins the tires, and too little bogs the engine.

**Road course:** currently simulated, with Push, Steady and Save. Step 4 of the roadmap gives the player gas, brake and shifts while the car steers itself.

Five venues exist: quarter mile, half mile, harbor loop, canyon run and industrial ring.

## Money

- The career starts with $300 and a car that misfires.
- The first win against each rival pays a full purse, from $500 to $9,000.
- Rematches pay between 15% and 50% of the purse.
- The speed shop pays once for each power mark, from 140 to 600 wheel horsepower.
- A player with under $100 who has not beaten the first rival can sweep the shop for $100, so nobody gets stuck.
- A simulated career beats seven of the eight rivals in 43 races. The last one is a near tie for the simulated player's finished car. Adjust rivals and prices together.

## Story

The player's uncle has vanished. He left a failing garage, a car running on three and a half cylinders and a debt to Vinnie Valet. Dot, the mechanic, guides the player up a ladder of eccentric rivals to Vinnie's mother and a key to the uncle's legendary car. The tone is dramatic, silly and good-natured.

Story text should suit any car, because step 3 lets players choose their own.

## Cars

Cars are generic for now: an engine type, a body and a drivetrain. Recognizable fictional cars and 3D are set aside. If they return, they use invented names and no real badges.

## Look and sound

- A modern car cockpit: near-black, one red accent, large crisp gauges (`docs/decisions/0006-cockpit-design.md`)
- Saira Semi Condensed for all text
- Red means damage or danger, amber means a preview or warning, and blue-green means cooling, air or torque
- Engine sound follows firing pulses, so misfires, slow motion and cranking are audible

## Ideas kept for later

- Driver skill tree: launch, shifting, cornering, car control, racecraft and mechanic
- Drift and top speed events
- Paint, wheels, body kits and a style rating
- Junkyard and barn finds beyond the used listings in step 5
