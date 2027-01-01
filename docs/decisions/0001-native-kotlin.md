# 0001: Native Kotlin and Compose

Decided by the owner on 2027-01-01.

**Choice:** rebuild CarSim as a native Android app in Kotlin and Jetpack Compose.

**Why now:** every feature added to the HTML version would have needed converting later.

**Other options:** wrapping the HTML game in an app, which is quicker but leaves weaker sound timing and performance. Godot was listed in the original roadmap and would suit 3D, but most of this game is panels, text and 2D drawing.

**What it costs:** the whole game is rewritten. To keep it faithful, the physics is compared with the original number for number.
