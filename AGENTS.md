# Working rules for CarSim

Read `docs/roadmap.md` for what comes next, `docs/game-design.md` for the design rules and `docs/engineering-guide.md` for the code. This file is the single source of rules for every agent.

## Before changing anything
- Work on the current roadmap step only. Stop for feedback when it is playable.
- Plan larger changes with the owner before editing.
- Explain things plainly. The owner knows cars well and has little programming experience.
- The budget is zero. Suggest free tools only.

## Code
- Plain HTML, CSS and JavaScript in `game/`. No build step and no libraries.
- Keep `sim.js` free of page code, so it runs in Node and can move to another platform.
- The engine view, dyno and races must all use the same physics functions.
- Add part options at the end of a category. Never reorder or remove them, because saves store their numbers.
- Old saves must keep loading with parts, tune and money intact.

## Interface
- No sideways overflow at 360 pixels wide, and no text under 13 pixels.
- Support touch, keyboard and gamepad for every action.
- Problems show on the engine first. Causes are explained on request.

## Checks before handing over
- `npm test` passes.
- The browser scenarios for the area you changed pass, and you have looked at the screenshots.
- `npm run career` still completes at a similar pace if prices, rivals or power changed.
- Say what was not tested, especially real devices and sound.

## Never commit
- Signing keys, passwords or tokens.
