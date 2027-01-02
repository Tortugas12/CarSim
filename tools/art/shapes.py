"""Materials and shapes for the engine. Blender's `bpy` is needed (see README.md)."""
import math

import bmesh
import bpy
from mathutils import Vector

def mat(name, color, metal=1.0, rough=0.35, noise=0.0, coat=0.0):
    m = bpy.data.materials.new(name); m.use_nodes = True
    n = m.node_tree.nodes; l = m.node_tree.links
    b = n['Principled BSDF']
    b.inputs['Base Color'].default_value = (*color, 1)
    b.inputs['Metallic'].default_value = metal
    b.inputs['Roughness'].default_value = rough
    b.inputs['Coat Weight'].default_value = coat
    if noise:
        tex = n.new('ShaderNodeTexNoise'); tex.inputs['Scale'].default_value = 38
        tex.inputs['Detail'].default_value = 8
        bump = n.new('ShaderNodeBump'); bump.inputs['Strength'].default_value = noise
        bump.inputs['Distance'].default_value = 0.03
        co = n.new('ShaderNodeTexCoord')
        l.new(co.outputs['Object'], tex.inputs['Vector'])
        l.new(tex.outputs['Fac'], bump.inputs['Height']); l.new(bump.outputs['Normal'], b.inputs['Normal'])
    return m

def link(o, m=None, bevel=0.0, smooth=True):
    scene = bpy.context.scene
    if o.name not in scene.collection.objects: scene.collection.objects.link(o)
    if m:
        o.data.materials.clear(); o.data.materials.append(m)
    if bevel:
        md = o.modifiers.new('b', 'BEVEL'); md.width = bevel; md.segments = 3
        md.limit_method = 'ANGLE'; md.harden_normals = False
    if smooth and o.type == 'MESH':
        for p in o.data.polygons: p.use_smooth = True
        o.data.set_sharp_from_angle(angle=math.radians(35))
    return o

def obj(name, bm):
    me = bpy.data.meshes.new(name); bm.to_mesh(me); bm.free()
    return bpy.data.objects.new(name, me)

def box(x0, x1, y0, y1, z0, z1, m, bevel=0.03):
    bm = bmesh.new(); bmesh.ops.create_cube(bm, size=1)
    for v in bm.verts:
        v.co.x = x1 if v.co.x > 0 else x0
        v.co.y = y1 if v.co.y > 0 else y0
        v.co.z = z1 if v.co.z > 0 else z0
    return link(obj('box', bm), m, bevel)

def cyl(a, b, r, m, bevel=0.012, seg=64, r2=None):
    a, b = Vector(a), Vector(b); d = b - a
    bm = bmesh.new()
    bmesh.ops.create_cone(bm, cap_ends=True, segments=seg, radius1=r, radius2=r if r2 is None else r2, depth=d.length)
    o = obj('cyl', bm)
    o.location = (a + b) / 2
    o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = d.to_track_quat('Z', 'Y')
    return link(o, m, bevel)

def torus(center, axis, R, r, m):
    bpy.ops.mesh.primitive_torus_add(major_radius=R, minor_radius=r, major_segments=72, minor_segments=16)
    o = bpy.context.object; o.location = center
    o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = Vector(axis).to_track_quat('Z', 'Y')
    o.data.materials.append(m)
    for p in o.data.polygons: p.use_smooth = True
    return o

def pipe(points, r, m, res=24):
    cu = bpy.data.curves.new('p', 'CURVE'); cu.dimensions = '3D'; cu.bevel_depth = r
    cu.bevel_resolution = 10; cu.use_fill_caps = True; cu.resolution_u = res
    s = cu.splines.new('BEZIER'); s.bezier_points.add(len(points) - 1)
    for p, co in zip(s.bezier_points, points):
        p.co = co; p.handle_left_type = p.handle_right_type = 'AUTO'
    o = bpy.data.objects.new('p', cu); bpy.context.scene.collection.objects.link(o); cu.materials.append(m)
    return o

