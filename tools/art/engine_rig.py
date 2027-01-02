"""The camera and lights the engine is seen with."""
import math

import bpy
from mathutils import Vector


def build():
    scene = bpy.context.scene
    # camera: looks from the front right corner, slightly above
    cam = bpy.data.cameras.new('c'); cam.type = 'ORTHO'; cam.ortho_scale = 7.6
    co = bpy.data.objects.new('c', cam); scene.collection.objects.link(co); scene.camera = co
    az, el = math.radians(52), math.radians(27)
    dirv = Vector((math.cos(el) * math.cos(az), math.cos(el) * math.sin(az), math.sin(el)))
    target = Vector((0.1, -0.2, 1.35))
    co.location = target + dirv * 20
    co.rotation_mode = 'QUATERNION'; co.rotation_quaternion = dirv.to_track_quat('Z', 'Y')

    world = bpy.data.worlds.new('w'); scene.world = world; world.use_nodes = True
    nt = world.node_tree; bg = nt.nodes['Background']
    tc = nt.nodes.new('ShaderNodeTexCoord'); sep = nt.nodes.new('ShaderNodeSeparateXYZ')
    ramp = nt.nodes.new('ShaderNodeValToRGB')
    nt.links.new(tc.outputs['Generated'], sep.inputs[0]); nt.links.new(sep.outputs['Z'], ramp.inputs['Fac'])
    r = ramp.color_ramp
    r.elements[0].position = 0.0; r.elements[0].color = (0.05, 0.05, 0.06, 1)
    r.elements[1].position = 0.9; r.elements[1].color = (0.55, 0.60, 0.70, 1)
    r.elements.new(0.18).color = (0.02, 0.022, 0.026, 1)
    r.elements.new(0.42).color = (0.30, 0.32, 0.36, 1)
    nt.links.new(ramp.outputs['Color'], bg.inputs['Color']); bg.inputs['Strength'].default_value = 0.85

    def area(pos, power, size, color=(1, 1, 1)):
        l = bpy.data.lights.new('l', 'AREA'); l.energy = power; l.size = size; l.color = color
        o = bpy.data.objects.new('l', l); scene.collection.objects.link(o); o.location = pos
        o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = (Vector(pos) - target).to_track_quat('Z', 'Y')
    area((3, 6, 6), 420, 3.5, (1.0, 0.96, 0.90))
    area((7, -1, 2), 180, 2.0, (0.75, 0.85, 1.0))
    area((-5, -4, 5), 500, 2.5, (0.70, 0.82, 1.0))
    area((-1, 5, 0.3), 60, 4.0)
