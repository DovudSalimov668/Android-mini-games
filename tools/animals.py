"""The 32 animals for sculpt.py: shapes, markings, coats and faces."""
import numpy as np

import sculpt as S
from sculpt import E, srgb

DARK = srgb(0x2A1E22)


def M(c, r, a=(0, 0, 0), **k):
    return E(c, r, a, mirror=True, **k)


# Ears: name -> (parts, inner side: centre, half axes, slope)
def ears(kind):
    if kind == 'point':
        return [M((0.56, -0.05, 0.98), (0.4, 0.16, 0.6), (0, 14, 0), taper=0.92, k=0.12)], ((0.56, 0.0, 0.9), (0.24, 0.46), 14)
    if kind == 'cat':
        return [M((0.55, -0.05, 0.86), (0.4, 0.16, 0.47), (0, 20, 0), taper=0.88, k=0.12)], ((0.56, 0.0, 0.8), (0.25, 0.37), 20)
    if kind == 'round':
        return [M((0.66, -0.1, 0.78), (0.27, 0.13, 0.27), k=0.1)], ((0.67, 0, 0.78), (0.15, 0.15), 0)
    if kind == 'small':
        return [M((0.58, -0.08, 0.86), (0.18, 0.11, 0.18), k=0.1)], ((0.585, 0, 0.86), (0.1, 0.1), 0)
    if kind == 'big':
        return [M((0.86, -0.15, 0.82), (0.47, 0.1, 0.47), k=0.08)], ((0.87, -0.2, 0.82), (0.34, 0.34), 0)
    if kind == 'long':
        return [M((0.34, -0.12, 1.2), (0.22, 0.13, 0.58), (0, 8, 0), k=0.1)], ((0.345, 0, 1.22), (0.12, 0.45), 8)
    if kind == 'side':
        return [M((0.98, -0.1, 0.34), (0.34, 0.12, 0.18), (0, 14, 0), k=0.1)], ((0.99, 0, 0.34), (0.22, 0.09), -14)
    if kind == 'monkey':
        return [M((0.95, -0.12, 0.2), (0.28, 0.12, 0.33), k=0.08)], ((0.98, 0, 0.2), (0.17, 0.21), 0)
    if kind == 'flop':
        return [M((0.6, 0.0, 0.8), (0.32, 0.12, 0.34), (18, 34, 0), taper=0.5, k=0.1)], None
    if kind == 'elephant':
        return [M((1.12, -0.25, 0.3), (0.52, 0.09, 0.66), (0, 6, 0), k=0.1)], ((1.12, -0.1, 0.28), (0.36, 0.48), -6)
    return [], None


def base(cran=(0.74, 0.76, 0.7), cheek=0.3, muz=(0.3, 0.42, 0.25), mz=-0.2, mf=0.62, tip=(0.2, 0.3, 0.17), tf=0.5, cz=-0.1, cx=0.4, brow=0.1):
    """Skull, cheeks, muzzle (width, length, height), its tip further in front, chin and brows."""
    # everything a little rounder and shorter than in nature: that is what makes them cute
    cran = (cran[0] * 0.45 + 0.47, cran[1], cran[2] * 0.5 + 0.35)
    cheek, cz, brow = cheek * 0.5 + 0.22, cz - 0.06, 0
    if muz:
        muz, mf, mz = (muz[0] * 0.86, muz[1] * 0.78, muz[2] * 0.82), mf + 0.02, mz - 0.06
        tf *= 0.62
        if tip:
            tip = (tip[0] * 0.95, tip[1] * 0.75, tip[2] * 0.95)
    p = [E((0, -0.04, 0.26), cran), E((0, 0.16, -0.24), (0.4, 0.42, 0.26), k=0.22)]
    if cheek:
        p.append(M((cx, 0.12, cz), (cheek, cheek, cheek * 0.9), k=0.22))
    if muz:
        p.append(E((0, mf, mz), muz, k=0.2))
        if tip:
            p.append(E((0, mf + tf, mz - 0.03), tip, k=0.2))
            p.append(E((0, mf + tf * 0.45, mz - muz[2] * 0.75), (tip[0] * 0.8, 0.34, tip[2] * 0.6), k=0.1))
    if brow:
        p.append(M((0.27, 0.56, 0.44), (0.24, 0.16, brow), (0, 10, 0), k=0.14))
    return p


# Markings: (colour, x, z, half width, half height, slope, softness, mirrored, only in front of f)
def spot(col, x, z, w, h, a=0, soft=0.25, mirror=True, f=-9):
    return (srgb(col), x, z, w, h, a, soft, mirror, f)


