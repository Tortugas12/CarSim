#!/usr/bin/env bash
# Instrumented tests plus an audit of the log. Usage: scripts/emulator.sh [fully.qualified.TestClass]
set -euo pipefail
cd "$(dirname "$0")/.."
test_class="${1:-}"
out="test_artifacts/${PROFILE:-local}"

[ -f gradlew ] || { echo "ERROR: no gradlew here, so there is nothing to run on an emulator."; exit 1; }
find . -path '*/src/androidTest/*' \( -name '*.kt' -o -name '*.java' \) | grep -q . ||
  { echo "ERROR: no instrumented tests in src/androidTest."; exit 1; }
adb get-state >/dev/null 2>&1 || { echo "ERROR: no emulator or device. Run the GitHub workflow instead."; exit 1; }

mkdir -p "$out"
adb logcat -c || true
adb logcat >"$out/logcat.txt" 2>&1 </dev/null &
log_pid=$!
trap 'kill "$log_pid" 2>/dev/null || true' EXIT

args=()
if [ -n "$test_class" ]; then args+=("-Pandroid.testInstrumentationRunnerArguments.class=$test_class"); fi
status=0
./gradlew connectedDebugAndroidTest "${args[@]}" --stacktrace || status=$?

# Gradle only says that something failed. This names each test and the first lines of its error.
python3 - <<'PYTHON'
import glob
import xml.etree.ElementTree as xml
for path in glob.glob("app/build/outputs/androidTest-results/**/*.xml", recursive=True):
    for test in xml.parse(path).iter("testcase"):
        for failure in test.findall("failure"):
            print("FAILED", test.get("name"), "\n ", "\n  ".join((failure.text or "").splitlines()[:12]))
PYTHON
cp -r app/build/outputs/connected_android_test_additional_output "$out/screenshots" 2>/dev/null || true

# The tests uninstall the app, so open it once more for a real screenshot and a frame-time report.
app=com.tortugas12.carsim
if ./gradlew :app:installDebug -q && adb shell am start -W -n "$app/.app.MainActivity"; then sleep 5; fi
timeout 30 adb exec-out screencap -p >"$out/screen.png" || true
adb shell dumpsys gfxinfo "$app" >"$out/frame-times.txt" || true
grep -E "Total frames|Janky frames|percentile" "$out/frame-times.txt" | head -8 || true

if grep -E "FATAL EXCEPTION|ANR in |Application is not responding" "$out/logcat.txt"; then
  echo "AUDIT FAILED: crash or freeze in the log."
  status=1
fi
if [ "$status" -ne 0 ]; then tail -n 60 "$out/logcat.txt"; fi
echo "Review the screenshot and log in $out before calling this clean."
exit "$status"
