# 0003: Code limits enforced by detekt

Decided on 2027-01-01.

**Choice:** file, class, function and complexity limits fail the build. There is no baseline file that hides old problems.

**Why:** the original packed lines of up to 1,500 characters. Several people and agents will edit this code, so each piece must be small enough to understand alone.

**Our own rules:** detekt has no file length rule, so `detekt-rules` adds one. It also blocks Android code in `sim` and `game`, and suppressions without a reason.

**Version:** detekt 1.23.8, the latest stable release. It was tested with Kotlin 2.5.0 and failed a deliberately bad file as it should. Move to detekt 2 once it is stable.
