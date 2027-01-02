"""Where the engine's cylinders are, shared by its still and moving parts."""
XS = [-1.5, -0.5, 0.5, 1.5]
BORE, THROW, ROD, DECK = 0.40, 0.36, 1.22, 2.12
# The same timing as the game: cylinder 1 is at the timing belt end (+x) and they fire 1-3-4-2.
# These lists run along XS, so cylinder 4 comes first.
ANGLES = [0, 180, 180, 0]
# How far into its four strokes each cylinder is when the crank is at zero. The intake stroke starts at 0.
PHASES = [0, 180, 540, 360]
