"""Renders the 3D engine view as layers: the still engine, then frames of what moves.

    engine.py OUT_FOLDER [width] [samples]

The moving frames are cut away wherever a still part is in front of them, so the app only has to draw them on top.
"""
import json
import pathlib
import sys

import bpy
from bpy_extras.object_utils import world_to_camera_view
from mathutils import Vector

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import engine_moving  # noqa: E402
import engine_rig  # noqa: E402
import engine_still  # noqa: E402
import shapes  # noqa: E402

STEP = 20
LAYERS = {'crank': (engine_moving.crank_train, 360), 'valves': (engine_moving.valve_gear, 720)}
MARGIN = 0.01


def added(build, *args):
    """Runs [build] and returns the objects it made."""
    before = set(bpy.context.scene.collection.objects)
    build(*args)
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


def crop_to(box):
    render = bpy.context.scene.render
    render.use_border = render.use_crop_to_border = box is not None
    if box:
        render.border_min_x, render.border_min_y, render.border_max_x, render.border_max_y = box


def render_to(path):
    scene = bpy.context.scene
    image = scene.render.image_settings
    image.file_format, image.color_mode, image.quality = 'WEBP', 'RGBA', 90
    scene.render.filepath = str(path)
    bpy.ops.render.render(write_still=True)


def setup(width, samples):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    m = shapes.materials()
    engine_still.build(m)
    engine_rig.build()
    scene = bpy.context.scene
    scene.render.engine = 'CYCLES'
    scene.cycles.samples, scene.cycles.use_denoising, scene.cycles.seed = samples, True, 1
    scene.render.resolution_x, scene.render.resolution_y = width, round(width * 38 / 45)
    scene.render.film_transparent = True
    scene.view_settings.view_transform = 'AgX'
    scene.view_settings.look = 'AgX - Medium High Contrast'
    return m


def main(out, width=900, samples=24):
    out.mkdir(parents=True, exist_ok=True)
    m = setup(width, samples)
    still = [o for o in bpy.context.scene.collection.objects if o.type in ('MESH', 'CURVE') and not o.hide_render]
    render_to(out / 'still.webp')
    for o in still:
        o.is_holdout = True
    places = {}
    for name, (build, cycle) in LAYERS.items():
        # One crop for every frame, wide enough for all of them.
        boxes = []
        for turned in range(0, cycle, 90):
            posed = added(build, m, turned)
            boxes.append(extent(posed))
            remove(posed)
        box = (max(min(b[0] for b in boxes) - MARGIN, 0), max(min(b[1] for b in boxes) - MARGIN, 0),
               min(max(b[2] for b in boxes) + MARGIN, 1), min(max(b[3] for b in boxes) + MARGIN, 1))
        crop_to(box)
        places[name] = {'box': box, 'frames': cycle // STEP}
        for frame in range(cycle // STEP):
            posed = added(build, m, frame * STEP)
            render_to(out / f'{name}_{frame:02}.webp')
            remove(posed)
        crop_to(None)
    (out / 'places.json').write_text(json.dumps(places, indent=1))


if __name__ == '__main__':
    given = sys.argv[1:]
    main(pathlib.Path(given[0]), *(int(v) for v in given[1:]))
