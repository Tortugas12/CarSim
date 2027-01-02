"""Shared Blender set-up for the game's artwork: materials, shapes, lights and saving.

Run the scripts beside this file with the `bpy` module from PyPI (see README.md).
"""
import math

import bmesh
import bpy
from mathutils import Quaternion, Vector


def new_scene():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    return bpy.context.scene


def material(name, color, metal=1.0, rough=0.3, noise=0.0, scale=60):
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    nodes, links = m.node_tree.nodes, m.node_tree.links
    shader = nodes['Principled BSDF']
    shader.inputs['Base Color'].default_value = (*color, 1)
    shader.inputs['Metallic'].default_value = metal
    shader.inputs['Roughness'].default_value = rough
    if noise:
        grain = nodes.new('ShaderNodeTexNoise')
        grain.inputs['Scale'].default_value = scale
        bump = nodes.new('ShaderNodeBump')
        bump.inputs['Strength'].default_value = noise
        bump.inputs['Distance'].default_value = 0.02
        where = nodes.new('ShaderNodeTexCoord')
        links.new(where.outputs['Object'], grain.inputs['Vector'])
        links.new(grain.outputs['Fac'], bump.inputs['Height'])
        links.new(bump.outputs['Normal'], shader.inputs['Normal'])
    return m


def _finish(o, m, bevel):
    if o.name not in bpy.context.scene.collection.objects:
        bpy.context.scene.collection.objects.link(o)
    o.data.materials.clear()
    o.data.materials.append(m)
    if bevel:
        edge = o.modifiers.new('bevel', 'BEVEL')
        edge.width, edge.segments, edge.limit_method = bevel, 4, 'ANGLE'
    for p in o.data.polygons:
        p.use_smooth = True
    o.data.set_sharp_from_angle(angle=math.radians(35))
    return o


def _object(mesh):
    data = bpy.data.meshes.new('mesh')
    mesh.to_mesh(data)
    mesh.free()
    return bpy.data.objects.new('mesh', data)


def disc(z0, z1, radius, m, bevel=0.0, at=(0, 0)):
    mesh = bmesh.new()
    bmesh.ops.create_cone(mesh, cap_ends=True, segments=128, radius1=radius, radius2=radius, depth=z1 - z0)
    o = _object(mesh)
    o.location = (at[0], at[1], (z0 + z1) / 2)
    return _finish(o, m, bevel)


def ring(z, radius, thickness, m):
    bpy.ops.mesh.primitive_torus_add(major_radius=radius, minor_radius=thickness, major_segments=160,
                                     minor_segments=32, location=(0, 0, z))
    o = bpy.context.object
    o.data.materials.append(m)
    for p in o.data.polygons:
        p.use_smooth = True
    return o


def plate(points, z0, z1, m, bevel=0.0):
    """A flat shape seen from above, from z0 up to z1."""
    mesh = bmesh.new()
    base = mesh.faces.new([mesh.verts.new((x, y, z0)) for x, y in points])
    up = bmesh.ops.extrude_face_region(mesh, geom=[base])
    for v in up['geom']:
        if isinstance(v, bmesh.types.BMVert):
            v.co.z = z1
    bmesh.ops.recalc_face_normals(mesh, faces=mesh.faces)
    return _finish(_object(mesh), m, bevel)


def sun(direction, strength, softness, color=(1, 1, 1)):
    light = bpy.data.lights.new('sun', 'SUN')
    light.energy, light.angle, light.color = strength, math.radians(softness), color
    o = bpy.data.objects.new('sun', light)
    bpy.context.scene.collection.objects.link(o)
    o.rotation_mode = 'QUATERNION'
    o.rotation_quaternion = Vector(direction).to_track_quat('Z', 'Y')


def sky(color, strength):
    world = bpy.data.worlds.new('sky')
    bpy.context.scene.world = world
    world.use_nodes = True
    back = world.node_tree.nodes['Background']
    back.inputs['Color'].default_value = (*color, 1)
    back.inputs['Strength'].default_value = strength


def camera(width, target=(0, 0, 0), direction=(0, 0, 1)):
    """A camera without perspective, [width] units wide, looking at [target] from [direction]."""
    data = bpy.data.cameras.new('camera')
    data.type, data.ortho_scale = 'ORTHO', width
    o = bpy.data.objects.new('camera', data)
    bpy.context.scene.collection.objects.link(o)
    bpy.context.scene.camera = o
    toward = Vector(direction).normalized()
    o.location = Vector(target) + toward * 20
    o.rotation_mode = 'QUATERNION'
    # Straight down has no single answer, so it is set by hand: x to the right, y up the picture.
    straight = toward.z > 0.999
    o.rotation_quaternion = Quaternion() if straight else toward.to_track_quat('Z', 'Y')


def save(path, width, height, samples=64):
    """Renders with a see-through background to a WebP file."""
    scene = bpy.context.scene
    scene.render.engine = 'CYCLES'
    scene.cycles.samples, scene.cycles.use_denoising, scene.cycles.seed = samples, True, 1
    scene.render.resolution_x, scene.render.resolution_y = width, height
    scene.render.film_transparent = True
    scene.view_settings.view_transform = 'Standard'
    image = scene.render.image_settings
    image.file_format, image.color_mode, image.quality = 'WEBP', 'RGBA', 90
    scene.render.filepath = str(path)
    bpy.ops.render.render(write_still=True)