def helix(x, y, z0, z1, R, r, turns, m):
    cu = bpy.data.curves.new('h', 'CURVE'); cu.dimensions = '3D'; cu.bevel_depth = r; cu.bevel_resolution = 6
    s = cu.splines.new('POLY'); n = int(turns * 40); s.points.add(n)
    for i in range(n + 1):
        t = i / n; a = t * turns * 2 * math.pi
        s.points[i].co = (x + R * math.cos(a), y + R * math.sin(a), z0 + (z1 - z0) * t, 1)
    o = bpy.data.objects.new('h', cu); bpy.context.scene.collection.objects.link(o); cu.materials.append(m)
    return o

def boolean(target, cutter, op='DIFFERENCE'):
    md = target.modifiers.new('cut', 'BOOLEAN'); md.operation = op; md.object = cutter; md.solver = 'EXACT'
    md.material_mode = 'TRANSFER'
    cutter.hide_render = True; cutter.hide_viewport = True
    bpy.context.view_layer.objects.active = target
    # booleans run before the bevel
    while target.modifiers[0] != md: bpy.ops.object.modifier_move_up(modifier=md.name)


def cast_join(parts, m, voxel=0.016):
    """Melts solid shapes into one casting with filleted joins."""
    dg = bpy.context.evaluated_depsgraph_get()
    bm = bmesh.new()
    for o in parts:
        bpy.context.view_layer.update()
        ev = o.evaluated_get(bpy.context.evaluated_depsgraph_get())
        me = bpy.data.meshes.new_from_object(ev); me.transform(o.matrix_world)
        bm.from_mesh(me)
    for o in parts: bpy.data.objects.remove(o)
    o = obj('casting', bm); link(o, m, 0, False)
    md = o.modifiers.new('r', 'REMESH'); md.mode = 'VOXEL'; md.voxel_size = voxel; md.use_smooth_shade = True
    sm = o.modifiers.new('s', 'SMOOTH'); sm.iterations = 6; sm.factor = 0.6
    return o

def carve(target, cutter):
    md = target.modifiers.new('cut', 'BOOLEAN'); md.operation = 'DIFFERENCE'; md.object = cutter
    md.solver = 'EXACT'; md.material_mode = 'TRANSFER'
    cutter.hide_render = True; cutter.hide_viewport = True

def bolt(at, axis, metals, r=0.045):
    a = Vector(at); d = Vector(axis).normalized()
    cyl(a, a + d * 0.025, r * 1.5, metals[0], 0.004)
    cyl(a + d * 0.02, a + d * 0.075, r, metals[1], 0.006, 6)


def materials():
    """Every material by name. Call it after the scene is emptied."""
    m = {}
    m['cast'] = mat('cast', (0.46, 0.48, 0.50), rough=0.48, noise=0.5)
    m['iron'] = mat('iron', (0.15, 0.17, 0.19), rough=0.52, noise=0.7)
    m['alloy'] = mat('alloy', (0.72, 0.73, 0.74), rough=0.30, noise=0.12)
    m['steel'] = mat('steel', (0.63, 0.65, 0.68), rough=0.16)
    m['bright'] = mat('bright', (0.85, 0.86, 0.88), rough=0.09)
    m['dark'] = mat('dark', (0.045, 0.05, 0.06), rough=0.4)
    m['rubber'] = mat('rubber', (0.012, 0.012, 0.014), metal=0, rough=0.55)
    m['red'] = mat('red', (0.55, 0.028, 0.012), metal=0.15, rough=0.28, coat=0.6)
    m['cut'] = mat('cut', (0.62, 0.05, 0.02), metal=0.2, rough=0.38)
    m['brass'] = mat('brass', (0.72, 0.47, 0.16), rough=0.3)
    m['blue'] = mat('blue', (0.03, 0.17, 0.45), metal=0.9, rough=0.25)
    m['white'] = mat('white', (0.8, 0.8, 0.78), metal=0, rough=0.2, coat=0.5)
    m['header'] = mat('header', (0.42, 0.25, 0.14), rough=0.33, noise=0.15)
    m['crinkle'] = mat('crinkle', (0.40, 0.018, 0.008), metal=0.35, rough=0.42, noise=0.9)
    return m
