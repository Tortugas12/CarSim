# Artwork

The game's rendered pictures are made by these scripts, so that they can be changed and made again.
They are our own drawings. Nothing is downloaded or traced.

Blender comes as a Python module, free under the GPL. The pictures it renders are ours.

```bash
python3.13 -m venv /tmp/blender
/tmp/blender/bin/pip install bpy==5.3.1
/tmp/blender/bin/python tools/art/dash.py
```

The pictures are written to `render/src/main/res/drawable-nodpi/`.
