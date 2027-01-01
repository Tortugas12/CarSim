#!/usr/bin/env bash
# CarSim's own checks, run by scripts/check.sh after the shared ones.
set -euo pipefail
cd "$(dirname "$0")/.."

# The original game, which the Kotlin code is compared against.
(cd reference/html-game && npm test)
# Code changes come with documentation.
scripts/test-check-docs.sh
scripts/check-docs.sh origin/main
# The optimized build, which can break when the debug build does not.
./gradlew :app:assembleRelease --stacktrace