ANIMALS = {
    'fox': dict(fur=0xE8701C, under=0xFFF3E2, ear='point', eartip=0x2E1A16, inner=0xF8E4D0, iris=0xE09A1C, slit=1, eye=(0.34, 0.2, 0.165), parts=base((0.7, 0.72, 0.64), 0.3, (0.26, 0.5, 0.21), -0.2, 0.66, (0.13, 0.34, 0.12), 0.56), nose='dog',
                marks=[spot(0xFFF6EA, 0.62, -0.32, 0.5, 0.34, 28), spot(0xFFF6EA, 0, -0.42, 0.42, 0.3, 0, 0.3, False), spot(0xFFF6EA, 0.24, 0.5, 0.1, 0.06, -20)], long=1.25),
    'cat': dict(fur=0x8B8F9E, under=0xF4F2F0, ear='cat', inner=0xF0A8A8, iris=0x6FCB4A, slit=1, eye=(0.36, 0.2, 0.19), parts=base((0.76, 0.7, 0.66), 0.32, (0.26, 0.28, 0.19), -0.18, 0.66, (0.17, 0.16, 0.13), 0.2), nose='pink', whiskers=1,
                marks=[spot(0xFAF8F6, 0, -0.34, 0.36, 0.26, 0, 0.3, False)] + [spot(0x3C3F4C, x, 0.72, 0.045, 0.2, a, 0.5) for x, a in ((0.0, 0), (0.15, -8), (0.3, -16))]
                + [spot(0x3C3F4C, 0.78, z, 0.2, 0.035, a, 0.5) for z, a in ((0.22, 14), (0.05, 2), (-0.12, -12))]),
    'capybara': dict(fur=0xA8713C, under=0xC79A66, ear='small', inner=0x6A4226, iris=0x4A2A16, eye=(0.44, 0.34, 0.12), parts=base((0.68, 0.74, 0.66), 0.32, (0.4, 0.56, 0.36), -0.14, 0.6, (0.34, 0.32, 0.29), 0.56), nose='capy', lid=0.35, coarse=1.5,
                     marks=[spot(0x6E4522, 0, 0.05, 0.36, 0.22, 0, 0.5, False, 0.8), spot(0xD2A876, 0.5, -0.3, 0.26, 0.2)]),
    'raccoon': dict(fur=0x8E93A0, under=0xF2F2F2, ear='cat', inner=0xECECEC, eartip=0xE8E8E8, iris=0x6A3E1E, eye=(0.34, 0.2, 0.16), parts=base((0.76, 0.72, 0.66), 0.34, (0.24, 0.44, 0.2), -0.2, 0.64, (0.13, 0.28, 0.12), 0.48), nose='dog', whiskers=1, long=1.2,
                    marks=[spot(0xF4F4F4, 0.42, 0.52, 0.34, 0.09, -14), spot(0xF4F4F4, 0.7, -0.3, 0.36, 0.2, 30), spot(0xF4F4F4, 0, -0.24, 0.3, 0.28, 0, 0.3, False), spot(0x23252E, 0.44, 0.2, 0.36, 0.2, 24, 0.3), spot(0x23252E, 0, 0.55, 0.07, 0.42, 0, 0.5, False)]),
    'panda': dict(fur=0xF6F4EE, under=0xFFFFFF, ear='round', earfur=0x1E1E24, inner=0x33333C, iris=0x5A3820, eye=(0.35, 0.18, 0.145), parts=base((0.86, 0.78, 0.76), 0.38, (0.34, 0.36, 0.26), -0.2, 0.66, (0.24, 0.22, 0.17), 0.3), nose='dog', long=1.1,
                  marks=[spot(0x1E1E24, 0.38, 0.16, 0.23, 0.32, 32, 0.22)]),
    'red_panda': dict(fur=0xC9491C, under=0xFFF0E0, ear='cat', earfur=0xFFF4E6, inner=0x5A1E14, iris=0x4A2414, eye=(0.35, 0.19, 0.17), parts=base((0.8, 0.74, 0.68), 0.38, (0.27, 0.34, 0.21), -0.2, 0.66, (0.16, 0.22, 0.13), 0.32), nose='dog', long=1.35, whiskers=1,
                      marks=[spot(0xFFF4E8, 0.66, -0.12, 0.34, 0.26, 20), spot(0xFFF4E8, 0.3, 0.52, 0.16, 0.09, -20), spot(0x7A2412, 0.4, -0.2, 0.09, 0.4, 24, 0.4), spot(0xFFF4E8, 0, -0.26, 0.26, 0.24, 0, 0.3, False)]),
    'wolf': dict(fur=0x6F7A8E, under=0xEEF1F6, ear='point', inner=0xC8CCD6, iris=0xE8C04A, eye=(0.34, 0.2, 0.15), parts=base((0.74, 0.74, 0.68), 0.32, (0.29, 0.54, 0.24), -0.18, 0.64, (0.17, 0.36, 0.15), 0.6), nose='dog', long=1.5, lid=0.12,
                 marks=[spot(0xF2F5FA, 0.6, -0.26, 0.42, 0.34, 26), spot(0xF2F5FA, 0, -0.4, 0.36, 0.26, 0, 0.3, False), spot(0xF2F5FA, 0.3, 0.46, 0.16, 0.08, -22), spot(0x3A4254, 0, 0.72, 0.24, 0.42, 0, 0.6, False), spot(0x3A4254, 0, 0.08, 0.09, 0.3, 0, 0.6, False)]),
    'shiba': dict(fur=0xE09A4A, under=0xFFF8EC, ear='cat', inner=0xFFE6CC, iris=0x4A2814, eye=(0.34, 0.2, 0.155), parts=base((0.78, 0.72, 0.68), 0.36, (0.28, 0.42, 0.22), -0.2, 0.64, (0.17, 0.26, 0.14), 0.44), nose='dog', short=1,
                  marks=[spot(0xFFFAF0, 0.6, -0.26, 0.42, 0.3, 22), spot(0xFFFAF0, 0, -0.36, 0.36, 0.3, 0, 0.3, False), spot(0xFFFAF0, 0.27, 0.52, 0.1, 0.06, -14)]),
    'tiger': dict(fur=0xF08A1E, under=0xFFF8EC, ear='round', inner=0xFFF0DC, iris=0xE8C22E, eye=(0.36, 0.22, 0.16), parts=base((0.82, 0.76, 0.7), 0.36, (0.35, 0.4, 0.26), -0.2, 0.64, (0.26, 0.24, 0.18), 0.34), nose='pink', whiskers=1,
                  marks=[spot(0xFFFAF0, 0.6, -0.24, 0.34, 0.26, 20), spot(0xFFFAF0, 0, -0.38, 0.4, 0.26, 0, 0.3, False), spot(0xFFFAF0, 0.34, 0.5, 0.16, 0.1, -16)]
                  + [spot(0x1E1418, 0, z, w, 0.045, 0, 0.35, False) for z, w in ((0.92, 0.3), (0.76, 0.24), (0.62, 0.15))] + [spot(0x1E1418, 0, 0.72, 0.045, 0.24, 0, 0.35, False)]
                  + [spot(0x1E1418, 0.8, z, 0.24, 0.042, a, 0.35) for z, a in ((0.42, 26), (0.22, 12), (0.02, -4), (-0.2, -20))]),
    'bunny': dict(fur=0xD9CDC0, under=0xFFFFFF, ear='long', inner=0xF4B0B0, iris=0x7A3A22, eye=(0.4, 0.2, 0.17), parts=base((0.66, 0.72, 0.7), 0.3, (0.26, 0.34, 0.22), -0.2, 0.62, (0.17, 0.18, 0.14), 0.28), nose='pink', whiskers=1, teeth=1,
                  marks=[spot(0xFFFFFF, 0, -0.32, 0.36, 0.26, 0, 0.3, False), spot(0xF4EEE8, 0.4, 0.2, 0.26, 0.3, 0, 0.4)]),
    'bear': dict(fur=0x7A4A28, under=0xC99566, ear='round', inner=0x5A3018, iris=0x3A2010, eye=(0.34, 0.2, 0.135), parts=base((0.84, 0.78, 0.74), 0.34, (0.32, 0.46, 0.26), -0.18, 0.64, (0.22, 0.3, 0.17), 0.46), nose='dog', long=1.15,
                 marks=[spot(0xD8AC7C, 0, -0.2, 0.34, 0.27, 0, 0.2, False, 0.6)]),
    'frog': dict(skin=0x5CB531, under=0xE9F3A8, iris=0xF0B41E, slit=2, parts=[E((0, 0, 0.0), (0.98, 0.8, 0.6)), M((0.47, 0.26, 0.58), (0.3, 0.3, 0.3), k=0.14), E((0, 0.4, -0.2), (0.86, 0.5, 0.36), k=0.2)], eye=(0.47, 0.62, 0.22), mouth='wide',
                 marks=[spot(0xF0F6BE, 0, -0.42, 1.1, 0.34, 0, 0.2, False), spot(0x2F7A22, 0.3, 0.24, 0.08, 0.06), spot(0x2F7A22, 0.72, 0.2, 0.11, 0.08), spot(0x2F7A22, 0.0, 0.36, 0.07, 0.05, 0, 0.3, False)], wet=1),
    'axolotl': dict(skin=0xF7A3BC, under=0xFFDDE6, iris=0x2A2030, parts=[E((0, 0, 0.05), (1.0, 0.76, 0.66)), E((0, 0.4, -0.12), (0.8, 0.44, 0.4), k=0.2)], eye=(0.58, 0.14, 0.13), mouth='smile', gills=1, wet=1,
                    marks=[spot(0xFFE2EA, 0, -0.36, 0.9, 0.3, 0, 0.3, False), spot(0xE0607F, 0.62, -0.1, 0.13, 0.08, 0, 0.8)]),
    'penguin': dict(fur=0x232B40, under=0xFFFFFF, iris=0x5A3A22, eye=(0.36, 0.2, 0.14), parts=base((0.72, 0.72, 0.72), 0.26, None, brow=0), beak=(0xF6A01E, 0.17, 0.42, 0.12), bird=1,
                    marks=[spot(0xFFFFFF, 0.36, 0.12, 0.32, 0.4, -12, 0.12), spot(0xFFFFFF, 0, -0.34, 0.6, 0.3, 0, 0.12, False), spot(0xFFC24A, 0.72, -0.1, 0.12, 0.22, 10, 0.6)]),
    'owl': dict(fur=0x8A5F38, under=0xF3E0BE, ear='cat', inner=0x6A4526, iris=0xF6A81E, eye=(0.35, 0.18, 0.21), parts=base((0.84, 0.7, 0.72), 0.3, None, brow=0), beak=(0x4A3A34, 0.1, 0.26, 0.17), bird=1, long=1.1,
                marks=[spot(0xF6E6C8, 0.38, 0.18, 0.38, 0.38, 0, 0.1), spot(0x4A2E1A, 0.38, 0.18, 0.44, 0.44, 0, 0.0), spot(0xF6E6C8, 0, -0.4, 0.4, 0.2, 0, 0.4, False)], disc=1),
    'dragon': dict(skin=0x2FA37C, under=0xF6E3A0, iris=0xFF6A2A, slit=1, eye=(0.38, 0.24, 0.165), parts=base((0.74, 0.76, 0.68), 0.28, (0.38, 0.56, 0.26), -0.16, 0.66, (0.28, 0.34, 0.2), 0.6) + [M((0.4, 0.62, 0.42), (0.26, 0.2, 0.1), (0, 18, 0), k=0.12)], horns='dragon', nose='holes', scales=1, mouth='smile', lid=0.12,
                   marks=[spot(0xF9EBB6, 0, -0.42, 0.6, 0.22, 0, 0.3, False), spot(0x1B6E58, 0, 0.75, 0.3, 0.4, 0, 0.6, False), spot(0x1B6E58, 0.75, 0.3, 0.12, 0.1)]),
    'lion': dict(fur=0xE0A448, under=0xFFF2D8, ear='round', inner=0xC98A4A, iris=0xC9821E, eye=(0.34, 0.2, 0.145), parts=base((0.76, 0.74, 0.7), 0.32, (0.35, 0.46, 0.28), -0.2, 0.64, (0.26, 0.28, 0.2), 0.44), nose='lion', whiskers=1, mane=0x8A3E16,
                 marks=[spot(0xFFF6E2, 0, -0.38, 0.38, 0.26, 0, 0.3, False), spot(0xFFF0D4, 0.32, 0.46, 0.13, 0.08, -16)]),
    'koala': dict(fur=0x959CAA, under=0xE8EBF0, ear='big', inner=0xF2F0EE, iris=0x4A2A18, eye=(0.38, 0.2, 0.13), parts=base((0.8, 0.74, 0.7), 0.36, (0.3, 0.32, 0.26), -0.2, 0.66, None), nose='koala', long=1.3,
                  marks=[spot(0xF2F4F8, 0, -0.42, 0.46, 0.22, 0, 0.3, False)]),
    'hedgehog': dict(fur=0xD9B48A, under=0xF8E8D0, ear='small', inner=0xC08A6A, iris=0x2A1A14, eye=(0.32, 0.16, 0.14), parts=base((0.72, 0.72, 0.66), 0.3, (0.24, 0.5, 0.2), -0.18, 0.62, (0.11, 0.34, 0.11), 0.58), nose='dog', spikes=1, short=1,
                     marks=[spot(0xF8EAD4, 0.4, -0.1, 0.4, 0.36, 0, 0.4)]),
    'crocodile': dict(skin=0x5C9A3E, under=0xE6E8A6, iris=0xE8C22E, slit=1, parts=[E((0, 0, 0.0), (0.88, 0.76, 0.62)), M((0.4, 0.3, 0.56), (0.25, 0.26, 0.26), k=0.12), E((0, 0.86, -0.22), (0.52, 0.62, 0.26), k=0.18), M((0.16, 1.3, -0.04), (0.12, 0.1, 0.1), k=0.08)], eye=(0.4, 0.6, 0.2), mouth='croc', scales=1.6, lid=0.15,
                      marks=[spot(0xEEF0B8, 0, -0.5, 0.9, 0.22, 0, 0.2, False), spot(0x33692A, 0, 0.42, 0.22, 0.26, 0, 0.6, False), spot(0x33692A, 0.7, 0.12, 0.13, 0.1)]),
    'shark': dict(skin=0x5F83AE, under=0xF4F8FC, iris=0x1E2A3A, parts=[E((0, 0, 0.14), (0.92, 0.8, 0.76)), E((0, 0.5, 0.1), (0.46, 0.6, 0.36), k=0.3), E((0, -0.2, 1.05), (0.09, 0.36, 0.5), (24, 0, 0), taper=0.7, k=0.16), M((1.06, -0.05, -0.16), (0.42, 0.24, 0.08), (0, 24, 0), k=0.12)], eye=(0.52, 0.24, 0.15), mouth='shark', wet=1,
                  marks=[spot(0xF6FAFE, 0, -0.36, 1.0, 0.3, 0, 0.12, False), spot(0x3E5E88, 0.82, 0.0, 0.03, 0.17, 8, 0.4), spot(0x3E5E88, 0.9, 0.02, 0.03, 0.15, 8, 0.4)]),
    'unicorn': dict(fur=0xF4ECFA, under=0xFFFFFF, ear='cat', inner=0xF6B8DA, iris=0x9A4AD8, eye=(0.42, 0.26, 0.18), parts=base((0.64, 0.74, 0.7), 0.26, (0.32, 0.56, 0.3), -0.2, 0.62, (0.27, 0.34, 0.24), 0.66), nose='horse', short=1, horns='unicorn', forelock=(0xFF7CC4, 0xFFD85A, 0x7AC0FF, 0xB48CFF),
                    marks=[spot(0xF6D4E6, 0, -0.28, 0.32, 0.2, 0, 0.4, False, 0.8)]),
    'elephant': dict(skin=0x8D95AC, under=0xA9B0C4, iris=0x4A3426, ear='elephant', inner=0xD8A0AE, eye=(0.42, 0.2, 0.12), parts=base((0.78, 0.74, 0.76), 0.3, None), trunk=1, wrinkle=1, lid=0.2, marks=[spot(0x7C849C, 0, 0.6, 0.5, 0.3, 0, 0.7, False)]),
    'alien': dict(skin=0x7FD84E, under=0xD6FFBE, iris=0x101418, parts=[E((0, 0, 0.3), (0.96, 0.8, 0.82)), E((0, 0.2, -0.26), (0.5, 0.5, 0.36), k=0.3)], eye=(0.43, 0.16, 0.3), black=1, mouth='smile', wet=1, antennae=1,
                  marks=[spot(0x3E9A34, 0.34, 0.84, 0.09, 0.07), spot(0x3E9A34, 0.0, 0.92, 0.07, 0.05, 0, 0.3, False), spot(0x3E9A34, 0.62, 0.66, 0.07, 0.06)]),
    'fire_fox': dict(fur=0xE8380C, under=0xFFC060, ear='point', eartip=0x3A0A10, inner=0xFF9A2E, iris=0xFFD21A, slit=1, eye=(0.34, 0.2, 0.165), parts=base((0.7, 0.72, 0.64), 0.3, (0.26, 0.5, 0.21), -0.2, 0.66, (0.13, 0.34, 0.12), 0.56), nose='dog', flames=1, long=1.4,
                     marks=[spot(0xFFC46A, 0.62, -0.32, 0.5, 0.34, 28), spot(0xFFC46A, 0, -0.42, 0.42, 0.3, 0, 0.3, False), spot(0xFF9A1E, 0, 0.7, 0.16, 0.36, 0, 0.6, False), spot(0xFFE070, 0, 0.62, 0.07, 0.22, 0, 0.6, False)]),
    'monkey': dict(fur=0x7A4A2A, under=0xF0C49A, ear='monkey', inner=0xEDBE94, iris=0x5A3018, eye=(0.3, 0.22, 0.15), parts=base((0.78, 0.74, 0.72), 0.28, (0.38, 0.36, 0.28), -0.22, 0.62, (0.28, 0.2, 0.2), 0.26), nose='ape', short=1, bald=1,
                   marks=[spot(0xF2C8A0, 0.26, 0.22, 0.27, 0.28, 0, 0.12), spot(0xF2C8A0, 0, -0.22, 0.46, 0.32, 0, 0.12, False)]),
    'pig': dict(skin=0xF79DB2, under=0xFFC4D0, ear='flop', iris=0x3A5A9A, eye=(0.38, 0.24, 0.135), parts=base((0.82, 0.76, 0.7), 0.4, (0.3, 0.44, 0.25), -0.14, 0.64, (0.23, 0.24, 0.18), 0.42), nose='snout', fuzz=0xFFE0E4, marks=[spot(0xF0708E, 0.6, -0.14, 0.18, 0.12, 0, 0.9)]),
    'cow': dict(fur=0xF6F2EC, under=0xFFFFFF, ear='side', inner=0xF2B4B4, iris=0x3A2216, eye=(0.42, 0.28, 0.15), parts=base((0.68, 0.74, 0.7), 0.26, (0.38, 0.54, 0.3), -0.26, 0.6, (0.36, 0.32, 0.25), 0.56), nose='cow', horns='cow', short=1, lashes=1,
                marks=[spot(0x2A2024, -0.44, 0.38, 0.36, 0.4, 10, 0.1, False), spot(0x2A2024, 0.62, 0.72, 0.22, 0.22, 0, 0.1, False), spot(0xF6B6B4, 0, -0.3, 0.5, 0.26, 0, 0.12, False, 0.5)]),
    'mouse': dict(fur=0x9BA0AE, under=0xF2F2F6, ear='big', inner=0xF6B4BE, bareear=1, iris=0x2A1E22, eye=(0.33, 0.18, 0.155), parts=base((0.72, 0.72, 0.64), 0.32, (0.23, 0.48, 0.19), -0.18, 0.64, (0.1, 0.32, 0.1), 0.54), nose='pinkball', whiskers=1, teeth=1, short=1,
                  marks=[spot(0xF6F6FA, 0, -0.4, 0.5, 0.26, 0, 0.3, False)]),
    'hamster': dict(fur=0xE59A48, under=0xFFFAF0, ear='small', inner=0xF0A8A0, iris=0x2A1814, eye=(0.36, 0.2, 0.15), parts=base((0.78, 0.74, 0.66), 0.44, (0.25, 0.28, 0.18), -0.18, 0.68, (0.15, 0.14, 0.11), 0.2, -0.16, 0.44), nose='pink', whiskers=1, teeth=1,
                    marks=[spot(0xFFFCF4, 0.56, -0.3, 0.48, 0.32, 16), spot(0xFFFCF4, 0, -0.3, 0.4, 0.3, 0, 0.3, False), spot(0xFFFCF4, 0, 0.6, 0.08, 0.4, 0, 0.5, False)]),
    'chicken': dict(fur=0xFFFCF4, under=0xFFFFFF, iris=0xE08A1E, eye=(0.4, 0.22, 0.13), parts=base((0.64, 0.68, 0.7), 0.22, None, brow=0), beak=(0xF6A41E, 0.13, 0.42, 0.13), bird=1, comb=1, marks=[spot(0xF07A6A, 0.42, 0.2, 0.24, 0.24, 0, 0.5)]),
    'octopus': dict(skin=0xA45CE6, under=0xD9B0FF, iris=0xF0B41E, slit=2, parts=[E((0, 0, 0.42), (0.92, 0.82, 0.92)), E((0, 0.2, -0.2), (0.76, 0.6, 0.4), k=0.3)], eye=(0.38, 0.12, 0.2), mouth='smile', wet=1, suckers=1,
                    marks=[spot(0x7A34C4, 0.4, 0.92, 0.14, 0.11), spot(0x7A34C4, 0.05, 1.05, 0.1, 0.08, 0, 0.3, False), spot(0x7A34C4, 0.68, 0.6, 0.1, 0.12), spot(0x7A34C4, -0.16, 0.72, 0.08, 0.06, 0, 0.3, False)]),
}


