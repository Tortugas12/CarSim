"""How each choice of each part looks. The first choice is the stock part, which is always shown worn.

Every later choice names a finish and, where it helps to tell them apart, extra shapes. The order here must match
the order of the options in the game's catalog.
"""
import math

import bpy
from mathutils import Vector

from shapes import boolean, box, cyl, pipe, torus
from layout import ANGLES, ROD, THROW, XS
from finishes import bought

KEEP = None


def still(build):
    """A shape that does not move, so it ignores the crank angle."""
    def add(m, turned):
        build(m)
    return add


def ball(at, radius, squash, m):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=radius, segments=64, ring_count=32, location=at)
    o = bpy.context.object
    o.scale.z = squash
    o.data.materials.append(m)
    for p in o.data.polygons:
        p.use_smooth = True
    return o


def pins(turned):
    """Each cylinder's x, crank pin and wrist pin height at a crank angle."""
    for x, base in zip(XS, ANGLES):
        a = math.radians(base + turned)
        pin = Vector((x, THROW * math.sin(a), THROW * math.cos(a)))
        yield x, pin, pin.z + math.sqrt(ROD ** 2 - pin.y ** 2)


# ---- moving parts: shapes are added for each pose ----

def domes(tall, finish):
    def add(m, turned):
        for x, _, wrist in pins(turned):
            cap = ball((x, 0, wrist + 0.30), 0.26, tall, bought(finish))
            cap.name = 'dome'
    return add


def rings(finish, heights=(0.23, 0.17, 0.11)):
    def add(m, turned):
        for x, _, wrist in pins(turned):
            for h in heights:
                torus((x, 0, wrist + h), (0, 0, 1), 0.392, 0.018, bought(finish))
    return add


def crown(finish, radius=0.30):
    def add(m, turned):
        for x, _, wrist in pins(turned):
            cyl((x, 0, wrist + 0.29), (x, 0, wrist + 0.315), radius, bought(finish), 0.008)
    return add


def dish(m, turned):
    for x, _, wrist in pins(turned):
        torus((x, 0, wrist + 0.31), (0, 0, 1), 0.25, 0.035, bought('forged'))
        cyl((x, 0, wrist + 0.29), (x, 0, wrist + 0.305), 0.22, bought('black'), 0.004)


def both(*adds):
    def add(m, turned):
        for one in adds:
            one(m, turned)
    return add


def flanges(wide, finish):
    """Beams down each side of the connecting rods."""
    def add(m, turned):
        for x, pin, wrist in pins(turned):
            top = Vector((x, 0, wrist))
            along = (top - pin).normalized()
            for side in (-1, 1):
                off = Vector((side * wide, 0, 0))
                cyl(pin + along * 0.2 + off, top - along * 0.16 + off, 0.028, bought(finish), 0.006)
    return add


def weights(radius, finish):
    """Faces on the crank's counterweights."""
    def add(m, turned):
        for x, pin, _ in pins(turned):
            away = Vector((0, -pin.y, -pin.z)).normalized()
            for dx in (-0.32, 0.32):
                at = Vector((x + dx, 0, 0)) + away * 0.28
                cyl(at - Vector((0.012, 0, 0)), at + Vector((0.012, 0, 0)), radius, bought(finish), 0.006)
    return add


def collars(finish, radius=0.135):
    """Retainers on top of the valve springs."""
    def add(m, turned):
        for x in XS:
            for y in (-0.3, 0.3):
                cyl((x, y * 0.86, 2.90), (x, y * 0.86, 2.95), radius, bought(finish), 0.01)
    return add


def cam_ends(finish, bands):
    def add(m, turned):
        for y in (-0.44, 0.44):
            for k in range(bands):
                x = -0.62 + k * (1.24 / max(bands - 1, 1))
                torus((x, y, 3.08), (1, 0, 0), 0.11, 0.035, bought(finish))
    return add


# ---- parts that hold still: shapes are added once ----



