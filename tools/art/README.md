# Artwork

The game's rendered pictures are made by these scripts, so that they can be changed and made again.
They are our own drawings. Nothing is downloaded or traced.

Blender comes as a Python module, free under the GPL. The pictures it renders are ours.

```bash
python3.13 -m venv /tmp/blender
/tmp/blender/bin/pip install bpy==5.3.1
/tmp/blender/bin/python tools/art/dash.py
/tmp/blender/bin/python tools/art/engine.py
```

`dash.py` writes the gauges and key to `render/src/main/res/drawable-nodpi/`. `engine.py` takes most of an hour
on four processor cores, and writes the 3D engine to `render/src/main/resources/engine/`.

## The 3D engine

- `engine_still.py`, `engine_moving.py` and `engine_extras.py` are the model. `tags.py` says which part of the
  car each shape belongs to.
- `engine_rig.py` is the camera and lights.
- `shapes.py` and `layout.py` hold what they share. The timing in `layout.py` must match the game's.
