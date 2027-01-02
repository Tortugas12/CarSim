"""The parts of the engine that hold still."""
import math

import bpy

from shapes import bolt, box, boolean, carve, cast_join, cyl, helix, link, pipe, torus  # noqa: F401
from layout import ANGLES, BORE, DECK, XS
from tags import mark


def build(m):
    cast, iron, alloy, steel, bright, dark, rubber, red, cut, brass, blue, white, header, crinkle = (m[k] for k in ['cast', 'iron', 'alloy', 'steel', 'bright', 'dark', 'rubber', 'red', 'cut', 'brass', 'blue', 'white', 'header', 'crinkle'])
    # block: four barrels, a deck and a water jacket melted into one casting, opened in front of each bore
    parts = [cyl((x, 0, 0.90), (x, 0, DECK - 0.08), 0.555, iron, 0.03) for x in XS]
    parts.append(box(-2.02, 2.02, -0.47, 0.36, 0.90, DECK - 0.1, iron, 0.1))
    parts.append(box(-2.14, 2.14, -0.60, 0.52, DECK - 0.17, DECK - 0.04, iron, 0.05))
    parts.append(box(-2.14, 2.14, -0.64, 0.56, 0.84, 1.02, iron, 0.06))
    for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
        for y in (-0.52, 0.44):
            parts.append(cyl((x, y, 0.9), (x, y, DECK - 0.1), 0.085, iron, 0.02))
    parts.append(cyl((2.0, -0.05, 1.55), (2.22, -0.05, 1.55), 0.34, iron, 0.04))
    block = cast_join(parts, iron)
    for x in XS:
        carve(block, cyl((x, 0, 0.0), (x, 0, 3), BORE + 0.015, cut, 0))
        carve(block, box(x - 0.385, x + 0.385, 0.0, 2, 0.0, 2.04, cut, 0))
    for x in XS:
        liner = cyl((x, 0, 0.80), (x, 0, DECK - 0.04), BORE + 0.05, bright, 0.006)
        boolean(liner, cyl((x, 0, 0), (x, 0, 3), BORE + 0.005, bright, 0))
        boolean(liner, box(x - 1, x + 1, 0.0, 2, 0, 3, cut, 0))
    for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
        bolt((x, 0.47, 0.95), (0, 1, 0), (steel, bright))
        bolt((x, 0.43, DECK - 0.1), (0, 1, 0), (steel, bright), 0.035)
    for z in (1.15, 1.9):
        cyl((2.12, 0.30, z), (2.17, 0.30, z), 0.11, bright, 0.01)

    mark('rest')
    # head gasket and head
    gasket = box(-2.14, 2.14, -0.61, 0.53, DECK - 0.04, DECK, brass, 0.004)
    for x in XS:
        boolean(gasket, cyl((x, 0, 0), (x, 0, 3), BORE + 0.02, brass, 0))
        boolean(gasket, box(x - 0.39, x + 0.39, 0.0, 2, 0, 3, brass, 0))
    mark('gasket')
    parts = [box(-2.10, 2.10, -0.62, 0.42, DECK + 0.02, 2.90, cast, 0.16)]
    parts.append(box(-2.14, 2.14, -0.64, 0.54, DECK, DECK + 0.14, cast, 0.04))
    for x in XS:
        parts.append(cyl((x, 0.0, DECK + 0.05), (x, 0.0, 2.92), 0.48, cast, 0.14))
        parts.append(cyl((x, -0.55, 2.52), (x, -0.76, 2.55), 0.21, cast, 0.03))
    for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
        for y in (-0.44, 0.44):
            parts.append(box(x - 0.11, x + 0.11, y - 0.16, y + 0.14, 2.62, 2.97, cast, 0.06))
    head = cast_join(parts, cast)
    for x in XS:
        carve(head, cyl((x, 0, DECK - 0.5), (x, 0, DECK + 0.16), BORE, cut, 0, r2=BORE * 0.65))
        carve(head, box(x - 0.40, x + 0.40, 0.02, 2, DECK - 0.1, 3.4, cut, 0))
    for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
        bolt((x, 0.50, DECK + 0.12), (0, 0, 1), (steel, bright), 0.05)

    mark('head')
    # cam cover over the far cam, with ribs and a filler cap
    parts = [box(-2.08, 2.08, -0.76, -0.16, 2.93, 3.36, crinkle, 0.2)]
    for x in XS:
        parts.append(cyl((x, -0.44, 3.0), (x, -0.44, 3.42), 0.30, crinkle, 0.1))
    cover = cast_join(parts, crinkle, 0.018)
    for k in (-0.62, -0.46, -0.30):
        box(-1.95, 1.95, k - 0.028, k + 0.028, 3.36, 3.455, alloy, 0.018)
    cyl((-1.5, -0.46, 3.4), (-1.5, -0.46, 3.56), 0.17, dark, 0.03)
    cyl((-1.5, -0.46, 3.56), (-1.5, -0.46, 3.60), 0.11, bright, 0.01, 8)
    for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
        bolt((x, -0.76, 3.02), (0, -0.2, 1), (steel, bright), 0.04)

    for x in [-2.0, -1.0, 0.0, 1.0, 2.0]:
        cyl((x - 0.17, 0, 0), (x + 0.17, 0, 0), 0.16, bright)
        cap = box(x - 0.11, x + 0.11, -0.62, 0.10, -0.21, 0.21, iron, 0.05)
        boolean(cap, cyl((x - 1, 0, 0), (x + 1, 0, 0), 0.162, iron, 0))
    cyl((2.1, 0, 0), (2.62, 0, 0), 0.10, steel)
    cyl((-2.52, 0, 0), (-2.36, 0, 0), 0.74, steel, 0.03)
    for i in range(72):
        a = i / 72 * 2 * math.pi
        t = box(-0.06, 0.06, -0.018, 0.018, -0.035, 0.035, steel, 0.006)
        t.location = (-2.44, 0.765 * math.sin(a), 0.765 * math.cos(a)); t.rotation_euler = (-a, 0, 0)

    mark('head')
    # crankcase: a rounded belly with a bulkhead between each throw
    parts = [cyl((-2.08, -0.06, 0), (2.08, -0.06, 0), 0.74, iron, 0.08),
             box(-2.08, 2.08, -0.72, 0.52, 0.0, 0.9, iron, 0.16)]
    for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
        parts.append(cyl((x - 0.09, -0.06, 0), (x + 0.09, -0.06, 0), 0.82, iron, 0.04))
        parts.append(box(x - 0.09, x + 0.09, -0.1, 0.62, -0.1, 0.9, iron, 0.06))
    case = cast_join(parts, iron)
    carve(case, cyl((-1.94, 0, 0), (1.94, 0, 0), 0.62, cut, 0))
    for x in XS:
        carve(case, box(x - 0.40, x + 0.40, -0.02, 2, -0.55, 1.2, cut, 0))
        carve(case, cyl((x, 0, 0.3), (x, 0, 1.2), BORE + 0.015, cut, 0))
    for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
        bolt((x, 0.62, 0.30), (0, 1, 0), (steel, bright))
        bolt((x, 0.62, 0.68), (0, 1, 0), (steel, bright))

    mark('rest')
    # sump: a finned alloy pan, deeper at the flywheel end
    parts = [box(-2.14, 2.14, -0.84, 0.72, -0.62, -0.46, alloy, 0.05),
             box(-2.02, 2.02, -0.70, 0.58, -0.92, -0.55, alloy, 0.18),
             box(-1.92, -0.2, -0.64, 0.52, -1.24, -0.75, alloy, 0.2)]
    pan = cast_join(parts, alloy, 0.018)
    for i in range(5):
        z = -0.86 + i * 0.055
        box(0.05, 1.86, 0.56, 0.615, z, z + 0.022, alloy, 0.008)
        box(-1.72, -0.42, 0.50, 0.555, z - 0.24, z - 0.218, alloy, 0.008)
    for i in range(10):
        bolt((-1.98 + i * 0.44, 0.72, -0.53), (0, 1, 0), (steel, bright), 0.035)
    cyl((-0.25, 0.30, -1.0), (-0.12, 0.30, -1.0), 0.07, brass, 0.008, 6)

    mark('oiling')
    # alternator, oil filter, water pump, bell housing and starter
    cyl((2.18, 0.70, 1.10), (2.62, 0.70, 1.10), 0.27, alloy, 0.08)
    for i in range(8):
        torus((2.24 + i * 0.045, 0.70, 1.10), (1, 0, 0), 0.268, 0.008, dark)
    cyl((2.62, 0.70, 1.10), (2.72, 0.70, 1.10), 0.15, steel, 0.015)
    cyl((2.72, 0.70, 1.10), (2.78, 0.70, 1.10), 0.055, bright, 0.008, 6)
    pipe([(2.05, 0.45, 0.8), (2.22, 0.65, 0.95)], 0.07, cast)
    cyl((2.08, 0.62, 0.22), (2.50, 0.66, 0.20), 0.22, blue, 0.07)
    cyl((2.02, 0.61, 0.23), (2.10, 0.62, 0.22), 0.25, steel, 0.01)
    cyl((2.12, -0.05, 1.55), (2.34, -0.05, 1.55), 0.25, alloy, 0.05)
    pipe([(2.28, -0.05, 1.75), (2.45, -0.4, 2.3), (2.55, -0.55, 2.75), (2.7, -0.55, 3.0)], 0.12, rubber)
    cyl((-2.34, 0, 0.05), (-2.12, 0, 0.05), 0.92, cast, 0.05)
    for i in range(8):
        a = i / 8 * 2 * math.pi + 0.3
        bolt((-2.12, 0.80 * math.sin(a), 0.05 + 0.80 * math.cos(a)), (1, 0, 0), (steel, bright), 0.05)
    cyl((-2.12, 0.86, -0.42), (-1.45, 0.86, -0.42), 0.23, dark, 0.06)
    cyl((-2.05, 1.02, -0.18), (-1.60, 1.02, -0.18), 0.11, steel, 0.03)

    mark('rest')
    # cam bearings
    for y in (-0.44, 0.44):
        for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
            box(x - 0.09, x + 0.09, y - 0.14, y + 0.14, 2.9, 3.17, cast, 0.05)
    mark('head')
    # coils and plugs
    for x in XS:
        cyl((x, 0, DECK + 0.10), (x, 0, DECK + 0.20), 0.04, dark)
        cyl((x, 0, DECK + 0.20), (x, 0, DECK + 0.34), 0.07, steel, 0.008, 6)
        cyl((x, 0, DECK + 0.34), (x, 0, 3.0), 0.055, white)
        cyl((x, 0, 2.95), (x, 0, 3.42), 0.10, dark, 0.02)
        box(x - 0.11, x + 0.11, -0.17, 0.17, 3.40, 3.58, red, 0.05)
    pipe([(-1.8, -0.12, 3.52), (0, -0.14, 3.62), (1.9, -0.12, 3.52)], 0.035, rubber)

    mark('ignition')
    # timing drive on the front face
    def pulley(y, z, r, teeth, m):
        cyl((2.22, y, z), (2.40, y, z), r, m, 0.02)
        cyl((2.40, y, z), (2.43, y, z), r * 0.62, dark, 0.01)
        cyl((2.43, y, z), (2.50, y, z), r * 0.20, bright, 0.012, 6)
        for i in range(5):
            a = i / 5 * 2 * math.pi
            cyl((2.41, y + r * 0.42 * math.sin(a), z + r * 0.42 * math.cos(a)),
                (2.445, y + r * 0.42 * math.sin(a), z + r * 0.42 * math.cos(a)), r * 0.11, m, 0.006)
        torus((2.31, y, z), (1, 0, 0), r + 0.005, 0.022, m)
    mark('rest')
    pulley(-0.44, 3.08, 0.37, 30, alloy); pulley(0.44, 3.08, 0.37, 30, alloy); mark('camgears')
    pulley(0, 0, 0.30, 20, steel)
    mark('rest')
    belt = [(0.0, -0.32), (0.30, -0.05), (0.44, 0.9), (0.70, 2.6), (0.82, 3.08), (0.44, 3.47), (0.0, 3.27),
            (-0.44, 3.47), (-0.82, 3.08), (-0.70, 2.6), (-0.44, 0.9), (-0.30, -0.05), (0.0, -0.32)]
    pipe([(2.31, y, z) for y, z in belt], 0.045, rubber)
    cyl((2.22, 0.55, 1.3), (2.38, 0.55, 1.3), 0.16, steel, 0.02)
    pulley_front = cyl((2.52, 0, 0), (2.66, 0, 0), 0.42, dark, 0.03)
    for k in (0.0, 0.05):
        torus((2.57 + k, 0, 0), (1, 0, 0), 0.42, 0.014, steel)
    cyl((2.66, 0, 0), (2.72, 0, 0), 0.12, bright, 0.01, 6)

    mark('rest')
    # intake on the far side
    pipe([(-1.9, -1.35, 3.05), (1.75, -1.35, 3.05)], 0.27, alloy)
    for x in (-1.92, 1.77):
        cyl((x - 0.03, -1.35, 3.05), (x + 0.03, -1.35, 3.05), 0.30, steel)
    for x in XS:
        pipe([(x, -0.62, 2.55), (x, -0.98, 2.75), (x, -1.10, 3.25), (x, -1.35, 3.25)], 0.14, cast)
        cyl((x, -0.65, 2.55), (x, -0.72, 2.58), 0.20, steel, 0.01)
        cyl((x + 0.18, -0.78, 2.72), (x + 0.18, -0.95, 3.0), 0.05, brass)
    mark('manifold')
    pipe([(-1.75, -0.98, 3.0), (1.75, -0.98, 3.0)], 0.06, steel)
    mark('injectors')
    cyl((1.80, -1.35, 3.05), (2.15, -1.35, 3.05), 0.22, iron, 0.02)
    mark('throttle')
    pipe([(2.15, -1.35, 3.05), (2.5, -1.35, 3.05), (2.75, -1.30, 3.30), (2.80, -1.28, 3.55)], 0.20, rubber)
    cyl((2.80, -1.28, 3.55), (2.80, -1.28, 4.05), 0.42, red, 0.08, r2=0.34)
    torus((2.80, -1.28, 3.56), (0, 0, 1), 0.40, 0.035, steel)
    cyl((2.80, -1.28, 4.05), (2.80, -1.28, 4.09), 0.20, steel, 0.01)

    mark('induction')
    # exhaust headers at the far side, low
    for i, x in enumerate(XS):
        pipe([(x, -0.64, 2.22), (x, -1.0, 2.05), (x * 0.7, -1.18, 1.35), (-0.2 + i * 0.13, -1.15, 0.55)], 0.115, header)
        box(x - 0.2, x + 0.2, -0.70, -0.64, 2.06, 2.38, iron, 0.02)
    mark('exman')
    cyl((0, -1.15, 0.62), (0, -1.15, 0.25), 0.30, header, 0.02, r2=0.18)
    pipe([(0, -1.15, 0.3), (-0.2, -1.15, -0.45), (-1.0, -1.15, -0.72), (-3.0, -1.15, -0.72)], 0.17, steel)
    cyl((-2.9, -1.15, -0.72), (-2.0, -1.15, -0.72), 0.30, cast, 0.1)
    mark('exhaust')