def pan(deep, finish):
    def build(m):
        box(-1.95, 1.95, -0.70, 0.58, -1.24 - deep, -1.18, bought(finish), 0.06)
        for k in range(12):
            x = -1.8 + k * 0.32
            box(x, x + 0.06, 0.58, 0.66, -1.24 - deep, -0.9, bought(finish), 0.01)
    return still(build)


@still
def dry_sump(m):
    for x in (-1.2, -0.4, 0.4):
        cyl((x, 0.75, -1.05), (x + 0.7, 0.75, -1.05), 0.17, bought('billet'), 0.04)
    pipe([(1.1, 0.75, -1.05), (1.8, 0.9, -0.7), (2.35, 0.9, 0.2)], 0.07, bought('raceblue'))
    cyl((2.35, 0.9, 0.2), (2.35, 0.9, 1.0), 0.24, bought('billet'), 0.08)


def studs(finish):
    def build(m):
        for x in (-2.0, -1.0, 0.0, 1.0, 2.0):
            cyl((x, 0.55, 2.24), (x, 0.55, 2.42), 0.05, bought(finish), 0.006, 6)
            cyl((x, 0.55, 2.22), (x, 0.55, 2.26), 0.09, bought('forged'), 0.006)
    return still(build)


def gear_spokes(finish):
    def build(m):
        for y in (-0.44, 0.44):
            torus((2.47, y, 3.08), (1, 0, 0), 0.25, 0.04, bought(finish))
            for k in range(3):
                a = k / 3 * 2 * math.pi
                cyl((2.47, y, 3.08), (2.47, y + 0.25 * math.sin(a), 3.08 + 0.25 * math.cos(a)), 0.04,
                    bought(finish), 0.008)
    return still(build)


def pod(m, x, y, z, radius, finish):
    cyl((x, y, z), (x, y, z + 0.55), radius, bought(finish), 0.08, r2=radius * 0.8)
    cyl((x, y, z + 0.55), (x, y, z + 0.59), radius * 0.45, bought('polished'), 0.01)


@still
def cold_air(m):
    pipe([(2.15, -1.35, 3.05), (2.7, -1.35, 3.05), (3.05, -1.0, 2.9), (3.1, -0.6, 2.9)], 0.22, bought('polished'))
    cyl((3.1, -0.65, 2.9), (3.1, -0.05, 2.9), 0.36, bought('raceblue'), 0.08, r2=0.24)


def turbo(size, finish, housing='iron', scrolls=1):
    def build(m):
        at = Vector((2.55, -1.2, 1.9))
        hot = bought('copper') if housing == 'iron' else bought(housing)
        torus(at, (1, 0, 0), 0.36 * size, 0.19 * size, bought(finish))
        cyl(at + Vector((-0.2, 0, 0)), at + Vector((0.28 * size, 0, 0)), 0.27 * size, bought(finish), 0.04)
        cyl(at + Vector((0.28 * size, 0, 0)), at + Vector((0.32 * size, 0, 0)), 0.17 * size, bought('polished'), 0.004)
        cyl(at + Vector((0.32 * size, 0, 0)), at + Vector((0.40 * size, 0, 0)), 0.06, bought('black'), 0.01)
        torus(at + Vector((-0.45, 0, 0)), (1, 0, 0), 0.28 * size, 0.16 * size, hot)
        for k in range(scrolls):
            pipe([at + Vector((-0.45, 0, -0.2)), at + Vector((-0.6 - k * 0.2, 0.1, -0.8))], 0.13, hot)
        pipe([at + Vector((0, 0, 0.5 * size)), Vector((2.6, -1.35, 2.9)), Vector((2.15, -1.35, 3.05))],
             0.15 + 0.05 * size, bought('polished'))
    return still(build)


@still
def throttle_stacks(m):
    for x in XS:
        cyl((x, -1.35, 3.25), (x, -1.45, 3.75), 0.14, bought('polished'), 0.02, r2=0.22)
        torus((x, -1.47, 3.75), (0, -0.2, 1), 0.22, 0.03, bought('billet'))


