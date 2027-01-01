#!/usr/bin/env bash
# Fails when code changed since the base branch but the changelog or docs did not.
# Usage: scripts/check-docs.sh [base, default origin/main]
set -euo pipefail
base="${1:-origin/main}"
changed=$(git diff --name-only "$(git merge-base "$base" HEAD)" HEAD)
touches() { grep -qE "$1" <<< "$changed"; }

if ! touches '^((sim|game|render|app|detekt-rules)/src/|\.github/|scripts/|gradle/|.*\.gradle\.kts$)'; then
  echo "No code changes, so no documentation is needed."
  exit 0
fi
missing=0
touches '^CHANGELOG\.md$' || { echo "CHANGELOG.md was not updated."; missing=1; }
touches '^docs/.*\.md$' || { echo "Nothing in docs/ was updated."; missing=1; }
[ "$missing" = 0 ] && echo "Code and documentation were updated together."
exit "$missing"
