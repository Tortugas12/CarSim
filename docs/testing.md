# Testing

## Run the checks on your computer

Install Android Studio, which brings everything needed, plus Node and Python. Then run from the project folder:

```bash
scripts/check.sh
```

That runs the rule-guard tests, the unit and screenshot tests, detekt, Android Lint, the original game's tests,
the documentation check and both builds. With an emulator or phone connected, `scripts/emulator.sh` plays the app
and reads the log for crashes and freezes. Its output goes to `test_artifacts/`.

| Command | What it checks |
|---|---|
| `./gradlew detekt` | Code size, complexity and our own rules |
| `./gradlew test` | Physics, game rules, screens and the code rules themselves |
| `./gradlew verifyRoborazziDebug` | Screens still look like the saved pictures |
| `./gradlew recordRoborazziDebug` | Saves new pictures after a deliberate visual change. Look at them before committing |
| `./gradlew lintDebug` | Common Android mistakes |
| `scripts/emulator.sh` | Plays the app on a connected phone or emulator |
| `python3 -m unittest discover -s scripts/guard` | The rule guard itself |

Saved pictures are in `app/src/test/screenshots/`. Open screens with `showScreen` in tests. It turns off tap ripples, which Android animates in real time and which would make pictures differ on every run.

## What GitHub runs

| Workflow | When | What it does |
|---|---|---|
| CI (`verify`, `secrets`) | Every push | `scripts/check.sh`, and a scan for committed keys and passwords |
| Emulator Tests (`emulator`) | Pull requests into `main`, or by hand | Plays the app on five emulated devices |
| Rule guard (`guard`) | Pull requests into `main`, once it is on `main` | Branch name, version, documents, tests and protected files |
| Release | A `release-` pull request is merged | Tags `v<VERSION>` and publishes a GitHub release |

The emulators are a small phone (Android 10, 360 dp), a phone (14), a foldable (16), a tablet (16) and a
resizable desktop screen (14). Each run keeps its screenshot, log and frame times as a download.

The log audit is `scripts/emulator_audit.sh`. It counts only CarSim's own crashes and freezes, because Google's
apps sometimes stall on a slow emulator.

A push that only changes documentation, on top of a commit that passed, skips the long checks in `verify`.

## Settings only the owner can change
- Protect `main`: require a pull request, require the branch to be up to date, and require `verify`, `secrets`,
  `guard` and `emulator`. Without this, nothing blocks a merge.
- Create the labels `test-change-approved` and `guard-change-approved`. Only the owner adds them.

## Reading a failure

Open the red check on GitHub and go to the failed step.

| Message | Meaning |
|---|---|
| `[LongMethod]`, `[FileTooLong]` and similar | Code passed a size limit. Split it |
| `... is cut off`, `... is off the side of the screen` | A screen doesn't fit the device in the test's name |
| `... is hard to read` | Text is too close in color to what is behind it |
| `... has no size` | A drawing collapsed to nothing |
| `build 12 ... [3]: 1.5 became 1.6` | The physics no longer matches the original. See below |
| `CHANGELOG.md was not updated` | The branch is missing documentation |
| `FAILED` and a test name, in an emulator log | The play-through failed there. The lines below it say why |
| Roborazzi comparison failure | A screen looks different. The `reports` download shows old and new side by side |

## Physics compared with the original

`sim/src/test/resources/physics-reference.json` holds the original game's answers for 461 cars: every preset, rival and single part, and 300 random builds. The Kotlin physics must match to about nine digits.

- **If you did not mean to change the physics,** a failure is a bug.
- **If you did,** the original is no longer the right answer for what changed. Agree the new numbers with the owner, replace that comparison with tests of the new behavior, and record the decision in `docs/decisions/`.

`CareerPacingTest` plays a whole career and expects 43 races. Check it after changing prices, rivals or power.

To make the file again from the original, run `node tools/reference/export-physics.js`.

## Game rules compared with the original

`game/src/test/resources/game-reference.json` does the same for everything above the physics. It was recorded by running the original's own code without a browser:

- Eight engine sessions with cold starts, runs, replays, held rpm, fault demonstrations and one destroyed engine, compared every fifth of a second
- Every problem found on 461 cars, word for word, with the repair cost
- Five road races and four drag races with the same choices at the same moments
- Five dyno pulls with their bonuses, and the whole story text

Random numbers are replaced by one fixed value in both versions. To record it again, run `node tools/reference/export-game.js`.

## Engine drawings compared with the original

`render/src/test/resources/pictures/` holds 24 pictures drawn by the original game: three sides of the engine in eight states. The Kotlin drawings may differ clearly in at most 1% of the pixels. After a failure, look at the new pictures in `render/build/pictures/`.

If you change how a part looks on purpose, the original is no longer right for that picture. Agree the change with the owner, then copy the new picture over the old one.

To record the originals again, run `node tools/reference/export-pictures.js`.

The part drawings are compared the same way, one square each, from `render/src/test/resources/parts/`. Record them
with `node tools/reference/export-part-pictures.js`. It needs Playwright and Chromium.

## Tests of moving screens

Compose tests hold the engine page's clock still, so each test calls `game.engine.frame(seconds)` to move the engine. `EngineOnAndroidTest` plays the real thing on an emulator, in real time.

## Installing a test build on your phone

1. Open the newest green **CI** run on GitHub and download **CarSim-test-app**.
2. Unzip it on the phone and open the APK. Android will ask you to allow installs from that app.

### Keeping your progress between test builds

Android only updates an app when both versions are signed with the same key. GitHub makes a new key for each run, so without the setup below you must uninstall first, which deletes your save.

Do this once, on a computer with Android Studio. Choose your own password when asked, and use it for both questions.

```bash
keytool -genkeypair -keystore carsim-test.keystore -alias carsim -keyalg RSA -validity 10000
```

Turn the key file into text. On Mac or Linux:

```bash
base64 < carsim-test.keystore > key.txt
```

Or in Windows PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("carsim-test.keystore")) > key.txt
```

On GitHub, open **Settings > Secrets and variables > Actions** and add two secrets:

- `CARSIM_TEST_KEYSTORE_BASE64`: the contents of `key.txt`
- `CARSIM_TEST_KEYSTORE_PASSWORD`: your password

Keep the key file somewhere safe outside this project, and never commit it. This key is for test builds only. Make a different one for a store release.

## What no automatic check covers

- How the sound and the driving feel
- Real devices: Z Fold 7, AYN Odin 3, Lenovo tablet

## Signed releases
A release is signed only if these repository secrets exist: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`
and `KEY_PASSWORD`. Without them the release is published with no app file. Use a different key from the test key.

## Test builds on pull requests

The **Test APK** check uploads `test-apk-pr-<number>` (debug) and `signed-apk-pr-<number>` (signed release, installs
over a published release). The signed one needs the release signing secrets.

Pull requests that only change docs, rules or other workflows skip the emulators, and `emulator` still passes.
