#!/usr/bin/env bash
# Proves that check-docs.sh fails and passes when it should, in a throwaway repository.
set -euo pipefail
check="$(cd "$(dirname "$0")" && pwd)/check-docs.sh"
dir=$(mktemp -d)
trap 'rm -rf "$dir"' EXIT
cd "$dir"
git init -q -b main
git config user.name test
git config user.email test@example.invalid
add() { mkdir -p "$(dirname "$1")"; echo "$RANDOM" > "$1"; git add -A; git -c commit.gpgsign=false commit -qm "$1"; }
expect() { local want=$1 got=0; "$check" main > /dev/null || got=$?; [ "$got" = "$want" ] || { echo "FAILED: $2"; exit 1; }; echo "ok: $2"; }

add README.md
git checkout -q -b work
add README.md; expect 0 "a change without code passes"
add app/src/A.kt; expect 1 "code alone fails"
add CHANGELOG.md; expect 1 "code with only a changelog fails"
add docs/x.md; expect 0 "code with a changelog and docs passes"
