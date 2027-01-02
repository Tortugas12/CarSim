#!/usr/bin/env bash
# Fails when CarSim crashed or froze, going by a device log. Other apps' problems on the emulator are ignored.
# Usage: scripts/emulator_audit.sh path/to/logcat.txt
set -euo pipefail
log="$1"
app="com\.tortugas12\.carsim"

[ -s "$log" ] || { echo "ERROR: no log at $log, so there is nothing to audit."; exit 1; }
found=0
# Android names the crashed process on the line or two after "FATAL EXCEPTION".
if grep -A 2 "FATAL EXCEPTION" "$log" | grep -E "Process: $app"; then found=1; fi
if grep -E "(ANR in|Application is not responding:?) .*$app" "$log"; then found=1; fi
if [ "$found" -ne 0 ]; then echo "AUDIT FAILED: CarSim crashed or froze."; fi
exit "$found"
