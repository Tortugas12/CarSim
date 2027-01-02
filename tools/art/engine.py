"""Renders the 3D engine view into the app: the still engine, frames of what moves, and each part by itself.

    engine.py [width] [samples]

- `still` is the engine without its moving parts and without the extras that have to be bought.
- `turn_NN` and `cycle_NN` are the moving parts, cut away wherever something still is in front of them.
- `part_ID` is one part with nothing in front of it, for showing it through a see-through engine.
- `places.txt` says where each picture goes, and where each part is.
"""
import pathlib
import sys

import bpy
from bpy_extras.object_utils import world_to_camera_view
from mathutils import Vector

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import engine_extras  # noqa: E402
import engine_moving  # noqa: E402
import engine_rig  # noqa: E402
import engine_still  # noqa: E402
import shapes  # noqa: E402
from tags import REST  # noqa: E402
from layout import DECK, XS  # noqa: E402

OUT = pathlib.Path(__file__).parents[2] / 'render/src/main/resources/engine'
STEP = 20
# The moving parts by the length of their cycle in crank degrees.
MOVING = {'turn': (engine_moving.crank_train, 360), 'cycle': (engine_moving.valve_gear, 720)}
MOVERS = {'turn': ('pistons', 'rods', 'crank'), 'cycle': ('springs', 'cams')}
# Only on the car once bought, so they are not part of the still picture.
EXTRAS = ('nitrous', 'intercooler', 'wastegate')
MARGIN = 0.008


def shapes_now():
    return [o for o in bpy.context.scene.collection.objects if o.type in ('MESH', 'CURVE', 'FONT')]


def posed(build, m, turned):
    """Poses a moving assembly and returns the shapes it is made of."""
    before = set(bpy.context.scene.collection.objects)
    build(m, turned)
    return [o for o in bpy.context.scene.collection.objects if o not in before]


def remove(objects):
    for o in objects:
        bpy.data.objects.remove(o)


def extent(objects):
    """The part of the picture [objects] cover, as left, bottom, right and top shares."""
    scene = bpy.context.scene
    bpy.context.view_layer.update()
    seen = [world_to_camera_view(scene, scene.camera, o.matrix_world @ Vector(corner))
            for o in objects if not o.hide_render for corner in o.bound_box]
    return (min(p.x for p in seen), min(p.y for p in seen), max(p.x for p in seen), max(p.y for p in seen))


def around(boxes):
    return (max(min(b[0] for b in boxes) - MARGIN, 0), max(min(b[1] for b in boxes) - MARGIN, 0),
            min(max(b[2] for b in boxes) + MARGIN, 1), min(max(b[3] for b in boxes) + MARGIN, 1))


def render(name, places, box=None):
    """Renders what is visible to NAME.webp, cropped to [box], and notes where it goes."""
    scene = bpy.context.scene
    size = scene.render
    size.use_border = size.use_crop_to_border = box is not None
    if box:
        size.border_min_x, size.border_min_y, size.border_max_x, size.border_max_y = box
        places['pictures'][name] = [round(box[0] * size.resolution_x),
                                    round((1 - box[3]) * size.resolution_y)]
    image = size.image_settings
    image.file_format, image.color_mode, image.quality = 'WEBP', 'RGBA', 88
    size.filepath = str(OUT / f'{name}.webp')
    bpy.ops.render.render(write_still=True)


def setup(width, samples):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    m = shapes.materials()
    engine_still.build(m)
    engine_extras.build(m)
    engine_rig.build()
    scene = bpy.context.scene
    scene.render.engine = 'CYCLES'
    scene.cycles.samples, scene.cycles.use_denoising, scene.cycles.seed = samples, True, 1
    scene.render.resolution_x, scene.render.resolution_y = width, round(width * 38 / 45)
    scene.render.film_transparent = True
    scene.view_settings.view_transform = 'AgX'
    scene.view_settings.look = 'AgX - Medium High Contrast'
    return m


def spot(objects):
    """The middle of a part, in pixels from the top left."""
    left, bottom, right, top = extent(objects)
    size = bpy.context.scene.render
    return [round((left + right) / 2 * size.resolution_x), round((1 - (bottom + top) / 2) * size.resolution_y)]


