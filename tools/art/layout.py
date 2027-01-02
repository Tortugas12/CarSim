"""Where the engine's cylinders are, shared by its still and moving parts."""
XS = [-1.5, -0.5, 0.5, 1.5]
BORE, THROW, ROD, DECK = 0.40, 0.36, 1.22, 2.12
# Where each crank pin starts: the outer two and the inner two are half a turn apart.
ANGLES = [35, 215, 215, 35]
# How far into its four strokes each cylinder starts, for a 1-3-4-2 firing order.
PHASES = [0, 180, 540, 360]
