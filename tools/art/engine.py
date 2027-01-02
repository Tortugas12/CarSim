"""Renders the 3D engine view into the app, as pictures that the app stacks for any build.

    engine.py [width] [samples] [minutes]

- `base_N` is everything no part choice changes, from worn out (0) to clean (2).
- `o_PART_CHOICE` is one choice of a part, cut away wherever another part is in front of it. Moving parts have a
  picture for each step of their cycle, `_NN`.
- `p_PART_CHOICE` is the same with nothing in front of it, for showing it through a see-through engine.

It can be stopped at any time and run again: finished pictures are skipped. After [minutes] it stops by itself.
`engine_pictures.json` beside this file remembers where each picture goes, and `places.txt` for the app is
written from it.
"""
import json
import pathlib
import sys
import time

import bpy
from bpy_extras.object_utils import world_to_camera_view
from mathutils import Vector

HERE = pathlib.Path(__file__).parent
sys.path.insert(0, str(HERE))
import engine_extras  # noqa: E402
import engine_moving  # noqa: E402
import engine_rig  # noqa: E402
import engine_still  # noqa: E402
import finishes  # noqa: E402
import shapes  # noqa: E402
from layout import DECK, XS  # noqa: E402
from options import KEEP, LOOKS, NOTHING_FIRST  # noqa: E402
from tags import REST  # noqa: E402

OUT = HERE.parents[1] / 'render/src/main/resources/engine'
DONE = HERE / 'engine_pictures.json'
STEP = 20
MOVING = {'pistons': 360, 'rods': 360, 'crank': 360, 'springs': 720, 'cams': 720}
ASSEMBLIES = {360: engine_moving.crank_train, 720: engine_moving.valve_gear}
MARGIN = 0.006
# Only on the car once bought.
EXTRAS = ('nitrous', 'intercooler', 'wastegate')


class Studio:
    """The scene with the still engine in it, and the record of what has been rendered."""

    def __init__(self, width, samples, minutes):
        bpy.ops.wm.read_factory_settings(use_empty=True)
        finishes.forget()
        self.m = shapes.materials()
        engine_still.build(self.m)
        engine_extras.build(self.m)
        engine_rig.build()
        # Everything as built, the hidden cutting shapes included. Whatever comes later is cleared away.
        self.built = set(bpy.context.scene.collection.objects)
        self.still = [o for o in bpy.context.scene.collection.objects if o.type in ('MESH', 'CURVE')
                      and not o.hide_render]
        self.stock = {o: [s.material for s in o.material_slots] for o in self.still}
        self.ends = time.monotonic() + minutes * 60
        scene = bpy.context.scene
        scene.render.engine = 'CYCLES'
        scene.cycles.samples, scene.cycles.use_denoising, scene.cycles.seed = samples, True, 1
        scene.render.resolution_x, scene.render.resolution_y = width, round(width * 38 / 45)
        scene.render.film_transparent = True
        scene.render.use_persistent_data = True
        scene.view_settings.view_transform = 'AgX'
        scene.view_settings.look = 'AgX - Medium High Contrast'
        self.done = json.loads(DONE.read_text()) if DONE.exists() else {'pictures': {}, 'spots': {}}
        self.done['width'], self.done['height'] = scene.render.resolution_x, scene.render.resolution_y

    def pixel(self, share_x, share_y):
        return [round(share_x * self.done['width']), round((1 - share_y) * self.done['height'])]

    def extent(self, objects):
        scene = bpy.context.scene
        bpy.context.view_layer.update()
        seen = [world_to_camera_view(scene, scene.camera, o.matrix_world @ Vector(corner))
                for o in objects for corner in o.bound_box]
        return (max(min(p.x for p in seen) - MARGIN, 0), max(min(p.y for p in seen) - MARGIN, 0),
                min(max(p.x for p in seen) + MARGIN, 1), min(max(p.y for p in seen) + MARGIN, 1))

    def has(self, name):
        return name in self.done['pictures'] and (OUT / f'{name}.webp').exists()

    def render(self, name, box):
        if time.monotonic() > self.ends:
            raise TimeoutError
        size = bpy.context.scene.render
        size.use_border = size.use_crop_to_border = True
        size.border_min_x, size.border_min_y, size.border_max_x, size.border_max_y = box
        image = size.image_settings
        image.file_format, image.color_mode, image.quality = 'WEBP', 'RGBA', 86
        size.filepath = str(OUT / f'{name}.webp')
        bpy.ops.render.render(write_still=True)
        self.done['pictures'][name] = self.pixel(box[0], box[3])
        DONE.write_text(json.dumps(self.done, separators=(',', ':'), sort_keys=True))

    def reset(self):
        """The stock still engine, as built. The extras that have to be bought are hidden."""
        for o in self.still:
            o.hide_render, o.is_holdout = o['part'] in EXTRAS, False
            for slot, material in zip(o.material_slots, self.stock[o]):
                slot.material = material

    def dressed(self, part, choice, turned=0):
        """Adds and refinishes shapes until [part] looks like [choice]. Returns its shapes and the added ones."""
        before = set(bpy.context.scene.collection.objects)
        own = [o for o in self.still if o['part'] == part]
        for o in own:  # an extra that has to be bought was hidden by the reset
            o.hide_render = False
        if part in MOVING:
            ASSEMBLIES[MOVING[part]](self.m, turned)
            # The hidden ones are cutting tools, which must stay hidden.
            own = [o for o in bpy.context.scene.collection.objects
                   if o not in before and o.get('part') == part and not o.hide_render]
        others = [o for o in bpy.context.scene.collection.objects if o not in before and o not in own]
        finish, extra, replaces = LOOKS[part][choice - 1] if choice else (KEEP, KEEP, False)
        for o in own:
            for slot in o.material_slots:
                if choice == 0:
                    slot.material = finishes.worn(slot.material)
                elif finish is not KEEP and slot.material.name.split('.')[0] not in ('cut', 'rubber', 'dark'):
                    slot.material = finishes.bought(finish)
        added = []
        if extra is not KEEP:
            known = set(bpy.context.scene.collection.objects)
            extra(self.m, turned)
            added = [o for o in bpy.context.scene.collection.objects
                     if o not in known and o.type in ('MESH', 'CURVE') and not o.hide_render]
        if replaces:
            for o in own:
                o.hide_render = True
            own = []
        return own + added, others + added

    def clear(self):
        for o in [o for o in bpy.context.scene.collection.objects if o not in self.built]:
            bpy.data.objects.remove(o)
        self.reset()


