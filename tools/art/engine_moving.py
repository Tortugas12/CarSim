"""The parts of the engine that move, posed at a crank angle."""
import math

from mathutils import Vector

from shapes import boolean, box, cyl, helix, pipe, torus
from tags import mark
from layout import ANGLES, BORE, DECK, PHASES, ROD, THROW, XS

LIFT = 0.12


def crank_train(m, turned):
    """Crankshaft, rods and pistons. It looks the same again after one turn."""
    cast, iron, alloy, steel, bright, dark, rubber, red, cut, brass, blue, white, header, crinkle = (m[k] for k in ['cast', 'iron', 'alloy', 'steel', 'bright', 'dark', 'rubber', 'red', 'cut', 'brass', 'blue', 'white', 'header', 'crinkle'])
    # bottom end
    for x, base in zip(XS, ANGLES):
        deg = base + turned
        pin = Vector((x, THROW * math.sin(math.radians(deg)), THROW * math.cos(math.radians(deg))))
        cyl((x - 0.22, pin.y, pin.z), (x + 0.22, pin.y, pin.z), 0.13, bright)
        for dx in (-0.25, 0.25):
            # web and counterweight
            pipe([(x + dx, 0, 0), (x + dx, pin.y, pin.z)], 0.12, steel, 2)
            cyl((x + dx - 0.06, pin.y, pin.z), (x + dx + 0.06, pin.y, pin.z), 0.18, steel)
            w = cyl((x + dx - 0.055, 0, 0), (x + dx + 0.055, 0, 0), 0.47, iron, 0.015)
            d = Vector((0, -pin.y, -pin.z)).normalized()
            keep = box(-0.2, 0.2, -0.6, 0.6, -0.6, 0.6, iron, 0)
            keep.location = Vector((x + dx, 0, 0)) + d * 0.62
            keep.rotation_euler = (math.atan2(-d.y, d.z), 0, 0)
            boolean(w, keep, 'INTERSECT')
        mark('crank')
        # rod and piston
        wrist = pin.z + math.sqrt(ROD ** 2 - pin.y ** 2)
        top = Vector((x, 0, wrist))
        rod_dir = (top - pin).normalized()
        cyl(pin + rod_dir * 0.14, top - rod_dir * 0.08, 0.075, alloy, 0.01, r2=0.062)
        for off in (-0.062, 0.062):
            cyl(pin + rod_dir * 0.2 + Vector((0, off, 0)) * 0.9, top - rod_dir * 0.14 + Vector((0, off, 0)) * 0.6, 0.028, alloy)
        cyl((x - 0.14, pin.y, pin.z), (x + 0.14, pin.y, pin.z), 0.21, alloy, 0.02)
        boss = cyl((x - 0.145, pin.y, pin.z), (x + 0.145, pin.y, pin.z), 0.135, bright, 0.004)
        for s in (-0.17, 0.17):
            cyl((x - 0.07, pin.y, pin.z + s), (x + 0.07, pin.y, pin.z + s), 0.035, dark)
        mark('rods')
        cyl((x - 0.12, 0, wrist), (x + 0.12, 0, wrist), 0.13, alloy)
        crown = wrist + 0.30
        piston = cyl((x, 0, wrist - 0.20), (x, 0, crown), BORE - 0.008, alloy, 0.018)
        boolean(piston, cyl((x, 0, wrist - 0.6), (x, 0, wrist + 0.04), BORE - 0.09, dark, 0))
        boolean(piston, box(x - 1, x + 1, -0.13, 0.13, wrist - 0.6, wrist - 0.06, dark, 0))
        for k, h in enumerate((0.23, 0.17, 0.11)):
            torus((x, 0, wrist + h), (0, 0, 1), BORE - 0.012, 0.016, dark if k else steel)
        for s in (-1, 1):
            cyl((x + s * 0.06, BORE - 0.05, wrist), (x + s * 0.06, BORE + 0.0, wrist), 0.07, bright)
        mark('pistons')


def lift_at(degrees, opens):
    """How far a valve is open, 0 to 1, when its stroke starts [opens] degrees into the cycle."""
    into = (degrees - opens) % 720
    return math.sin(math.radians(into)) if into < 180 else 0.0


def valve_gear(m, turned):
    """Valves, springs and cams. It looks the same again after two turns of the crank."""
    cast, iron, alloy, steel, bright, dark, rubber, red, cut, brass, blue, white, header, crinkle = (m[k] for k in ['cast', 'iron', 'alloy', 'steel', 'bright', 'dark', 'rubber', 'red', 'cut', 'brass', 'blue', 'white', 'header', 'crinkle'])
    for x, phase in zip(XS, PHASES):
        degrees = turned + phase
        for y, ang, opens in ((-0.27, 16, 0), (0.27, -16, 540)):
            open_by = lift_at(degrees, opens)
            t = math.radians(ang)
            up = Vector((0, y / abs(y) * math.sin(abs(t)), math.cos(t)))
            base = Vector((x, y * 0.62, DECK + 0.06)) - up * (LIFT * open_by)
            cyl(base, base + up * 0.03, 0.17, steel, 0.008)
            cyl(base + up * 0.02, base + up * 0.12, 0.15, steel, 0.004, r2=0.04)
            cyl(base, base + up * 0.80, 0.036, bright)
            top = base + up * (0.72 + LIFT * open_by)
            a = base + up * (0.32 + LIFT * open_by)
            wire = helix(0, 0, 0, max((top - a).length - LIFT * open_by, 0.2), 0.105, 0.024, 5.2,
                         blue if y < 0 else red)
            wire.location = Vector((x, y * 0.62, DECK + 0.06)) + up * 0.32
            wire.rotation_mode = 'QUATERNION'
            wire.rotation_quaternion = up.to_track_quat('Z', 'Y')
            cap = base + up * 0.72
            cyl(cap, cap + up * 0.04, 0.13, steel, 0.006)
            cyl(cap + up * 0.04, cap + up * 0.17, 0.12, bright, 0.012)
            mark('springs')
            # the cam turns once for every two turns of the crank
            lobe = math.radians((degrees - opens - 90) / 2 + 180)
            cam = y / abs(y) * 0.44
            cyl((x - 0.11, cam, 3.08), (x + 0.11, cam, 3.08), 0.14, bright, 0.02)
            nose = Vector((0, 0.075 * math.sin(lobe), 0.075 * math.cos(lobe)))
            cyl(Vector((x - 0.11, cam, 3.08)) + nose, Vector((x + 0.11, cam, 3.08)) + nose, 0.095, bright, 0.02)
            mark('cams')