@still
def supercharger(m):
    box(-1.5, 1.5, -1.65, -1.05, 3.35, 3.85, bought('polished'), 0.18)
    for k in range(9):
        x = -1.35 + k * 0.33
        box(x, x + 0.09, -1.66, -1.04, 3.85, 3.94, bought('black'), 0.02)
    cyl((1.5, -1.35, 3.6), (1.95, -1.35, 3.6), 0.17, bought('billet'), 0.03)
    cyl((1.95, -1.35, 3.6), (2.05, -1.35, 3.6), 0.30, bought('black'), 0.02)


def runners(finish, radius, lift):
    def build(m):
        for x in XS:
            pipe([(x, -0.62, 2.55), (x, -0.98, 2.75 + lift), (x, -1.10, 3.25 + lift), (x, -1.35, 3.25)], radius,
                 bought(finish))
    return still(build)


@still
def plenum(m):
    box(-1.95, 1.8, -1.68, -1.02, 2.76, 3.36, bought('billet'), 0.09)
    for k in range(10):
        x = -1.8 + k * 0.38
        cyl((x, -1.69, 2.86), (x, -1.70, 2.86), 0.04, bought('black'), 0.004, 6)


def throttle_body(radius, finish):
    def build(m):
        cyl((1.82, -1.35, 3.05), (2.18, -1.35, 3.05), radius, bought(finish), 0.03)
        torus((2.18, -1.35, 3.05), (1, 0, 0), radius, 0.025, bought('polished'))
    return still(build)


def controller(electronic):
    def build(m):
        cyl((1.5, -1.9, 2.4), (1.85, -1.9, 2.4), 0.26, bought('billet' if electronic else 'raceblue'), 0.06)
        if electronic:
            box(1.1, 1.45, -2.1, -1.75, 2.2, 2.6, bought('black'), 0.04)
            box(1.16, 1.39, -1.75, -1.73, 2.42, 2.52, bought('racegreen'), 0.004)
    return still(build)


def cooler(wide, tall, finish, water=False):
    def build(m):
        box(2.72, 3.0, 0.55 - wide, 0.55 + wide, -0.9, -0.9 + tall, bought(finish), 0.05)
        for k in range(int(wide * 10)):
            y = 0.62 - wide + k * 0.18
            box(3.0, 3.03, y, y + 0.05, -0.84, -0.96 + tall, bought('black'), 0.004)
        if water:
            cyl((2.6, 0.55, -0.9 + tall), (2.6, 0.55, -0.6 + tall), 0.2, bought('raceblue'), 0.05)
            pipe([(2.6, 0.55, -0.7 + tall), (2.4, 1.0, 0.5), (2.2, 0.7, 1.2)], 0.06, bought('raceblue'))
    return still(build)


def headers(finish, radius, equal):
    def build(m):
        for i, x in enumerate(XS):
            reach = 0.25 if equal else 0.0
            pipe([(x, -0.64, 2.22), (x, -1.05 - reach, 2.05), (x * (1.0 if equal else 0.7), -1.28 - reach, 1.35),
                  (-0.2 + i * 0.13, -1.15, 0.55)], radius, bought(finish))
    return still(build)


def exhaust(radius, finish):
    def build(m):
        pipe([(0, -1.15, 0.3), (-0.2, -1.15, -0.45), (-1.0, -1.15, -0.72), (-3.0, -1.15, -0.72)], radius,
             bought(finish))
        cyl((-2.95, -1.15, -0.72), (-2.0, -1.15, -0.72), radius * 1.7, bought(finish), 0.1)
        torus((-3.0, -1.15, -0.72), (1, 0, 0), radius, 0.04, bought('polished'))
    return still(build)


def bottles(radius, count, finish):
    def build(m):
        for k in range(count):
            x = -2.75 - k * (radius * 2 + 0.05)
            cyl((x, 1.25, -0.75), (x, 1.25, 0.55), radius, bought(finish), 0.14)
            cyl((x, 1.25, 0.55), (x, 1.25, 0.72), 0.09, bought('polished'), 0.015, 8)
            torus((x, 1.25, -0.1), (0, 0, 1), radius + 0.01, 0.03, bought('billet'))
        pipe([(-2.75, 1.25, 0.72), (-2.4, 0.9, 1.5), (-2.2, -0.5, 3.2), (-1.9, -1.2, 3.25)], 0.035,
             bought('polished'))
    return still(build)


