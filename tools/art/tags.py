"""Which part of the car each shape belongs to, by the ids the game uses for its part categories."""
import bpy

# Shapes that belong to no part the player can change.
REST = 'rest'


def mark(part):
    """Every shape made since the last mark belongs to [part]."""
    for o in bpy.context.scene.collection.objects:
        if 'part' not in o:
            o['part'] = part