def inside(p, m):
    col, x, z, w, h, a, soft, mirror, f = m
    t = np.radians(a)

    def one(px):
        dx, dz = px - x, p[:, 2] - z
        u, v = dx * np.cos(t) + dz * np.sin(t), -dx * np.sin(t) + dz * np.cos(t)
        r = np.sqrt((u / w) ** 2 + (v / h) ** 2)
        return np.clip((1 + soft / 2 - r) / max(soft, 0.02), 0, 1)
    k = np.maximum(one(p[:, 0]), one(-p[:, 0])) if mirror else one(p[:, 0])
    return k * (p[:, 1] > f)


PALE = srgb(0xFF7F8E)


def paint(a, p, wild=0.0):
    """Colour of the coat or skin at points on the head."""
    c = np.tile(srgb(a.get('fur', a.get('skin', 0))), (len(p), 1))
    q = p.copy()
    q[:, 0] += wild * S.noise(p, 9, 3) * 0.05
    q[:, 2] += wild * S.noise(p, 9, 4) * 0.05
    face = (p[:, 1] > -0.05)
    for m in (sorted(a['marks'], key=lambda m: -m[3]) if a.get('disc') else a['marks']):
        k = inside(q, m)[:, None] * face[:, None]
        c = c * (1 - k) + m[0] * k
    if not a.get('black'):
        x, z = (0.6, -0.17) if 'fur' in a else (0.62, -0.08)
        k = inside(p, (None, x, z, 0.17, 0.11, 0, 1.3, True, 0))[:, None] * (0.62 if a.get('fur') not in (0x232B40,) else 0.3)
        c = c * (1 - k) + PALE * k
    return c


def eye_of(a, name):
    ex, ez, er = a.get('eye', (0.35, 0.2, 0.16))
    if name in ('frog', 'crocodile'):
        return ex, ez + 0.02, er * 1.12
    if a.get('black'):
        return ex, ez, er
    return ex * 0.75 + 0.145, ez * 0.6 - 0.03, min(0.235, er * 0.62 + 0.115)


def head(name, mood='calm'):
    a = ANIMALS[name]
    since = S.mark()
    rear = mood == 'rear'
    furry = 'fur' in a
    skull = a['parts']
    earparts, inner = ears(a.get('ear'))
    parts = skull + earparts
    ex, ez, er = eye_of(a, name)
    ef = S.front(skull, [ex], [ez])[0] - er * 0.42
    if a.get('black') or name == 'frog' or name == 'crocodile':
        ef += er * 0.1
    # sockets
    whole = parts + [E((ex, ef + er * 0.55, ez), (er * 1.02, er * 0.9, er * 1.02), mirror=True, k=0.06, cut=True)]
    if a.get('trunk'):
        whole = whole[:len(skull)] + [E((0, 0.72, -0.1), (0.24, 0.3, 0.3), k=0.2)] + whole[len(skull):]
    vert, face = S.surface(whole, 0.034 if not furry else 0.045)
    n = S.grad(whole, vert)
    col = paint(a, vert, 1)
    # ears take their own colours
    if earparts:
        de, ds = S.blend(earparts, vert), S.blend(skull, vert)
        on = np.clip((ds - de) * 14, 0, 1)
        col = earpaint(a, vert, col, on, inner)
    if furry:
        under = col * 0.55
        skin = S.material('skin', attr='col', rough=0.8)
        S.mesh(vert, face, skin, under)
        coat(a, name, whole, skull, earparts, inner, vert, face, (ex, ef, ez, er))
    else:
        bump = ('scales', 16 / a['scales'], 0.55) if a.get('scales') else ('wrinkle', 7, 0.5) if a.get('wrinkle') else ('noise', 14, 0.1)
        grain = 1 + 0.13 * S.noise(vert, 6, 1)[:, None] + 0.09 * S.noise(vert, 19, 2)[:, None]
        skin = S.material('skin', attr='col', rough=0.28 if a.get('wet') else 0.5, sss=0.18, coat=0.5 if a.get('wet') else 0.1, bump=bump)
        S.mesh(vert, face, skin, col * grain)
        if a.get('fuzz'):
            root = S.sprinkle(vert, face, 9000)
            m = S.grad(whole, root)
            S.hairs(root, m * 0.7 + [0, 0, -0.2], np.full(len(root), 0.06), np.full(len(root), 0.0022), np.tile(srgb(a['fuzz']), (len(root), 1)), S.hair_material())
    extras(a, name, whole, rear)
    if not rear:
        eyes(a, ex, ef, ez, er, mood, whole)
        nose_and_mouth(a, name, whole, mood)
    S.place(*S.HEAD, since, turn=not rear)
    if rear:
        around()


def around():
    """The photographer walks round to the back, and takes the lamps along."""
    import math

    import bpy
    cam = bpy.context.scene.camera
    cam.location = (0, 12, S.CZ + 0.9)
    cam.rotation_euler = (math.radians(90 - 4.3), 0, math.pi)
    for o in bpy.data.objects:
        if o.type == 'LIGHT':
            o.location.y = -o.location.y
            o.rotation_euler.z = math.pi - o.rotation_euler.z


def eye_place(name):
    """Distance from the middle, depth, height and radius of the eyes."""
    a = ANIMALS[name]
    ex, ez, er = eye_of(a, name)
    ef = S.front(a['parts'], [ex], [ez])[0] - er * 0.42
    if a.get('black') or name in ('frog', 'crocodile'):
        ef += er * 0.1
    return ex, ef, ez, er


# width and height of the head under a hat, compared with the one that the hats were made for
SEAT = {'frog': (1.0, -0.1), 'crocodile': (0.95, -0.12), 'axolotl': (1.05, -0.22), 'shark': (1.0, -0.02), 'alien': (1.08, 0.16), 'octopus': (1.04, 0.38), 'lion': (1.08, 0.05), 'fire_fox': (0.9, 0.0), 'owl': (0.98, 0.02), 'hedgehog': (1.12, 0.1)}


def seat(name):
    if name in SEAT:
        return SEAT[name]
    e = ANIMALS[name]['parts'][0]
    return 0.12 + e.r[0], e.c[2] + e.r[2] - 0.96