def base(studio):
    """What no choice changes, cleaning up in three steps."""
    for level, amount in enumerate((1.0, 0.5, 0.0)):
        name = f'base_{level}'
        if studio.has(name):
            continue
        studio.reset()
        for o in studio.still:
            o.is_holdout = o['part'] != REST
            if o['part'] == REST:
                for slot in o.material_slots:
                    slot.material = finishes.worn(slot.material, amount)
        studio.render(name, (0, 0, 1, 1))
    studio.reset()


def still_part(studio, part, choice):
    names = f'o_{part}_{choice}', f'p_{part}_{choice}'
    if all(studio.has(n) for n in names):
        return
    studio.reset()
    own, made = studio.dressed(part, choice)
    box = studio.extent(own)
    for o in studio.still:
        o.is_holdout = o['part'] != part
    studio.render(names[0], box)
    for o in studio.still:
        o.hide_render = o.hide_render or o['part'] != part
    studio.render(names[1], box)
    if choice == 0 or part not in studio.done['spots']:
        studio.done['spots'][part] = studio.pixel((box[0] + box[2]) / 2, (box[1] + box[3]) / 2)
    studio.clear()


def reach(studio, part, choice):
    """One crop for every frame of a moving part."""
    boxes = []
    for turned in range(0, MOVING[part], 90):
        studio.reset()
        own, made = studio.dressed(part, choice, turned)
        boxes.append(studio.extent(own))
        studio.clear()
    return (min(b[0] for b in boxes), min(b[1] for b in boxes), max(b[2] for b in boxes), max(b[3] for b in boxes))


def moving_part(studio, part, choice):
    frames = MOVING[part] // STEP
    wanted = [f'{kind}_{part}_{choice}_{f:02}' for f in range(frames) for kind in 'op']
    if all(studio.has(n) for n in wanted):
        return
    box = reach(studio, part, choice)
    for frame in range(frames):
        names = f'o_{part}_{choice}_{frame:02}', f'p_{part}_{choice}_{frame:02}'
        if all(studio.has(n) for n in names):
            continue
        studio.reset()
        own, made = studio.dressed(part, choice, frame * STEP)
        for o in studio.still + made:
            o.is_holdout = o not in own
        studio.render(names[0], box)
        for o in studio.still + made:
            o.hide_render = o.hide_render or o not in own
        studio.render(names[1], box)
        if choice == 0 and frame == 0:
            studio.done['spots'][part] = studio.pixel((box[0] + box[2]) / 2, (box[1] + box[3]) / 2)
        studio.clear()


def write_places(done):
    """Writes what the app reads, with the picture trimmed to what has been drawn."""
    from PIL import Image  # noqa: PLC0415
    corners = done['pictures']
    left, top, right, bottom = done['width'], done['height'], 0, 0
    for name, (x, y) in corners.items():
        solid = Image.open(OUT / f'{name}.webp').getchannel('A').point(lambda a: 255 if a > 8 else 0).getbbox()
        if solid:
            left, top = min(left, x + solid[0]), min(top, y + solid[1])
            right, bottom = max(right, x + solid[2]), max(bottom, y + solid[3])
    lines = [f'size {right - left} {bottom - top}', f'frames turn {360 // STEP}', f'frames cycle {720 // STEP}']
    lines += [f'picture {name} {x - left} {y - top}' for name, (x, y) in sorted(corners.items())]
    lines += [f'spot {part} {x - left} {y - top}' for part, (x, y) in sorted(done['spots'].items())]
    lines += [f'cylinder{i} {x - left} {y - top}' for i, (x, y) in enumerate(done['cylinders'])]
    (OUT / 'places.txt').write_text('\n'.join(lines) + '\n')


def main(width=1100, samples=16, minutes=100):
    OUT.mkdir(parents=True, exist_ok=True)
    studio = Studio(width, samples, minutes)
    scene = bpy.context.scene
    studio.done['cylinders'] = []
    for x in reversed(XS):  # cylinder 1 first
        seen = world_to_camera_view(scene, scene.camera, Vector((x, 0, DECK)))
        studio.done['cylinders'].append(studio.pixel(seen.x, seen.y))
    try:
        base(studio)
        for part in LOOKS:
            for choice in range(len(LOOKS[part]) + 1):
                if choice == 0 and part in NOTHING_FIRST:
                    continue
                (moving_part if part in MOVING else still_part)(studio, part, choice)
                print('FINISHED', part, choice, len(studio.done['pictures']), flush=True)
        print('ALL DONE', flush=True)
    except TimeoutError:
        print('OUT OF TIME, run again', flush=True)
    write_places(studio.done)


if __name__ == '__main__':
    main(*(int(v) for v in sys.argv[1:]))
