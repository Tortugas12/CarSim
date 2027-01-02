"""The parts around the engine: fuel, computer, cooling and the extras that are only there once bought."""
from shapes import box, cyl, pipe, torus
from tags import mark


def fuel_system(m):
    tank = (m['brass'], m['dark'], m['bright'])
    box(-2.9, -2.3, -2.05, -1.5, 0.2, 1.15, tank[0], 0.12)
    cyl((-2.6, -1.78, 1.15), (-2.6, -1.78, 1.25), 0.12, tank[1], 0.02)
    mark('fuel')
    cyl((-1.9, -1.75, 0.3), (-1.9, -1.75, 0.95), 0.2, m['alloy'], 0.05)
    cyl((-1.9, -1.75, 0.95), (-1.9, -1.75, 1.05), 0.09, m['steel'], 0.01, 6)
    pipe([(-2.35, -1.78, 0.5), (-1.95, -1.75, 0.45)], 0.05, m['rubber'])
    pipe([(-1.9, -1.75, 1.0), (-1.85, -1.45, 2.2), (-1.8, -1.0, 3.0)], 0.05, m['rubber'])
    mark('pump')


def electrics(m):
    box(0.35, 1.25, -2.15, -1.65, 3.55, 3.95, m['blue'], 0.07)
    for k in range(6):
        box(0.43 + k * 0.13, 0.49 + k * 0.13, -2.1, -1.7, 3.95, 4.0, m['alloy'], 0.01)
    box(0.55, 1.05, -1.66, -1.58, 3.62, 3.82, m['dark'], 0.02)
    mark('ecu')


def radiator(m):
    box(3.2, 3.42, -1.15, 0.15, 0.35, 2.35, m['dark'], 0.05)
    for k in range(14):
        z = 0.48 + k * 0.13
        box(3.17, 3.45, -1.08, 0.08, z, z + 0.035, m['alloy'], 0.008)
    for z in (0.25, 2.33):
        box(3.15, 3.47, -1.2, 0.2, z, z + 0.14, m['iron'], 0.04)
    cyl((3.31, -0.5, 2.47), (3.31, -0.5, 2.57), 0.1, m['bright'], 0.02)
    pipe([(3.25, -0.2, 2.3), (2.75, -0.2, 2.35), (2.25, -0.1, 2.05)], 0.11, m['rubber'])
    mark('cooling')


def intercooler(m):
    box(2.7, 2.98, -0.25, 1.35, -0.85, -0.2, m['alloy'], 0.05)
    for k in range(9):
        y = -0.15 + k * 0.17
        box(2.98, 3.0, y, y + 0.05, -0.8, -0.25, m['dark'], 0.004)
    for y in (-0.25, 1.35):
        cyl((2.84, y - 0.06, -0.52), (2.84, y + 0.06, -0.52), 0.2, m['steel'], 0.04)
    mark('intercooler')


def nitrous(m):
    cyl((-2.75, 1.25, -0.75), (-2.75, 1.25, 0.55), 0.3, m['blue'], 0.14)
    cyl((-2.75, 1.25, 0.55), (-2.75, 1.25, 0.72), 0.09, m['bright'], 0.015, 8)
    torus((-2.75, 1.25, 0.72), (0, 0, 1), 0.11, 0.025, m['red'])
    for z in (-0.4, 0.2):
        torus((-2.75, 1.25, z), (0, 0, 1), 0.31, 0.03, m['steel'])
    pipe([(-2.75, 1.25, 0.72), (-2.4, 0.9, 1.5), (-2.2, -0.5, 3.2), (-1.9, -1.2, 3.25)], 0.035, m['steel'])
    mark('nitrous')


def boost_control(m):
    cyl((1.5, -1.9, 2.4), (1.85, -1.9, 2.4), 0.22, m['red'], 0.06)
    cyl((1.85, -1.9, 2.4), (2.0, -1.9, 2.4), 0.09, m['bright'], 0.012, 6)
    pipe([(1.6, -1.85, 2.6), (1.9, -1.5, 3.0), (2.15, -1.35, 3.05)], 0.035, m['rubber'])
    mark('wastegate')


def build(m):
    for part in (fuel_system, electrics, radiator, intercooler, nitrous, boost_control):
        part(m)
