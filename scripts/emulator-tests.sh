#!/usr/bin/env bash
# Runs the play-through tests on the connected emulator and collects evidence in build/emulator.
# Usage: scripts/emulator-tests.sh [screen size, like 720x1480] [density, like 320]
set -uo pipefail
size="${1:-}" density="${2:-}" out=build/emulator app=com.tortugas12.carsim
mkdir -p "$out"

[ -n "$size" ] && adb shell wm size "$size"
[ -n "$density" ] && adb shell wm density "$density"
adb logcat -c

./gradlew :app:connectedDebugAndroidTest
result=$?

# Gradle only says that something failed. This names each test and the first lines of its error.
python3 - <<'PYTHON'
import glob
import xml.etree.ElementTree as xml
for path in glob.glob("app/build/outputs/androidTest-results/**/*.xml", recursive=True):
    for test in xml.parse(path).iter("testcase"):
        for failure in test.findall("failure"):
            print("FAILED", test.get("name"), "\n ", "\n  ".join((failure.text or "").splitlines()[:12]))
PYTHON

adb logcat -d > "$out/logcat.txt"
cp -r app/build/reports/androidTests "$out/report" 2>/dev/null
cp -r app/build/outputs/connected_android_test_additional_output "$out/screenshots" 2>/dev/null

# The tests uninstall the app, so open it once more for a real screenshot and a frame-time report.
./gradlew :app:installDebug -q && adb shell am start -W -n "$app/.app.MainActivity"
sleep 5
adb exec-out screencap -p > "$out/first-screen.png"
adb shell dumpsys gfxinfo "$app" > "$out/frame-times.txt"

echo "Frame times after opening the app:"
grep -E "Total frames|Janky frames|percentile" "$out/frame-times.txt" | head -8

if adb logcat -d | grep -A 20 "FATAL EXCEPTION" | grep -q "Process: $app"; then
  echo "The app crashed. See logcat.txt."
  result=1
fi
exit $result