def injector_set(finish, length):
    def build(m):
        for x in XS:
            cyl((x + 0.18, -0.76, 2.70), (x + 0.18, -0.76 - length * 0.5, 2.70 + length), 0.065, bought(finish), 0.01)
    return still(build)


def pumps(finish, count, surge):
    def build(m):
        for k in range(count):
            x = -1.9 + k * 0.45
            cyl((x, -1.75, 0.3), (x, -1.75, 0.95), 0.2, bought(finish), 0.05)
            cyl((x, -1.75, 0.95), (x, -1.75, 1.08), 0.09, bought('polished'), 0.01, 6)
        if surge:
            cyl((-1.0, -1.75, 0.25), (-1.0, -1.75, 1.25), 0.24, bought('billet'), 0.08)
    return still(build)


def tank(finish, band):
    def build(m):
        box(-2.9, -2.3, -2.05, -1.5, 0.2, 1.15, bought(finish), 0.12)
        box(-2.93, -2.27, -2.08, -1.47, 0.55, 0.78, bought(band), 0.03)
        cyl((-2.6, -1.78, 1.15), (-2.6, -1.78, 1.28), 0.13, bought('polished'), 0.02)
    return still(build)


def coils(finish, box_too=False):
    def build(m):
        for x in XS:
            box(x - 0.14, x + 0.14, -0.2, 0.2, 3.38, 3.64, bought(finish), 0.05)
        if box_too:
            box(1.7, 2.1, -0.35, 0.15, 3.5, 3.85, bought('racered'), 0.06)
    return still(build)


def computer(finish, boxes, knock):
    def build(m):
        for k in range(boxes):
            x = 0.35 + k * 1.0
            box(x, x + 0.9, -2.15, -1.65, 3.55, 3.95, bought(finish), 0.07)
            box(x + 0.15, x + 0.55, -1.66, -1.62, 3.66, 3.84, bought('racegreen'), 0.004)
        if knock:
            pipe([(0.8, -1.7, 3.55), (0.6, -1.0, 3.0), (0.2, -0.6, 2.6)], 0.03, bought('orange'))
            cyl((0.2, -0.64, 2.6), (0.2, -0.56, 2.6), 0.08, bought('gold'), 0.01, 6)
    return still(build)


def core(thick, finish, oil=False, duct=False):
    def build(m):
        box(3.2, 3.42 + thick, -1.15, 0.15, 0.35, 2.35, bought('black'), 0.05)
        for k in range(14):
            z = 0.48 + k * 0.13
            box(3.17, 3.45 + thick, -1.08, 0.08, z, z + 0.035, bought(finish), 0.008)
        for z in (0.25, 2.33):
            box(3.15, 3.47 + thick, -1.2, 0.2, z, z + 0.14, bought(finish), 0.04)
        pipe([(3.25, -0.2, 2.3), (2.75, -0.2, 2.35), (2.25, -0.1, 2.05)], 0.11, bought('raceblue'))
        if oil:
            box(3.25, 3.45, -1.1, 0.1, -0.05, 0.22, bought('billet'), 0.03)
        if duct:
            box(3.5 + thick, 3.9, -1.2, 0.2, 2.4, 2.48, bought('carbon'), 0.02)
            box(3.5 + thick, 3.9, -1.2, 0.2, 0.18, 0.26, bought('carbon'), 0.02)
    return still(build)