def on_picture(p):
    """From the head to the picture: right and up in units of the camera."""
    import math
    (x0, f0, z0), k = S.HEAD[0], S.HEAD[1][0]
    x, f, z = p[0] * k + x0, p[1] * k + f0, p[2] * k + z0
    t = math.radians(S.TURN)
    x, f = x * math.cos(t) - f * math.sin(t), x * math.sin(t) + f * math.cos(t)
    q = math.radians(4.3)
    return x, z * math.cos(q) - f * math.sin(q)


def earpaint(a, p, col, on, inner):
    fur = srgb(a.get('earfur', a.get('fur', a.get('skin', 0))))
    c = np.tile(fur, (len(p), 1))
    if 'eartip' in a:
        top = p[:, 2].max()
        k = np.clip((p[:, 2] - top + 0.42) / 0.12, 0, 1)[:, None]
        c = c * (1 - k) + srgb(a['eartip']) * k
    if inner:
        (x, f, z), (w, h), sl = inner
        k = inside(p, (None, x, z, w, h, -sl, 0.3, True, f - 0.03))[:, None]
        c = c * (1 - k) + srgb(a['inner']) * k
    return col * (1 - on[:, None]) + c * on[:, None]


def coat(a, name, whole, skull, earparts, inner, vert, face, eye):
    ex, ef, ez, er = eye
    count = 90000 if not a.get('short') else 110000
    root = S.sprinkle(vert, face, count)
    n = S.grad(whole, root)
    x, f, z = root.T
    # no hair inside the sockets
    de = np.minimum(np.linalg.norm(root - [ex, ef + er * 0.5, ez], axis=1), np.linalg.norm(root - [-ex, ef + er * 0.5, ez], axis=1))
    keep = de > er * 1.0
    root, n, x, f, z, de = root[keep], n[keep], x[keep], f[keep], z[keep], de[keep]
    N = len(root)
    col = paint(a, root, 1)
    on = np.zeros(N)
    if earparts:
        on = np.clip((S.blend(skull, root) - S.blend(earparts, root)) * 14, 0, 1)
        col = earpaint(a, root, col, on, inner)
    # hair flows from the nose over the face to the back and down
    flow = root - np.array([0, 1.15, -0.05])
    flow -= n * (flow * n).sum(1, keepdims=True)
    flow /= np.maximum(np.linalg.norm(flow, axis=1, keepdims=True), 1e-6)
    up = np.tile([0, -0.2, 1.0], (N, 1))
    flow = flow * (1 - on[:, None]) + up * on[:, None]
    # tufts: neighbours lean the same way
    clump = np.stack([S.noise(root, 13, 21), S.noise(root, 13, 22), S.noise(root, 13, 23)], 1) * 0.16 + np.stack([S.noise(root, 34, 24), S.noise(root, 34, 25), S.noise(root, 34, 26)], 1) * 0.12
    d = n * 0.62 + flow * 0.7 + clump + S.rng.normal(size=(N, 3)) * 0.1
    d /= np.linalg.norm(d, axis=1, keepdims=True)
    side = np.clip((np.abs(x) - 0.35) / 0.5, 0, 1)
    muzzle = np.clip((f - 0.62) / 0.3, 0, 1)
    long = 0.62 if a.get('short') else a.get('long', 1.0)
    l = (0.062 + 0.045 * side * (z < 0.45) + 0.02 * np.clip(z - 0.5, 0, 1)) * (0.45 + 0.55 * long)
    l = l * (1 - 0.72 * muzzle) * np.clip((de - er) / 0.25, 0.22, 1)
    l = l * (1 - on * 0.45)
    if a.get('bird'):
        l *= 0.75
    if a.get('bald'):
        # bare face
        k = np.zeros(N)
        for m in a['marks']:
            k = np.maximum(k, inside(root, m))
        l = np.where(k > 0.5, 0.012, l)
    if a.get('bareear'):
        l = np.where((on > 0.5) & (n[:, 1] > 0.3), 0.012, l)
    if a.get('spikes'):
        back = (z > 0.5 - 0.25 * np.abs(x)) | (np.abs(x) > 0.72) | (f < 0.05)
        l = np.where(back, 0.03, l)
    if name == 'cow' or name == 'unicorn':
        l *= 0.7
    l *= S.rng.uniform(0.72, 1.2, N)
    tone = 1.06 + 0.11 * S.rng.normal(size=N) + 0.07 * S.noise(root, 5, 31) + 0.06 * S.noise(root, 24, 32)
    col = col * np.clip(tone, 0.45, 1.6)[:, None]
    r = np.full(N, 0.0052 if not a.get('bird') else 0.0085) * a.get('coarse', 1.0)
    S.hairs(root, d, l, r, col, S.hair_material(0.3 if a.get('bird') else 0.38))
    if a.get('whiskers'):
        w = S.material('whisker', col=(0.9, 0.9, 0.92), rough=0.3)
        for s in (-1, 1):
            for k in range(5):
                x0, z0 = s * (0.15 + 0.03 * (k % 2)), -0.2 - 0.035 * k + 0.05
                f0 = S.front(whole, [x0], [z0])[0]
                e = 0.62 + 0.12 * (k % 3)
                p = S.smooth_line([(x0, f0, z0), (x0 + s * e * 0.5, f0 + 0.03, z0 + 0.06 - k * 0.035), (x0 + s * e, f0 - 0.2, z0 + 0.05 - k * 0.1)], 14)
                S.tube(p, np.linspace(0.0085, 0.0025, 14), w)
    if a.get('mane'):
        mane(a)
    if a.get('spikes'):
        m = S.sprinkle(vert, face, 5200)
        x, f, z = m.T
        back = ((z > 0.56 - 0.25 * np.abs(x)) | (np.abs(x) > 0.76) | (f < 0.0)) & (S.blend(skull, m) < 0.05)
        m = m[back]
        c = m - np.array([0, 0.15, 0.0])
        c /= np.linalg.norm(c, axis=1, keepdims=True)
        q = c + S.rng.normal(size=m.shape) * 0.16
        seg = S.rng.uniform(0.32, 0.5, len(m))
        dark = np.tile(srgb(0x4A2E22), (len(m), 1)) * S.rng.uniform(0.6, 1.5, (len(m), 1))
        S.hairs(m, q, seg, np.full(len(m), 0.017), dark, S.hair_material(0.3), bend=np.zeros((len(m), 3)))
        S.hairs(m + q * seg[:, None] * 0.55, q, seg * 0.5, np.full(len(m), 0.0095), np.tile(srgb(0xF4E2C0), (len(m), 1)), S.hair_material(0.3), bend=np.zeros((len(m), 3)))


def mane(a):
    N = 46000
    t = S.rng.uniform(0, 2 * np.pi, N)
    d = S.rng.uniform(0, 1, N)
    r = 0.74 + d * 0.16
    root = np.stack([np.sin(t) * r, 0.32 - d * 0.75, 0.16 + np.cos(t) * r * 0.95], 1)
    out = np.stack([np.sin(t), np.full(N, 0.05), np.cos(t)], 1)
    lock = np.stack([S.noise(root, 11, 41), S.noise(root, 11, 42), S.noise(root, 11, 43)], 1) * 0.5
    dirs = out + lock + S.rng.normal(size=(N, 3)) * 0.1
    l = S.rng.uniform(0.27, 0.4, N) * (1 - 0.22 * np.clip(np.cos(t), 0, 1) - 0.45 * np.clip(-np.cos(t), 0, 1))
    base_ = srgb(a['mane'])
    c = base_ * (0.7 + 0.6 * S.noise(root, 9, 44)[:, None] * 0.5 + S.rng.uniform(0, 0.6, (N, 1))) + srgb(0xE08A2A) * 0.35 * (1 - d[:, None])
    S.hairs(root, dirs, l, np.full(N, 0.006), c, S.hair_material(), bend=np.tile([0, 0, -0.45], (N, 1)), seg=7)


def eyes(a, ex, ef, ez, er, mood, whole):
    import bpy
    iris = srgb(a['iris'])
    name_is_wild = a.get('scales')
    m = bpy.data.materials.new('eye')
    m.use_nodes = True
    t = m.node_tree
    b = t.nodes['Principled BSDF']
    b.inputs['Roughness'].default_value = 0.12
    b.inputs['Coat Weight'].default_value = 1
    b.inputs['Coat Roughness'].default_value = 0.0
    b.inputs['Coat IOR'].default_value = 1.6
    at = t.nodes.new('ShaderNodeAttribute')
    at.attribute_name = 'col'
    t.links.new(at.outputs['Color'], b.inputs['Base Color'])
    t.links.new(at.outputs['Color'], b.inputs['Emission Color'])
    b.inputs['Emission Strength'].default_value = 0.12
    big = mood == 'scared'
    r = er * (1.1 if big else 1)
    seg = 128
    look = np.radians(S.TURN * 0.5)
    for s in (-1, 1):
        u, v = np.meshgrid(np.linspace(0, 2 * np.pi, seg, endpoint=False), np.linspace(0, np.pi, 97))
        p = np.stack([np.sin(v) * np.cos(u), np.cos(v), np.sin(v) * np.sin(u)], -1).reshape(-1, 3)
        ang, th = v.ravel(), u.ravel()
        fib = S.noise(np.stack([np.cos(th) * 9, np.sin(th) * 9, ang * 1.5], 1), 3.2, 5) + 0.6 * S.noise(np.stack([np.cos(th) * 22, np.sin(th) * 22, ang * 2], 1), 3, 6)
        R, P = 1.02, 0.66 * (0.62 if big else 1.0)
        c = np.tile(srgb(0xF6F2EC), (len(p), 1))
        k = np.clip(ang / R, 0, 1)
        ir = iris * (0.75 + 0.8 * np.clip(k - 0.35, 0, 1) * 1.5)[:, None] * (1 + 0.42 * fib)[:, None] + iris * 0.35
        low = np.clip(-np.sin(th), 0, 1) * np.clip(k - 0.3, 0, 1)
        ir = ir * (1 + 0.9 * low)[:, None]
        if a.get('black'):
            c[:] = srgb(0x0A0E14)
        else:
            q = np.clip((R - ang) / 0.05, 0, 1)[:, None]
            c = c * (1 - q) + ir * q
            q = np.clip(1 - np.abs(ang - R) / 0.09, 0, 1)[:, None]
            c = c * (1 - q * 0.85)
            slit = a.get('slit', 0)
            pr = ang
            if slit == 1 and name_is_wild and not big:
                pr = np.sqrt((np.sin(ang) * np.cos(th) / 0.72) ** 2 + (np.sin(ang) * np.sin(th) / 1.18) ** 2)
            elif slit == 2:
                pr = np.sqrt((np.sin(ang) * np.cos(th) / 1.25) ** 2 + (np.sin(ang) * np.sin(th) / 0.62) ** 2)
            q = np.clip((P - pr) / 0.05, 0, 1)[:, None]
            c = c * (1 - q) + 0.004 * q
        f = []
        for j in range(96):
            i = np.arange(seg)
            f += list(zip(j * seg + i, j * seg + (i + 1) % seg, (j + 1) * seg + (i + 1) % seg, (j + 1) * seg + i))
        g = p.copy()
        # they look at the viewer, not past them
        g[:, 0], g[:, 1] = p[:, 0] * np.cos(look) + p[:, 1] * np.sin(look), p[:, 1] * np.cos(look) - p[:, 0] * np.sin(look)
        S.mesh(g * r * np.array([1, 0.95, 1.04]) + [s * ex, ef, ez], f, m, c)
        # dark rim of the lids
        rim = S.material('rim', col=DARK * 0.35, rough=0.35, coat=0.4)
        w = np.linspace(0, 2 * np.pi, 60, endpoint=False)
        ff = ef + r * 0.92 * np.sqrt(np.clip(1 - 0.985 ** 2, 0, 1)) + 0.02
        S.tube(np.stack([s * ex + np.cos(w) * r * 1.0, np.full(60, ff), ez + np.sin(w) * r * 1.07], 1), er * (0.035 + 0.045 * np.clip(np.sin(w), 0, 1)), rim, close=True)
        # a second small light, as in a photograph
        if not (mood in ('happy', 'closed')):
            g = S.material('spark', col=(1, 1, 1), emit=((1, 1, 1), 2.6))
            S.ball((s * ex + r * 0.3, ef + r * 0.88, ez + r * 0.4), (r * 0.23, r * 0.06, r * 0.25), g)
            S.ball((s * ex - r * 0.26, ef + r * 0.92, ez - r * 0.38), (r * 0.11, r * 0.04, r * 0.11), g)
        lid(a, s, ex, ef, ez, r, mood, whole)
        if a.get('lashes') or mood in ('happy', 'closed'):
            for k in range(5):
                q = -0.8 + k * 0.4
                bend = 1 if mood == 'happy' else -1 if mood == 'closed' else 1
                zz = ez + (r * (0.42 - q * q * 0.6) if bend > 0 else -r * (0.42 - q * q * 0.6)) if mood in ('happy', 'closed') else ez + r * 1.06 * np.cos(q * 0.9)
                x0 = s * ex + q * r * 1.02
                d = 0.075 * (1 if a.get('lashes') else 0.55)
                S.tube([(x0, ef + r * 0.98, zz), (x0 + q * d * 0.7, ef + r * 1.15, zz + bend * d)], [0.013, 0.004], rim)


