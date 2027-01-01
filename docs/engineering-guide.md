# CarSim Engineering Guide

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

## Other folders

| Path | Contents |
|---|---|
| `config/detekt/detekt.yml` | Every code limit |
| `gradle/libs.versions.toml` | The version of every tool and library |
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
