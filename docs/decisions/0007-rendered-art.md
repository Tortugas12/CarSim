# 0007: Pictures rendered in Blender

Date: 2027-01-02

## Context
The owner asked for the drawings made in code to be replaced by pictures, and approved draft renders. Text, buttons
and graphs stay as they are.

## Decision
- The pictures are made with Blender by the scripts in `tools/art/`, as flat WebP images. They are not live 3D.
- All art is our own. Nothing is downloaded or traced. Blender is free (GPL), and its output belongs to us.
- What changes with the car, such as gauge numbers and the red zone, is still drawn in code, on top.
- What moves is a separate picture that the app turns or slides.

## Consequences
- Changing a picture means changing its script and rendering again. The README beside the scripts says how.
- The pictures add to the size of the app. Those for the gauges and key are about 40 KB.