def lid(a, s, ex, ef, ez, r, mood, whole):
    """Lids are shells round the eye; hair grows on them too."""
    shut = mood in ('happy', 'closed')
    cut = {'angry': 0.42}.get(mood, None)
    if mood == 'calm' and a.get('lid'):
        cut = 0.95 - a['lid'] * 0.9
    if mood in ('calm', 'angry') and cut is None:
        cut = 0.88
    if mood == 'scared':
        return
    seg = 40
    u, v = np.meshgrid(np.linspace(-np.pi / 2, np.pi / 2, seg), np.linspace(-np.pi / 2, np.pi / 2, seg))
    p = np.stack([np.cos(v) * np.sin(u), np.cos(v) * np.cos(u), np.sin(v)], -1)
    x, z = p[..., 0], p[..., 2]
    tilt = (0.5 if mood == 'angry' else 0) * s
    line = np.full_like(x, -9.0) if shut else cut + tilt * x * 1.0 + (0.0 if mood == 'angry' else -0.3 * x * x - 0.045 * s * x)
    ok = z > line
    f = [(j * seg + i, j * seg + i + 1, (j + 1) * seg + i + 1, (j + 1) * seg + i) for j in range(seg - 1) for i in range(seg - 1) if ok[j, i] and ok[j + 1, i + 1] and ok[j, i + 1] and ok[j + 1, i]]
    if not f:
        return
    q = p.reshape(-1, 3) * r * np.array([1.06, 1.02, 1.12]) + [s * ex, ef, ez]
    c = paint(a, np.concatenate([q[:, :1], np.full((len(q), 1), 1.0), q[:, 2:]], 1)) * (0.5 if 'fur' in a else 0.95)
    if a.get('black'):
        c = np.tile(srgb(a['skin']), (len(q), 1))
    S.mesh(q, f, S.material('lid', attr='col', rough=0.6), c)
    if 'fur' in a:
        fa = np.array([(b[0], b[1], b[2]) for b in f] + [(b[0], b[2], b[3]) for b in f])
        root = S.sprinkle(q, fa, 5200)
        n = (root - [s * ex, ef, ez]) / r
        d = n * 0.3 + np.stack([n[:, 0] * 0.6, -0.3 + 0 * n[:, 0], np.where(n[:, 2] > 0, 0.9, -0.9)], 1) + S.rng.normal(size=root.shape) * 0.14
        hc = paint(a, np.stack([root[:, 0], np.ones(len(root)), root[:, 2]], 1), 1) * S.rng.uniform(0.7, 1.3, (len(root), 1))
        S.hairs(root, d, S.rng.uniform(0.03, 0.055, len(root)), np.full(len(root), 0.005), hc, S.hair_material())
    dark = S.material('lash', col=DARK * 0.3, rough=0.4)
    t = np.linspace(-0.97, 0.97, 30)
    if shut:
        e = (0.42 - t * t * 0.6) * (1 if mood == 'happy' else -1)
        g = np.sqrt(np.clip(1 - t * t - e * e, 0.0, 1))
        S.tube(np.stack([s * ex + t * r * 1.07, ef + g * r * 1.04 + 0.02, ez + e * r * 1.1], 1), er_width(r) * np.sqrt(1.05 - t * t), dark)
    else:
        e = cut + tilt * t + (0.0 if mood == 'angry' else -0.3 * t * t - 0.045 * s * t)
        g = 1 - t * t - e * e
        k = g > 0
        S.tube(np.stack([s * ex + t[k] * r * 1.07, ef + np.sqrt(g[k]) * r * 1.03 + 0.012, ez + e[k] * r * 1.13], 1), er_width(r) * 0.8, dark)
    if mood == 'angry':
        # a frown of dark hair
        N = 1500
        w = S.rng.uniform(-1, 1, N)
        x0 = s * (ex + w * r * 1.15)
        z0 = ez + r * (1.12 + 0.42 * w) + S.rng.normal(size=N) * 0.022
        f0 = S.front(whole, x0, z0) + 0.05
        root = np.stack([x0, f0, z0], 1)
        d = np.tile([s * 0.8, 0.45, 0.4], (N, 1)) + S.rng.normal(size=(N, 3)) * 0.16
        base_ = srgb(a.get('fur', a.get('skin'))) * 0.13
        S.hairs(root, d, np.full(N, 0.11), np.full(N, 0.0075), np.tile(base_, (N, 1)), S.hair_material())


def er_width(r):
    return max(0.014, r * 0.1)