# part: the looks of its second and later options, as (finish for the stock shapes or KEEP, extra shapes or KEEP,
# whether the extra shapes take the place of the stock ones)
LOOKS = {
    'pistons': [('forged', dish, False), ('forged', domes(0.45, 'polished'), False), ('matte', KEEP, False),
                ('polished', crown('black', 0.24), False), ('ceramic', both(domes(0.75, 'ceramic'), rings('gold')), False)],
    'rods': [('forged', flanges(0.085, 'forged'), False), ('billet', flanges(0.1, 'racered'), False),
             ('matte', KEEP, False), ('titanium', flanges(0.085, 'titanium'), False)],
    'crank': [('polished', KEEP, False), ('forged', weights(0.17, 'gold'), False),
              ('billet', weights(0.2, 'racered'), False)],
    'oiling': [('black', pan(0.12, 'black'), False), ('billet', dry_sump, False)],
    'gasket': [('black', studs('black'), False), ('copper', studs('gold'), False), ('polished', KEEP, False)],
    'cams': [('polished', cam_ends('raceblue', 2), False), ('polished', cam_ends('racered', 3), False),
             ('black', cam_ends('orange', 4), False), ('forged', cam_ends('purple', 3), False)],
    'camgears': [('raceblue', gear_spokes('gold'), False)],
    'springs': [('raceblue', KEEP, False), ('titanium', collars('titanium'), False),
                ('gold', collars('polished', 0.11), False)],
    'head': [('polished', KEEP, False), ('billet', KEEP, False)],
    'induction': [
        (KEEP, cold_air, False), (KEEP, turbo(0.75, 'billet'), False), (KEEP, turbo(0.95, 'billet'), False),
        (KEEP, turbo(1.2, 'billet'), False), (KEEP, throttle_stacks, True),
        (KEEP, turbo(0.95, 'polished', 'black'), False), (KEEP, turbo(1.15, 'polished', 'black'), False),
        (KEEP, turbo(1.35, 'black', 'ceramic', 2), False), (KEEP, supercharger, True),
    ],
    'manifold': [('black', runners('black', 0.17, -0.18), False), ('polished', runners('polished', 0.13, 0.3), False),
                 ('billet', plenum, False)],
    'throttle': [(KEEP, throttle_body(0.28, 'billet'), True), (KEEP, throttle_body(0.34, 'raceblue'), True)],
    'wastegate': [(KEEP, controller(False), True), (KEEP, controller(True), True)],
    'intercooler': [(KEEP, cooler(0.75, 0.65, 'billet'), True), (KEEP, cooler(0.95, 0.95, 'polished'), True),
                    (KEEP, cooler(0.6, 0.75, 'billet', True), True)],
    'exman': [(KEEP, headers('polished', 0.125, False), True), (KEEP, headers('titanium', 0.12, True), True)],
    'exhaust': [(KEEP, exhaust(0.20, 'billet'), True), (KEEP, exhaust(0.24, 'polished'), True),
                (KEEP, exhaust(0.28, 'titanium'), True)],
    'nitrous': [(KEEP, bottles(0.26, 1, 'raceblue'), True), (KEEP, bottles(0.32, 1, 'raceblue'), True),
                (KEEP, bottles(0.28, 2, 'raceblue'), True)],
    'injectors': [('raceblue', injector_set('raceblue', 0.3), False), ('purple', injector_set('purple', 0.4), False),
                  ('yellow', injector_set('yellow', 0.34), False), ('racegreen', injector_set('racegreen', 0.48), False)],
    'pump': [(KEEP, pumps('billet', 1, False), True), (KEEP, pumps('black', 1, False), True),
             (KEEP, pumps('billet', 2, True), True)],
    'fuel': [(KEEP, tank('racered', 'polished'), True), (KEEP, tank('racegreen', 'yellow'), True),
             (KEEP, tank('polished', 'raceblue'), True)],
    'ignition': [('black', coils('black'), False), ('black', coils('racered', True), False),
                 ('polished', KEEP, False)],
    'ecu': [(KEEP, computer('black', 2, False), True), (KEEP, computer('racered', 1, False), True),
            (KEEP, computer('polished', 1, True), True)],
    'cooling': [(KEEP, core(0.0, 'polished'), True), (KEEP, core(0.08, 'billet', oil=True), True),
                (KEEP, core(0.16, 'black', oil=True, duct=True), True)],
}
# Bought parts that are not on a stock car at all, so their first option has no picture.
NOTHING_FIRST = ('nitrous', 'intercooler')
