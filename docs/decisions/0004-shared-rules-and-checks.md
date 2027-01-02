# 0004: Shared rules and checks from the owner's project template

Date: 2027-01-01

## Context
The owner supplied a template of agent rules, GitHub workflows and guard scripts to use across projects.

## Decision
Adopt it, merged with what CarSim already had:
- CarSim's detekt rules moved to `config/detekt.yml`. They already include every template limit and are stricter.
- The old `Checks` and `Emulator` workflows were replaced. Their extra work is in `scripts/check.local.sh`
  and in the new workflows: the original game's tests, the documentation check, the optimized build and the
  test app download.
- Emulators: the template's three, plus the Android 10 small phone and the foldable.
- CI also runs on `claude/**` branches.

## Consequences
- The rule guard judges pull requests only after it is on `main`.
- Merging into `main` publishes a GitHub release when `VERSION` is new.

Update, 2027-01-02: only merging a `release-` branch publishes a release. A version change alone no longer does.
