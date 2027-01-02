"""The gauge body, needle and cap, and the ignition lock and key.

Every picture is square and seen straight from above, so the app can stack them and turn the needle and the key.
The app writes the numbers, marks and names on top, because they change with the car.
"""
import math
import pathlib
import sys

import bpy

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import studio  # noqa: E402

OUT = pathlib.Path(__file__).parents[2] / 'render/src/main/res/drawable-nodpi'
FRAME = 2.3


def stage():
    studio.new_scene()
    m = {
        'chrome': studio.material('chrome', (0.75, 0.77, 0.80), rough=0.16),
        'satin': studio.material('satin', (0.30, 0.32, 0.35), rough=0.38, noise=0.25, scale=140),
        'black': studio.material('black', (0.006, 0.007, 0.009), metal=0, rough=0.55),
        'face': studio.material('face', (0.010, 0.012, 0.016), metal=0.3, rough=0.6, noise=0.15, scale=200),
        'plate': studio.material('plate', (0.045, 0.05, 0.06), rough=0.42, noise=0.25, scale=140),
        'plastic': studio.material('plastic', (0.012, 0.012, 0.014), metal=0, rough=0.34, noise=0.15, scale=160),
        'amber': studio.material('amber', (1.0, 0.36, 0.03), metal=0.2, rough=0.35),
        'red': studio.material('red', (0.80, 0.045, 0.012), metal=0.1, rough=0.3),
    }
    studio.camera(FRAME)
    studio.sky((0.16, 0.18, 0.22), 0.9)
    studio.sun((-0.5, 0.65, 0.6), 2.2, 30, (0.85, 0.92, 1.0))
    studio.sun((0.75, 0.25, 0.6), 1.2, 20, (1.0, 0.94, 0.86))
    return m


def gauge_body():
    m = stage()
    studio.disc(-0.5, 0.0, 1.10, m['satin'], 0.08)
    studio.ring(0.06, 1.04, 0.075, m['chrome'])
    studio.ring(0.01, 0.955, 0.022, m['black'])
    studio.disc(0.0, 0.012, 0.955, m['face'])


def needle(color):
    m = stage()
    studio.plate([(-0.035, -0.22), (-0.007, 0.86), (0.007, 0.86), (0.035, -0.22)], 0.09, 0.11, m[color], 0.008)


def gauge_needle():
    needle('amber')


def gauge_needle_alarm():
    needle('red')


def gauge_cap():
    m = stage()
    studio.disc(0.08, 0.17, 0.13, m['black'], 0.04)
    studio.disc(0.17, 0.20, 0.07, m['chrome'], 0.025)


def lock():
    m = stage()
    studio.disc(-0.4, 0.0, 1.10, m['plate'], 0.11)
    studio.ring(0.02, 1.055, 0.035, m['chrome'])
    studio.disc(0.0, 0.12, 0.60, m['chrome'], 0.05)
    studio.disc(0.12, 0.16, 0.43, m['satin'], 0.018)
    studio.ring(0.165, 0.35, 0.013, m['chrome'])


def box(half_wide, low, high):
    return [(-half_wide, low), (half_wide, low), (half_wide, high), (-half_wide, high)]


def key():
    """The key from above, its grip pointing up: a blade in the slot, and the fob the fingers hold."""
    m = stage()
    studio.plate(box(0.05, -0.29, 0.29), 0.16, 0.175, m['black'], 0.004)
    studio.plate(box(0.04, -0.24, 0.24), 0.17, 0.50, m['chrome'], 0.012)
    wide, high, corner = 0.24, 0.72, 0.12
    grip = [(-wide + corner, -high), (wide - corner, -high), (wide, -high + corner), (wide, high - corner),
            (wide - corner, high), (-wide + corner, high), (-wide, high - corner), (-wide, -high + corner)]
    studio.plate(grip, 0.43, 0.72, m['plastic'], 0.075)
    studio.plate(box(0.11, -0.42, -0.04), 0.72, 0.74, m['chrome'], 0.012)
    studio.disc(0.72, 0.745, 0.11, m['red'], 0.01, at=(0, 0.42))


PICTURES = {
    'art_gauge_body': gauge_body,
    'art_gauge_needle': gauge_needle,
    'art_gauge_needle_alarm': gauge_needle_alarm,
    'art_gauge_cap': gauge_cap,
    'art_lock': lock,
    'art_key': key,
}

if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    for name, build in PICTURES.items():
        build()
        studio.save(OUT / f'{name}.webp', 384, 384)
    print('done', bpy.app.version_string)
