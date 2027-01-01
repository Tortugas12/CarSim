import os
import subprocess
import tempfile
import unittest

SCRIPT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "emulator_audit.sh")
CRASH = "E AndroidRuntime: FATAL EXCEPTION: main\nE AndroidRuntime: Process: {}, PID: 12\n"
FREEZE = "E ActivityManager: ANR in {} ({}/.MainActivity)\n"


def audit(log):
    with tempfile.TemporaryDirectory() as folder:
        path = os.path.join(folder, "logcat.txt")
        with open(path, "w", encoding="utf-8") as handle:
            handle.write(log)
        return subprocess.run(["bash", SCRIPT, path], capture_output=True).returncode


class EmulatorAuditTest(unittest.TestCase):
    def test_a_quiet_log_passes(self):
        self.assertEqual(0, audit("I ActivityManager: Start proc com.tortugas12.carsim\n"))

    def test_our_crash_fails(self):
        self.assertEqual(1, audit(CRASH.format("com.tortugas12.carsim")))

    def test_our_freeze_fails(self):
        self.assertEqual(1, audit(FREEZE.format("com.tortugas12.carsim", "com.tortugas12.carsim")))

    def test_other_apps_are_ignored(self):
        launcher = "com.google.android.apps.nexuslauncher"
        self.assertEqual(0, audit(FREEZE.format(launcher, launcher) + CRASH.format("com.android.chrome")))

    def test_an_empty_log_fails(self):
        self.assertEqual(1, audit(""))


if __name__ == "__main__":
    unittest.main()