def nose_and_mouth(a, name, whole, mood):
    kind = a.get('nose')
    wet = S.material('nose', col=srgb(0x1A1214), rough=0.22, coat=0.9, bump=('scales', 42, 0.35))
    pink = S.material('pink', col=srgb(0xE8808C), rough=0.3, coat=0.6, sss=0.2, bump=('scales', 42, 0.25))
    line = S.material('line', col=DARK * 0.35, rough=0.5)
    y = lambda x, z: S.front(whole, [x], [z])[0]
    nz = None
    if kind in ('dog', 'pink', 'lion', 'pinkball'):
        m = {'dog': wet, 'pink': pink, 'pinkball': pink}.get(kind) or S.material('ln', col=srgb(0x8A3A34), rough=0.3, coat=0.7, bump=('scales', 42, 0.3))
        w = {'dog': 0.115, 'pink': 0.09, 'lion': 0.13, 'pinkball': 0.1}[kind]
        nz = -0.12 if kind != 'pinkball' else -0.16
        f = y(0, nz)
        p = [E((0, f, nz), (w, 0.07, w * 0.55), k=0.05), E((0, f + 0.01, nz - w * 0.42), (w * 0.5, 0.06, w * 0.42), k=0.06)]
        if kind == 'pinkball':
            p = [E((0, f, nz), (w, w * 0.8, w * 0.85))]
        else:
            p += [E((w * 0.5, f + 0.07, nz - w * 0.12), (w * 0.2, 0.05, w * 0.15), (0, -20, 0), mirror=True, k=0.02, cut=True)]
        v, fa = S.surface(p, 0.0085, (-0.25, f - 0.14, nz - 0.2), (0.25, f + 0.14, nz + 0.16))
        S.mesh(v, fa, m)
        nz -= w * 0.6
    elif kind == 'koala':
        f = y(0, -0.02)
        v, fa = S.surface([E((0, f + 0.02, 0.0), (0.185, 0.13, 0.27)), E((0.07, f + 0.14, -0.17), (0.035, 0.06, 0.03), mirror=True, k=0.02, cut=True)], 0.014, (-0.3, f - 0.2, -0.35), (0.3, f + 0.25, 0.35))
        S.mesh(v, fa, wet)
        nz = -0.25
    elif kind == 'capy':
        f = y(0, 0.1)
        v, fa = S.surface([E((0, f - 0.02, 0.1), (0.2, 0.08, 0.1)), E((0.1, f + 0.05, 0.09), (0.045, 0.06, 0.035), (0, 25, 0), mirror=True, k=0.02, cut=True)], 0.012, (-0.3, f - 0.2, -0.1), (0.3, f + 0.2, 0.3))
        S.mesh(v, fa, S.material('cn', col=srgb(0x3A241A), rough=0.4, coat=0.3, bump=('scales', 36, 0.4)))
        nz = 0.0
    elif kind == 'snout':
        f = y(0, -0.08)
        m = S.material('sn', col=srgb(0xE87290), rough=0.32, coat=0.5, sss=0.2, bump=('wrinkle', 9, 0.3))
        v, fa = S.surface([E((0, f - 0.02, -0.08), (0.26, 0.13, 0.19)), E((0.095, f + 0.12, -0.07), (0.045, 0.07, 0.075), mirror=True, k=0.03, cut=True)], 0.014, (-0.4, f - 0.25, -0.4), (0.4, f + 0.25, 0.25))
        S.mesh(v, fa, m)
        nz = -0.27
    elif kind == 'cow':
        d = S.material('nh', col=srgb(0x6A2A32), rough=0.6)
        for s in (-1, 1):
            S.ball((s * 0.22, y(s * 0.22, -0.16) - 0.005, -0.16), (0.06, 0.03, 0.045), d, (0, s * -20, 0))
        nz = -0.3
    elif kind in ('horse', 'holes'):
        d = S.material('nh', col=srgb(0x8A5A7A if kind == 'horse' else 0x0E3A30), rough=0.6)
        zz = -0.2 if kind == 'horse' else -0.04
        for s in (-1, 1):
            S.ball((s * 0.14, y(s * 0.14, zz) - 0.005, zz), (0.036, 0.025, 0.05), d, (0, s * 20, 0))
        nz = zz - 0.1
    elif kind == 'ape':
        d = S.material('nh', col=srgb(0x5A2E1E), rough=0.6)
        for s in (-1, 1):
            S.ball((s * 0.06, y(s * 0.06, -0.06) - 0.004, -0.06), (0.026, 0.02, 0.036), d, (0, s * 25, 0))
        nz = -0.12
    opened = mood in ('happy', 'scared')
    if a.get('beak'):
        c, w, l, z0 = a['beak']
        m = S.material('beak', col=srgb(c), rough=0.3, coat=0.4, sss=0.1, bump=('noise', 9, 0.15))
        f = y(0, z0 - 0.05) - 0.06
        gap = 0.09 if opened else 0.0
        S.mesh(*S.surface([E((0, f + l * 0.36, z0 + gap * 0.3), (w * 1.1, l * 0.62, w * 0.62), (-14, 0, 0))], 0.02, (-0.5, f - 0.5, z0 - 0.5), (0.5, f + 0.8, z0 + 0.5)), m)
        S.mesh(*S.surface([E((0, f + l * 0.26, z0 - w * 0.62 - gap), (w * 0.8, l * 0.46, w * 0.36), (-8, 0, 0))], 0.02, (-0.5, f - 0.5, z0 - 0.6), (0.5, f + 0.8, z0 + 0.4)), S.material('b2', col=srgb(c) * 0.72, rough=0.35, coat=0.3))
        if opened:
            S.ball((0, f + l * 0.24, z0 - w * 0.45), (w * 0.62, l * 0.34, w * 0.3), S.material('t', col=srgb(0xC83A4A), rough=0.4))
        if a.get('comb'):
            r = S.material('comb', col=srgb(0xD81E2C), rough=0.35, coat=0.3, sss=0.3, bump=('noise', 26, 0.35))
            for s in (-1, 1):
                S.ball((s * 0.075, f + 0.08, z0 - 0.33), (0.085, 0.07, 0.15), r, taper=0.4)
        return
    if a.get('trunk'):
        trunk(a, mood, line)
        return
    style = a.get('mouth')
    if style in ('wide', 'smile', 'croc', 'shark'):
        w, z0, lift = {'wide': (0.66, -0.2, 0.2), 'smile': (0.3, -0.22, 0.09), 'croc': (0.44, -0.3, 0.05), 'shark': (0.5, -0.3, 0.16)}[style]
        t = np.linspace(-1, 1, 40)
        if opened:
            hole(whole, 0, z0 - 0.03, w * (0.62 if mood == 'happy' else 0.4), 0.14 if mood == 'happy' else 0.17, mood == 'happy')
        zz = z0 + lift * t * t * (-0.6 if mood == 'angry' else 1)
        x = t * w
        f = S.front(whole, x, zz)
        S.tube(np.stack([x, f + 0.002, zz], 1), 0.019 * np.sqrt(1.12 - t * t), line)
        if style in ('croc', 'shark'):
            ivory = S.material('tooth', col=srgb(0xFFF8E4), rough=0.25, coat=0.6)
            for k in range(-4, 5):
                x0 = k * w * 0.21
                z1 = np.interp(x0, x, zz)
                S.ball((x0, y(x0, z1) + 0.012, z1 - 0.045), (0.036, 0.03, 0.075), ivory, (180, 0, 0), 20, 0.9)
        return
    z0 = (nz if nz is not None else -0.15)
    mz = z0 - 0.075
    if opened:
        hole(whole, 0, mz - 0.06, 0.2 if mood == 'happy' else 0.12, 0.15 if mood == 'happy' else 0.15, mood == 'happy', 0.1 if 'fur' in a else 0.05)
    if mood == 'scared':
        return
    S.tube(np.stack([np.zeros(8), S.front(whole, np.zeros(8), np.linspace(z0 + 0.02, mz, 8)) + 0.03, np.linspace(z0 + 0.02, mz, 8)], 1), 0.013, line)
    for s in (-1, 1):
        t = np.linspace(0, 1, 18)
        w = 0.2 if name not in ('cow', 'capybara', 'monkey') else 0.25
        x = s * t * w
        zz = mz + (0.1 * np.sin(t * 3.0) - 0.02 if mood == 'angry' else -0.075 * np.sin(t * np.pi * 0.8) + 0.075 * t * t)
        S.tube(np.stack([x, S.front(whole, x, zz) + 0.03, zz], 1), 0.02 * np.sqrt(1.1 - t * t), line)
    if a.get('teeth'):
        ivory = S.material('tooth', col=srgb(0xFFFDF2), rough=0.25, coat=0.6)
        for s in (-1, 1):
            S.mesh(*S.surface([E((s * 0.034, y(0, mz) + 0.02, mz - 0.075), (0.032, 0.022, 0.066), k=0.01)], 0.009, (-0.12, y(0, mz) - 0.1, mz - 0.2), (0.12, y(0, mz) + 0.12, mz + 0.05)), ivory)


def hole(whole, x, z, w, h, smile, up=0.05):
    """An open mouth lies on the surface like a lens: dark, with a tongue."""
    d = S.material('mouth', col=srgb(0x4A0E18), rough=0.5)
    t = S.material('tongue', col=srgb(0xF0687E), rough=0.32, coat=0.5, sss=0.2, bump=('noise', 22, 0.2))
    g = np.linspace(-1, 1, 26)
    u, v = np.meshgrid(g, g)
    r = np.sqrt(u * u + v * v)
    q = np.maximum(np.abs(u), np.abs(v)) / np.maximum(r, 1e-6)
    u, v = u * q, v * q
    v2 = np.where(v > 0, v * (0.25 if smile else 1), v)

    def sheet(cx, cz, ww, hh, lift, m, vv):
        xx, zz = cx + u * ww, cz + vv * hh
        f = S.front(whole, xx.ravel(), zz.ravel()).reshape(xx.shape) + lift * np.sqrt(np.clip(1 - u * u - v * v, 0, 1)) + up
        p = np.stack([xx, f, zz], -1).reshape(-1, 3)
        n = len(g)
        S.mesh(p, [(j * n + i, j * n + i + 1, (j + 1) * n + i + 1, (j + 1) * n + i) for j in range(n - 1) for i in range(n - 1)], m)
    sheet(x, z, w, h * 1.25, 0.0, d, v2)
    sheet(x, z - h * 0.72, w * 0.62, h * 0.46, 0.05, t, v)


def trunk(a, mood, line):
    m = S.material('trunk', col=srgb(a['skin']), rough=0.5, sss=0.15, bump=('wrinkle', 7, 0.5))
    c = S.smooth_line([(0, 0.75, 0.1), (0, 1.12, -0.12), (0.03, 1.28, -0.42), (0.12, 1.32, -0.66), (0.3, 1.36, -0.72 if mood != 'happy' else -0.6), (0.4, 1.4, -0.56 if mood != 'happy' else -0.38)], 60)
    r = np.interp(np.linspace(0, 1, 60), [0, 0.3, 1], [0.27, 0.2, 0.1]) * (1 + 0.035 * np.sin(np.arange(60) * 1.55))
    S.tube(c, r, m)
    e = S.material('end', col=srgb(0x5A3A48), rough=0.6)
    d = c[-1] - c[-3]
    for s in (-1, 1):
        S.ball(c[-1] + d * 0.3 + np.array([s * 0.035, 0.03, 0.01]), (0.02, 0.03, 0.025), e)
    i = S.material('ivory', col=srgb(0xFFF6DC), rough=0.22, coat=0.5)
    for s in (-1, 1):
        p = S.smooth_line([(s * 0.3, 0.72, -0.24), (s * 0.38, 0.98, -0.44), (s * 0.44, 1.2, -0.42)], 20)
        S.tube(p, np.linspace(0.07, 0.014, 20), i)