def pixel(point):
    """Where a point in the model shows in the picture, in pixels from the top left."""
    scene = bpy.context.scene
    seen = world_to_camera_view(scene, scene.camera, Vector(point))
    return [round(seen.x * scene.render.resolution_x), round((1 - seen.y) * scene.render.resolution_y)]


def whole(m, places):
    """The still engine, then the moving frames with the still engine cutting them."""
    still = [o for o in shapes_now() if not o.hide_render]
    extras = [o for o in still if o['part'] in EXTRAS]
    for o in extras:
        o.hide_render = True
    render('still', places)
    for o in still:
        o.is_holdout = True
    for name, (build, cycle) in MOVING.items():
        box = reach(build, m, cycle)
        places['frames'][name] = cycle // STEP
        for frame in range(cycle // STEP):
            shown = posed(build, m, frame * STEP)
            render(f'{name}_{frame:02}', places, box)
            remove(shown)
    for o in still:
        o.is_holdout = False
    for o in extras:
        o.hide_render = False
    return still


def reach(build, m, cycle, part=None):
    """One crop for every frame of a moving assembly, or of one of its parts."""
    boxes = []
    for turned in range(0, cycle, 90):
        shown = posed(build, m, turned)
        boxes.append(extent([o for o in shown if part in (None, o.get('part'))]))
        remove(shown)
    return around(boxes)


def still_parts(still, places):
    for part in sorted({o['part'] for o in still} - {REST}):
        own = [o for o in still if o['part'] == part]
        # A moving part's still pieces, such as the cam gears' belt, stay with it.
        for o in still:
            o.hide_render = o['part'] != part
        render(f'part_{part}', places, around([extent(own)]))
        places['spots'][part] = spot(own)
    for o in still:
        o.hide_render = True


def moving_parts(m, places):
    for name, (build, cycle) in MOVING.items():
        for part in MOVERS[name]:
            box = reach(build, m, cycle, part)
            for frame in range(cycle // STEP):
                shown = posed(build, m, frame * STEP)
                for o in shown:
                    o.hide_render = o.hide_render or o.get('part') != part
                if frame == 0:
                    places['spots'][part] = spot([o for o in shown if o.get('part') == part])
                render(f'part_{part}_{frame:02}', places, box)
                remove(shown)


def trim(places, box):
    """Makes [box], in pixels, the whole picture, so that the app shows no empty border around the engine."""
    left, top, right, bottom = box
    places['pictures'].setdefault('still', [0, 0])
    for name in ('pictures', 'spots'):
        places[name] = {key: [x - left, y - top] for key, (x, y) in places[name].items()}
    places['cylinders'] = [[x - left, y - top] for x, y in places['cylinders']]
    places['size'] = [right - left, bottom - top]


def as_text(places):
    """One line for each fact, which the app reads without needing a JSON library."""
    lines = ['size %d %d' % tuple(places['size'])]
    lines += ['frames %s %d' % pair for pair in places['frames'].items()]
    lines += ['picture %s %d %d' % (name, *at) for name, at in places['pictures'].items()]
    lines += ['spot %s %d %d' % (part, *at) for part, at in places['spots'].items()]
    lines += ['cylinder%d %d %d' % (number, *at) for number, at in enumerate(places['cylinders'])]
    return '\n'.join(lines) + '\n'


def main(width=1100, samples=24):
    OUT.mkdir(parents=True, exist_ok=True)
    for old in OUT.glob('*.webp'):
        old.unlink()
    m = setup(width, samples)
    places = {'size': [width, round(width * 38 / 45)], 'frames': {}, 'pictures': {}, 'spots': {}}
    # Cylinder 1 first.
    places['cylinders'] = [pixel((x, 0, DECK)) for x in reversed(XS)]
    still = whole(m, places)
    left, bottom, right, top = around([extent(still)])
    size = bpy.context.scene.render
    view = (int(left * size.resolution_x), int((1 - top) * size.resolution_y),
            round(right * size.resolution_x), round((1 - bottom) * size.resolution_y))
    still_parts(still, places)
    moving_parts(m, places)
    trim(places, view)
    (OUT / 'places.txt').write_text(as_text(places))


if __name__ == '__main__':
    main(*(int(v) for v in sys.argv[1:]))
