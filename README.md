# CarSim

An offline game about building, tuning, diagnosing and racing cars. CarSim is a working title.

It is a native Android app in Kotlin and Jetpack Compose, for Android 10 and later. It is being rebuilt from an HTML version, which is kept in `reference/html-game/`. See `docs/roadmap.md` for progress.

**Install a test build:** follow "Installing a test build on your phone" in `docs/testing.md`.

**Build it yourself:** open this folder in Android Studio and press Run.

**Check it:**

```bash
scripts/check.sh
```

**Play the original:** open `reference/html-game/game/index.html` in a browser.

**Documents**
- `AGENTS.md`: the rules every coding agent follows
- `docs/handoff.md`: where the work stopped and what to do next
- `docs/roadmap.md`: what is built and what comes next
- `docs/game-design.md`: how the game should feel and the rules it follows
- `docs/engineering-guide.md`: how the code is organized
- `docs/testing.md`: every check, and how to install test builds
- `docs/engineering/`: a record of each stage of work
- `docs/decisions/`: why the big choices were made

**Version:** written in `VERSION`. Branch names and version bumps follow `AGENTS.md`.
- `CHANGELOG.md`: what changed
- `docs/parts-and-rivals.md`: every part, price and rival

**License:** all rights reserved. See `LICENSE`.