def extras(a, name, whole, rear):
    h = a.get('horns')
    if h == 'dragon':
        m = S.material('horn', col=srgb(0xF2DFA0), rough=0.35, coat=0.3, bump=('noise', 12, 0.4))
        for s in (-1, 1):
            p = S.smooth_line([(s * 0.42, 0.0, 0.8), (s * 0.55, -0.12, 1.15), (s * 0.5, -0.1, 1.5), (s * 0.62, 0.02, 1.72)], 40)
            S.tube(p, np.linspace(0.15, 0.015, 40) * (1 + 0.06 * np.sin(np.arange(40) * 1.5)), m)
            fin = S.material('fin', col=srgb(0x1B6E58), rough=0.45, sss=0.3, bump=('noise', 9, 0.3))
            for k in range(4):
                q = 0.5 - k * 0.42
                e = (s * (1.42 - k * 0.09), -0.3, 0.2 + 0.5 * np.sin(q))
                S.tube(S.smooth_line([(s * 0.74, -0.05, 0.14 + 0.06 * q), ((s * 0.74 + e[0]) / 2, -0.1, 0.16 + 0.3 * np.sin(q)), e], 16), np.linspace(0.075, 0.012, 16), fin)
        sp = S.material('spike', col=srgb(0x156050), rough=0.4)
        for k in range(4):
            S.ball((0, 0.56 - k * 0.3, 0.86 + 0.1 * min(k, 2)), (0.07, 0.13, 0.17), sp, taper=0.95, seg=24)
    elif h == 'cow':
        m = S.material('horn', col=srgb(0xEFE2C4), rough=0.3, coat=0.4, bump=('noise', 10, 0.25))
        for s in (-1, 1):
            p = S.smooth_line([(s * 0.42, -0.02, 0.82), (s * 0.66, 0.02, 0.98), (s * 0.7, 0.06, 1.26)], 30)
            S.tube(p, np.linspace(0.12, 0.02, 30), m)
    elif h == 'unicorn':
        m = S.material('horn', col=srgb(0xF6C64A), rough=0.18, metal=0.75, coat=0.6)
        t = np.linspace(0, 1, 90)
        base_ = np.array([0, 0.42, 0.84]) + np.outer(t, [0, 0.25, 1.02])
        S.tube(base_, 0.115 * (1 - t) + 0.008, m)
        w = t * 34
        r = 0.115 * (1 - t) + 0.012
        S.tube(base_ + np.stack([np.cos(w) * r, np.sin(w) * r, 0 * t], 1), 0.026 * (1 - t) + 0.004, S.material('ho2', col=srgb(0xFFE28A), rough=0.2, metal=0.6))
    if a.get('forelock'):
        N = 26000
        k = S.rng.integers(0, 4, N)
        u = S.rng.uniform(0, 1, N)
        x0 = -0.3 + 0.62 * (k + u) / 4 - 0.0
        root = np.stack([x0, 0.28 - 0.5 * S.rng.uniform(0, 1, N), 0.92 - 0.35 * np.abs(x0)], 1)
        d = np.stack([0.75 + 0.35 * u + 0.25 * k * 0.3, 0.55 + 0 * u, 0.35 - 0.1 * k], 1) + np.stack([S.noise(root, 14, s) for s in (51, 52, 53)], 1) * 0.16 + S.rng.normal(size=(N, 3)) * 0.05
        c = np.stack([srgb(v) for v in a['forelock']])[k] * S.rng.uniform(0.7, 1.2, (N, 1))
        S.hairs(root, d, S.rng.uniform(0.5, 0.85, N), np.full(N, 0.0055), c, S.hair_material(0.25), bend=np.tile([0.1, 0.1, -1.15], (N, 1)), seg=8)
        # the mane behind
        root = np.stack([S.rng.uniform(-0.75, 0.75, N), -0.35 - 0.3 * S.rng.uniform(0, 1, N), S.rng.uniform(0.1, 0.85, N)], 1)
        k = np.clip(((root[:, 2] - 0.1) / 0.75 * 4).astype(int), 0, 3)
        d = np.stack([np.sign(root[:, 0]) * 0.9, 0 * u, 0.3 + 0 * u], 1) + np.stack([S.noise(root, 12, s) for s in (54, 55, 56)], 1) * 0.3
        c = np.stack([srgb(v) for v in a['forelock']])[k] * S.rng.uniform(0.7, 1.2, (N, 1))
        S.hairs(root, d, S.rng.uniform(0.5, 0.75, N), np.full(N, 0.0055), c, S.hair_material(0.25), bend=np.tile([0, 0, -1.0], (N, 1)), seg=8)
    if a.get('gills'):
        m = S.material('gill', col=srgb(0xD23A66), rough=0.35, coat=0.4, sss=0.4)
        for s in (-1, 1):
            for k in range(3):
                q = 0.75 - k * 0.55
                e = np.array([s * (1.62 - 0.05 * abs(k - 1)), -0.15, 0.2 + 0.72 * np.sin(q)])
                p = S.smooth_line([(s * 0.8, 0.0, 0.18 + 0.2 * q), (s * 1.2, -0.02, 0.22 + 0.5 * np.sin(q)), e], 24)
                S.tube(p, np.linspace(0.075, 0.02, 24), m)
                N = 1500
                t = S.rng.uniform(0.15, 1, N)
                i = (t * 23).astype(int)
                d = np.stack([s * 0.35 + 0 * t, 0.3 * S.rng.normal(size=N), np.sign(S.rng.uniform(-1, 1, N)) * 1.0], 1) + S.rng.normal(size=(N, 3)) * 0.15
                S.hairs(p[i], d, 0.17 * (1.15 - t * 0.6), np.full(N, 0.011), np.tile(srgb(0xF05A84), (N, 1)) * S.rng.uniform(0.7, 1.2, (N, 1)), S.hair_material(0.3), bend=np.tile([s * 0.5, 0, 0], (N, 1)))
    if a.get('comb'):
        r = S.material('comb', col=srgb(0xD81E2C), rough=0.35, coat=0.3, sss=0.3, bump=('noise', 26, 0.35))
        S.mesh(*S.surface([E((0, 0.62 - k * 0.26, 0.98 + (0.1 if k in (1, 2) else 0)), (0.075, 0.17, 0.2 + (0.07 if k in (1, 2) else 0)), k=0.08) for k in range(4)], 0.03), r)
    if a.get('antennae'):
        m = S.material('ant', col=srgb(0x4E9E34), rough=0.4)
        g = S.material('tip', col=srgb(0xFF6AD0), rough=0.2, coat=1, emit=(srgb(0xFF4AC0), 0.7))
        for s in (-1, 1):
            S.tube(S.smooth_line([(s * 0.3, 0, 1.0), (s * 0.42, 0.02, 1.3), (s * 0.6, 0.1, 1.55)], 24), np.linspace(0.045, 0.028, 24), m)
            S.ball((s * 0.62, 0.11, 1.62), (0.125, 0.125, 0.125), g)
    if a.get('flames'):
        flames()


def flames():
    N = 30000
    t = S.rng.uniform(-2.05, 2.05, N)
    d0 = S.rng.uniform(0, 1, N)
    r = 0.5 + 0.3 * d0
    root = np.stack([np.sin(t) * r, -0.15 - 0.5 * d0, 0.3 + np.cos(t) * r], 1)
    tongue = np.abs(np.sin(t * 4.2 + d0 * 1.3))
    l = (0.26 + 0.4 * tongue ** 2) * S.rng.uniform(0.65, 1.05, N) * (1 - 0.3 * np.abs(t) / 2.05)
    d = np.stack([np.sin(t) * 0.85, 0 * t, np.cos(t) * 0.7 + 0.4], 1) + np.stack([S.noise(root, 10, s) for s in (61, 62, 63)], 1) * 0.22
    import bpy
    m = bpy.data.materials.new('fire')
    m.use_nodes = True
    n = m.node_tree
    n.nodes.remove(n.nodes['Principled BSDF'])
    e = n.nodes.new('ShaderNodeEmission')
    i = n.nodes.new('ShaderNodeHairInfo')
    ramp = n.nodes.new('ShaderNodeValToRGB')
    c = ramp.color_ramp
    c.elements[0].color = (*srgb(0xFFF0A0), 1)
    c.elements[1].color = (*srgb(0xC81408), 1)
    for pos, v in ((0.3, 0xFFC02A), (0.62, 0xFF6A10)):
        q = c.elements.new(pos)
        q.color = (*srgb(v), 1)
    e.inputs[1].default_value = 1.15
    n.links.new(i.outputs['Intercept'], ramp.inputs[0])
    n.links.new(ramp.outputs[0], e.inputs[0])
    n.links.new(e.outputs[0], n.nodes['Material Output'].inputs['Surface'])
    S.hairs(root, d, l, np.full(N, 0.013), np.ones((N, 3)), m, bend=np.tile([0, 0, 0.3], (N, 1)), seg=8)


TAILS = {'fox': 'brush', 'wolf': 'brush', 'fire_fox': 'fire', 'cat': 'thin', 'tiger': 'thin', 'lion': 'tuft', 'monkey': 'curl', 'raccoon': 'rings', 'red_panda': 'rings', 'shiba': 'roll',
         'bunny': 'puff', 'panda': 'puff', 'bear': 'puff', 'hamster': 'puff', 'dragon': 'lizard', 'crocodile': 'lizard', 'shark': 'fin', 'axolotl': 'paddle', 'mouse': 'bare', 'pig': 'spring',
         'cow': 'rope', 'elephant': 'rope', 'unicorn': 'rainbow', 'chicken': 'fan', 'octopus': 'arms'}


def furry_tube(c, r, colour, length, count, thick=0.0055, mat=None):
    """A tail: a spine with hair on it. colour(t, side) gives the colour along the way."""
    n = len(c)
    core = S.material('core', col=np.clip(colour(np.array([0.5]), np.array([0.0]))[0] * 0.4, 0, 1), rough=0.8)
    S.tube(c, r * 0.92, core)
    t = S.rng.uniform(0, 1, count)
    i = np.clip((t * (n - 1)).astype(int), 0, n - 2)
    d = c[i + 1] - c[i]
    d /= np.linalg.norm(d, axis=1, keepdims=True)
    o = S.rng.normal(size=(count, 3))
    o -= d * (o * d).sum(1, keepdims=True)
    o /= np.linalg.norm(o, axis=1, keepdims=True)
    rad = np.interp(t, np.linspace(0, 1, n), r)
    root = c[i] + (c[i + 1] - c[i]) * (t * (n - 1) - i)[:, None] + o * rad[:, None] * 0.9
    clump = np.stack([S.noise(root, 12, k) for k in (71, 72, 73)], 1) * 0.35
    dirs = o * 0.6 + d * 0.9 + clump + S.rng.normal(size=(count, 3)) * 0.1
    col = colour(t, S.noise(root, 9, 74) * 0.03) * np.clip(1 + 0.2 * S.rng.normal(size=count) + 0.15 * S.noise(root, 20, 75), 0.5, 1.6)[:, None]
    S.hairs(root, dirs, length * S.rng.uniform(0.7, 1.2, count) * np.interp(t, [0, 0.15, 1], [0.5, 1, 1]), np.full(count, thick), col, mat or S.hair_material(), bend=np.tile([0, 0, -0.2], (count, 1)))


