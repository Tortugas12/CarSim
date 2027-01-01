# Testing

## Run the checks on your computer

Install Android Studio, which brings everything needed. Then run this from the project folder:

```bash
./gradlew detekt test verifyRoborazziDebug lintDebug
```

| Command | What it checks |
|---|---|
| `./gradlew detekt` | Code size, complexity and our own rules |
| `./gradlew test` | Physics, game rules, screens and the code rules themselves |
| `./gradlew verifyRoborazziDebug` | Screens still look like the saved pictures |
| `./gradlew recordRoborazziDebug` | Saves new pictures after a deliberate visual change. Look at them before committing |
| `./gradlew lintDebug` | Common Android mistakes |
| `./gradlew connectedDebugAndroidTest` | Plays the app on a connected phone or emulator |

Saved pictures are in `app/src/test/screenshots/`.

## What GitHub runs on every push

**Checks** runs everything above except the connected tests, then builds the app. It also confirms that code changes came with documentation.

**Emulator** plays the app on three emulated devices:

| Device | Android | Why |
|---|---|---|
| Small phone, 360 dp wide | 10 | The narrowest screen and oldest version supported |
| Foldable | 16 | Stands in for the Z Fold 7 |
| Tablet | 16 | Stands in for the Lenovo tablet |

Each run keeps its screenshots, log and frame times as a download at the bottom of the run's page.

## Reading a failure

Open the red check on GitHub and go to the failed step.

| Message | Meaning |
|---|---|
| `[LongMethod]`, `[FileTooLong]` and similar | Code passed a size limit. Split it |
| `... is cut off`, `... is off the side of the screen` | A screen doesn't fit the device in the test's name |
| `CHANGELOG.md was not updated` | The branch is missing documentation |
| Roborazzi comparison failure | A screen looks different. The `reports` download shows old and new side by side |

## Installing a test build on your phone

1. Open the newest green **Checks** run on GitHub and download **CarSim-test-app**.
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
