"""The finishes that tell parts apart: worn out, and the looks of things that have been bought."""
import bpy

from shapes import mat

RUST, OIL, DUST = (0.20, 0.060, 0.012), (0.022, 0.014, 0.006), (0.14, 0.10, 0.06)
RUSTY = ('iron', 'header', 'steel', 'red', 'crinkle', 'cut', 'blue')
# name: colour, metal, roughness, surface grain
BOUGHT = {
    'forged': ((0.55, 0.57, 0.60), 1.0, 0.30, 0.06),
    'polished': ((0.82, 0.83, 0.86), 1.0, 0.12, 0.0),
    'billet': ((0.66, 0.68, 0.70), 1.0, 0.24, 0.0),
    'matte': ((0.36, 0.38, 0.40), 1.0, 0.55, 0.5),
    'titanium': ((0.42, 0.34, 0.55), 1.0, 0.24, 0.0),
    'gold': ((0.85, 0.55, 0.14), 1.0, 0.20, 0.0),
    'copper': ((0.80, 0.32, 0.16), 1.0, 0.28, 0.0),
    'black': ((0.018, 0.019, 0.023), 0.6, 0.36, 0.0),
    'ceramic': ((0.05, 0.055, 0.075), 0.9, 0.22, 0.0),
    'racered': ((0.65, 0.025, 0.01), 0.7, 0.22, 0.0),
    'raceblue': ((0.012, 0.11, 0.60), 0.8, 0.22, 0.0),
    'racegreen': ((0.02, 0.35, 0.12), 0.8, 0.24, 0.0),
    'purple': ((0.18, 0.04, 0.40), 0.9, 0.22, 0.0),
    'orange': ((0.85, 0.22, 0.01), 0.6, 0.26, 0.0),
    'carbon': ((0.02, 0.022, 0.025), 0.3, 0.18, 0.9),
    'yellow': ((0.90, 0.60, 0.01), 0.3, 0.28, 0.0),
}
_made = {}


def bought(name):
    key = ('bought', name)
    if key not in _made:
        color, metal, rough, noise = BOUGHT[name]
        _made[key] = mat(name, color, metal=metal, rough=rough, noise=noise)
    return _made[key]


def forget():
    """Call after the scene is emptied, which also removes the materials."""
    _made.clear()


def worn(source, amount=1.0):
    """A copy of [source] with grime and rust on it. [amount] from 0 to 1 is how bad it is."""
    if amount <= 0:
        return source
    key = (source.name, amount)
    if key not in _made:
        m = source.copy()
        name = source.name.split('.')[0]
        dirt = RUST if name in RUSTY else DUST if name in ('rubber', 'dark') else OIL
        _grime(m, dirt, (0.75 if name in RUSTY else 0.55) * amount, 2.6, 0.3 * amount)
        _made[key] = m
    return _made[key]


def _grime(m, dirt, amount, scale, rough):
    nodes, links = m.node_tree.nodes, m.node_tree.links
    shader = nodes['Principled BSDF']
    base = tuple(shader.inputs['Base Color'].default_value)
    metal = shader.inputs['Metallic'].default_value
    was = shader.inputs['Roughness'].default_value
    where = nodes.new('ShaderNodeTexCoord')
    noise = nodes.new('ShaderNodeTexNoise')
    noise.inputs['Scale'].default_value = scale
    noise.inputs['Detail'].default_value = 12
    noise.inputs['Roughness'].default_value = 0.72
    links.new(where.outputs['Object'], noise.inputs['Vector'])
    ramp = nodes.new('ShaderNodeValToRGB')
    links.new(noise.outputs['Fac'], ramp.inputs['Fac'])
    ramp.color_ramp.elements[0].position = 0.62 - amount * 0.25
    ramp.color_ramp.elements[1].position = 0.70 - amount * 0.2

    def blend(low, high, socket):
        scaled = nodes.new('ShaderNodeMapRange')
        scaled.inputs['To Min'].default_value, scaled.inputs['To Max'].default_value = low, high
        links.new(ramp.outputs['Color'], scaled.inputs['Value'])
        links.new(scaled.outputs['Result'], shader.inputs[socket])

    mix = nodes.new('ShaderNodeMix')
    mix.data_type = 'RGBA'
    mix.inputs['A'].default_value = tuple(c * (1 - 0.45 * min(amount * 1.5, 1)) for c in base[:3]) + (1,)
    mix.inputs['B'].default_value = (*dirt, 1)
    links.new(ramp.outputs['Color'], mix.inputs['Factor'])
    links.new(mix.outputs['Result'], shader.inputs['Base Color'])
    blend(min(was + rough, 1), 0.85, 'Roughness')
    blend(metal * 0.85, 0.1, 'Metallic')
