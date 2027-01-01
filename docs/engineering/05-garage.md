# Stage 5: the garage

In progress on the branch `feat-garage`.

## Built so far
- **The parts shop**, opened with **Parts** on the engine page. Every engine shelf in the original's five groups,
  then the parts on one shelf, cheapest first, with tier, numbers, what it helps and what it strains.
- **Buy, fit, sell and save for.** In the sandbox everything is already owned.
- **Header:** money, **Undo** and the career or sandbox switch, on every page.
- **Shared motion** in `app/ui/Motion.kt`: content settles in, and shelves give when pressed.

## Where it lives
- `game/garage/SpecText.kt` and `PartGroups.kt`: words and grouping, with no Android code.
- `app/garage/`: `Garage` (what the shop shows and does), `Header`, `PartsMenu`, `PartPicker`.

## Still to build
- Part drawings on the shelves and cards
- The preview and Dot's guess for a part not yet fitted
- Tuning sliders
- The problem list and its demonstrations
- The delivery crate and the results after fitting
- The story job banner, the saving-up bar and restarting a career

## Tested
- `SpecTextTest`, `GarageTest` and `PartsPageTest` (four screen shapes, pictures looked at).
- Not tested: the animations have not been watched, and nothing has run on a real device.

## Changed from the original
- The buttons for a part open inside its card, not in a bar at the bottom.
- Big parts are fitted at once until the delivery crate is built.