def limbs(name, rear=''):
    a = ANIMALS[name]
    since = S.mark()
    fur = srgb(a.get('fur', a.get('skin')))
    under = srgb(a['under'])
    dark = {'fox': 0x3A1C14, 'fire_fox': 0x4A0A10, 'raccoon': 0x2A2C36, 'panda': 0x1E1E24, 'red_panda': 0x3A1410, 'cow': 0x3A2C2E, 'unicorn': 0xC9A8E8, 'penguin': 0xF29A1E, 'chicken': 0xF29A1E, 'owl': 0xC98A3A}.get(name)
    paw = srgb(dark) if dark else fur
    furry = 'fur' in a
    kind = TAILS.get(name)
    line = lambda *p, n=50: S.smooth_line(p, n)
    if kind == 'brush' or kind == 'fire':
        c = line((0.25, -0.35, -0.85), (0.95, -0.4, -0.86), (1.25, -0.42, -0.42), (1.3, -0.42, 0.05))
        r = np.interp(np.linspace(0, 1, 50), [0, 0.45, 0.8, 1], [0.1, 0.27, 0.2, 0.03])
        if kind == 'brush':
            tip = under
            furry_tube(c, r, lambda t, w: np.where((t + w > 0.72)[:, None], tip, fur), 0.2, 30000)
        else:
            ramp = np.stack([srgb(v) for v in (0xC81408, 0xFF5A10, 0xFFB020, 0xFFF0A0)])
            furry_tube(c, r, lambda t, w: np.stack([np.interp(t + w, [0, 0.4, 0.75, 1], ramp[:, i]) for i in range(3)], 1), 0.3, 30000, 0.008)
    elif kind == 'rings':
        c = line((0.25, -0.35, -0.85), (0.95, -0.4, -0.88), (1.3, -0.42, -0.45), (1.32, -0.42, 0.0))
        r = np.interp(np.linspace(0, 1, 50), [0, 0.45, 0.85, 1], [0.1, 0.22, 0.2, 0.06])
        ring = srgb(0x23252E) if name == 'raccoon' else srgb(0x8A2E14)
        furry_tube(c, r, lambda t, w: np.where((np.sin((t + w) * 34) > 0.1)[:, None], ring, fur), 0.16, 30000)
    elif kind in ('thin', 'tuft', 'curl'):
        end = ((1.02, -0.4, -0.2), (1.28, -0.4, 0.05)) if kind != 'curl' else ((1.3, -0.4, -0.35), (1.05, -0.4, 0.02), (0.98, -0.4, -0.25), (1.12, -0.4, -0.3))
        c = line((0.2, -0.35, -0.95), (0.85, -0.4, -1.05), (1.15, -0.4, -0.7), *end)
        r = np.full(50, 0.085)
        stripe = srgb(0x1E1418) if name == 'tiger' else srgb(0x3C3F4C) if name == 'cat' else None
        furry_tube(c, r, lambda t, w: fur[None] * np.ones((len(t), 1)) if stripe is None else np.where((np.sin((t + w) * 40) > 0.45)[:, None], stripe, fur), 0.07, 17000)
        if kind == 'tuft':
            furry_tube(c[-8:], np.linspace(0.05, 0.12, 8), lambda t, w: srgb(a['mane'])[None] * np.ones((len(t), 1)), 0.26, 8000)
    elif kind == 'roll':
        t = np.linspace(-0.5, 4.4, 50)
        q = 0.3 - t * 0.035
        c = np.stack([0.86 + np.cos(t) * q, np.full(50, -0.35), -0.5 + np.sin(t) * q], 1)
        furry_tube(c, np.interp(t, [-0.5, 1, 4.4], [0.1, 0.17, 0.08]), lambda t, w: np.where((t + w > 0.55)[:, None], under, fur), 0.14, 24000)
    elif kind == 'puff':
        furry_tube(line((0.5, -0.4, -0.86), (0.62, -0.42, -0.82), (0.7, -0.42, -0.78)), np.full(50, 0.12), lambda t, w: (under if name == 'bunny' else paw if name == 'panda' else fur)[None] * np.ones((len(t), 1)), 0.13, 9000)
    elif kind in ('lizard', 'paddle', 'fin'):
        m = S.material('tl', col=fur, rough=0.4, sss=0.1, coat=0.2, bump=('scales', 11, 0.5) if kind == 'lizard' else ('noise', 12, 0.1))
        c = line((0.2, -0.35, -0.9), (0.85, -0.4, -1.05), (1.25, -0.4, -0.75), (1.42, -0.4, -0.15))
        S.tube(c, np.interp(np.linspace(0, 1, 50), [0, 1], [0.3 if kind != 'paddle' else 0.22, 0.03]), m)
        d = S.material('sp', col=srgb({'dragon': 0x156050, 'crocodile': 0x33692A, 'axolotl': 0xF27A9C, 'shark': 0x4A6C96}[name]), rough=0.45, sss=0.2)
        if kind == 'lizard':
            for k in range(8):
                q = c[10 + k * 5]
                S.ball((q[0] - 0.12 + k * 0.004, q[1], q[2] + 0.17 - k * 0.012), (0.06, 0.05, 0.13), d, (0, -40, 0), 20, 0.95)
            if name == 'dragon':
                for s in (-1, 1):
                    root = np.array([s * 0.4, -0.5, -0.4])
                    ends = [np.array(e) * [s, 1, 1] for e in ((1.0, -0.6, 0.12), (1.42, -0.6, -0.02), (1.45, -0.6, -0.4), (1.1, -0.6, -0.62))]
                    sk = S.material('wing', col=srgb(0x1F8468), rough=0.5, sss=0.3, bump=('wrinkle', 6, 0.3))
                    for e in ends:
                        S.tube(line(root, (root + e) / 2 + [0, 0.03, 0.05], e, n=16), np.linspace(0.05, 0.015, 16), m)
                    for q in range(3):
                        S.mesh(np.stack([root, ends[q], (ends[q] + ends[q + 1]) / 2 * 0.86 + root * 0.14, ends[q + 1]]), [(0, 1, 2), (0, 2, 3)], sk, smooth=False)
        elif kind == 'fin':
            S.ball((1.42, -0.4, 0.1), (0.09, 0.05, 0.36), d, (0, 24, 0), 24, 0.8)
            S.ball((1.5, -0.4, -0.35), (0.09, 0.05, 0.28), d, (0, 130, 0), 24, 0.8)
        else:
            S.ball((1.12, -0.4, -0.7), (0.5, 0.03, 0.26), d, (0, -45, 0))
    elif kind == 'bare':
        S.tube(line((0.2, -0.35, -0.95), (0.85, -0.4, -1.1), (1.3, -0.4, -0.85), (1.15, -0.4, -0.4), (1.38, -0.4, -0.1)), np.linspace(0.06, 0.018, 50), S.material('bt', col=srgb(0xEFA0AC), rough=0.4, sss=0.3, bump=('noise', 20, 0.3)))
    elif kind == 'spring':
        t = np.linspace(0, 13, 90)
        S.tube(np.stack([0.5 + t * 0.03, -0.35 + np.cos(t) * 0.09, -0.75 + np.sin(t) * 0.1], 1), np.linspace(0.05, 0.02, 90), S.material('sp', col=fur, rough=0.4, sss=0.3))
    elif kind == 'rope':
        c = line((0.2, -0.35, -0.8), (0.75, -0.4, -0.75), (1.05, -0.4, -0.9), (1.12, -0.4, -1.0))
        S.tube(c, np.linspace(0.07, 0.035, 50), S.material('ro', col=fur, rough=0.6))
        furry_tube(c[-9:], np.linspace(0.035, 0.07, 9), lambda t, w: srgb(0x3A2A2C)[None] * np.ones((len(t), 1)), 0.2, 5000)
    elif kind == 'rainbow':
        c = line((0.25, -0.35, -0.85), (0.9, -0.4, -0.6), (1.2, -0.4, -0.78), (1.32, -0.4, -0.6))
        cols = np.stack([srgb(v) for v in a['forelock']])
        furry_tube(c, np.interp(np.linspace(0, 1, 50), [0, 0.5, 1], [0.08, 0.2, 0.05]), lambda t, w: cols[S.rng.integers(0, 4, len(t))], 0.32, 26000)
    elif kind == 'fan':
        for k in range(5):
            e = np.array([1.05 + 0.32 * np.cos(0.1 + k * 0.42), -0.45 - k * 0.02, -0.72 + 0.55 * np.sin(0.1 + k * 0.42)])
            furry_tube(line((0.35, -0.4, -0.8), (0.75, -0.42, -0.72 + k * 0.05), e), np.interp(np.linspace(0, 1, 50), [0, 0.6, 1], [0.05, 0.1, 0.05]), lambda t, w: fur[None] * np.ones((len(t), 1)) * (0.75 if k % 2 else 1), 0.1, 6000, 0.008)
    elif kind == 'arms':
        m = S.material('ar', col=fur, rough=0.28, sss=0.2, coat=0.5, bump=('noise', 14, 0.1))
        su = S.material('su', col=under, rough=0.35, coat=0.4)
        for s in (-1, 1):
            for k in range(3):
                c = line((s * 0.3, -0.1 + k * 0.1, -0.7), (s * (0.95 - k * 0.12), 0.0 + k * 0.1, -0.55 - k * 0.24), (s * (1.3 - k * 0.2), 0.05 + k * 0.1, -0.75 - k * 0.16), (s * (1.5 - k * 0.24), 0.05 + k * 0.1, -0.5 - k * 0.24))
                r = np.linspace(0.19, 0.035, 50)
                S.tube(c, r, m)
                for q in range(6, 48, 5):
                    S.ball(c[q] + [0, r[q] * 0.8, -r[q] * 0.45], (r[q] * 0.42, r[q] * 0.42, r[q] * 0.42), su, seg=16)
    S.place((0, 0, 0.02), (0.82, 0.82, 0.82), since, turn=not rear)
    if rear == 'tail':
        # from behind the tail lies over the clothes, so it needs a picture of its own
        around()
        return
    since = S.mark()
    smooth = S.material('paw', col=paw, rough=0.4 if not furry else 0.7, sss=0.12, coat=0.3 if a.get('wet') else 0, bump=None if furry else ('scales', 13, 0.4) if a.get('scales') else ('noise', 12, 0.12))
    skin = S.material('arm', col=fur, rough=0.4, sss=0.12, coat=0.3 if a.get('wet') else 0, bump=('scales', 13, 0.4) if a.get('scales') else ('noise', 12, 0.12))
    hoof = name in ('cow', 'unicorn', 'pig')
    bird = a.get('bird')
    leg = [M((0.2, 0.0, -0.86), (0.13, 0.14, 0.34), k=0.06)]
    arm = [M((0.44, 0.0, -0.16), (0.12, 0.12, 0.26), (0, -20, 0), k=0.06), M((0.57, 0.05, -0.46), (0.095, 0.1, 0.22), (14, -8, 0), k=0.06)]
    neck = [E((0, 0.0, 0.2), (0.24, 0.24, 0.26), k=0.05)]
    foot = [M((0.22, 0.12, -1.17), (0.135, 0.25, 0.09), k=0.05)] + [M((0.22 + k * 0.08, 0.32, -1.185), (0.055, 0.075, 0.06), k=0.03) for k in (-1, 0, 1)]
    hand = [M((0.605, 0.1, -0.68), (0.095, 0.11, 0.115), k=0.04)] + [M((0.6 + k * 0.055, 0.15 - abs(k) * 0.02, -0.79), (0.037, 0.045, 0.07), k=0.025) for k in (-1, 0, 1)] + [M((0.53, 0.19, -0.7), (0.035, 0.05, 0.06), k=0.025)]
    if hoof:
        foot, hand = [M((0.22, 0.1, -1.17), (0.13, 0.19, 0.1), k=0.04)], [M((0.605, 0.1, -0.7), (0.095, 0.11, 0.12), k=0.04)]
    if bird:
        foot = [M((0.22, 0.08, -1.18), (0.1, 0.15, 0.06), k=0.04)] + [M((0.22 + k * 0.1, 0.27, -1.2), (0.045, 0.14, 0.045), (0, 0, k * -16), k=0.04) for k in (-1, 0, 1)]
        arm, hand = [M((0.5, 0.0, -0.3), (0.09, 0.19, 0.44), (0, -14, 0), k=0.05)], None
    for part, c, bare in ((leg, fur if not bird else paw, bird), (arm, fur, False), (neck, fur, False), (foot, paw, bird), (hand, paw, False)):
        if not part:
            continue
        v, f = S.surface(part, 0.022, (-0.95, -0.5, -1.4), (0.95, 0.7, 0.6))
        if not furry or bare:
            S.mesh(v, f, smooth if part in (foot, hand) or bare else skin)
            continue
        S.mesh(v, f, S.material('pw', col=c * 0.5, rough=0.8))
        N = 16000 if part is not neck else 9000
        root = S.sprinkle(v, f, N)
        n = S.grad(part, root)
        S.hairs(root, n * 0.4 + [0, 0.05, -0.75] + S.rng.normal(size=(N, 3)) * 0.14, S.rng.uniform(0.035, 0.065, N) * (0.7 if part is hand else 1), np.full(N, 0.0036), c * S.rng.uniform(0.7, 1.3, (N, 1)), S.hair_material())
    if furry and not hoof and not bird:
        cl = S.material('claw', col=srgb(0x2A2020 if name != 'panda' else 0x6A6468), rough=0.3, coat=0.5)
        for s in (-1, 1):
            for k in (-1, 0, 1):
                S.ball((s * (0.22 + k * 0.08), 0.39, -1.2), (0.014, 0.035, 0.014), cl, seg=12)
    S.place(*S.BODY, since, turn=not rear)
    if rear:
        around()
