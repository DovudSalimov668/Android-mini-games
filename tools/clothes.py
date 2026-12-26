"""The 16 outfits for sculpt.py. Everything that has the player's colour is photographed dark and light."""
import numpy as np

import sculpt as S
from sculpt import E, srgb

NAMES = 'hoodie tshirt bomber tracksuit armour ninja space tuxedo puffer overalls hawaii cyber football pirate hero royal'.split()


def M(c, r, a=(0, 0, 0), **k):
    return E(c, r, a, mirror=True, **k)


# In these measures the figure is short and wide; sculpt.CLOTHES stretches it to its real size.
TORSO = [E((0, -0.02, -0.38), (0.5, 0.36, 0.26), k=0.16), E((0, 0.03, -0.66), (0.44, 0.36, 0.26), k=0.18), E((0, 0.0, -0.86), (0.43, 0.35, 0.15), k=0.14)]
SLEEVE = [M((0.56, 0.0, -0.52), (0.19, 0.2, 0.25), (0, -22, 0), k=0.1), M((0.74, 0.06, -0.78), (0.15, 0.17, 0.2), (12, -10, 0), k=0.09)]
SHORT = [M((0.54, 0.0, -0.48), (0.2, 0.21, 0.2), (0, -22, 0), k=0.1)]
LEGS = [M((0.25, 0.0, -1.1), (0.22, 0.25, 0.3), k=0.05), M((0.27, 0.02, -1.33), (0.19, 0.22, 0.12), k=0.06)]


def body(name, lamp='1', rear=''):
    since = S.mark()
    P = np.full(3, 0.82 if lamp == '1' else 0.0)
    white, black, gold = srgb(0xF2F1EC), srgb(0x1C1B24), srgb(0xE8B030)
    cloth = lambda rough=0.85, bump=('weave', 34, 0.35), **k: S.material('cloth', attr='col', rough=rough, sheen=0.35, bump=bump, **k)
    solid = lambda c, rough=0.4, **k: S.material('s', col=c, rough=rough, **k)

    def wear(parts, colour, mat=None, step=0.026, hi=0.9):
        v, f = S.surface(parts, step, (-1.25, -1.0, -1.55), (1.25, hi, 0.2))
        c = colour(v)
        # folds
        fold = 1 + 0.1 * S.noise(v * [1, 1, 1.7], 6, 3)[:, None]
        S.mesh(v, f, mat or cloth(), np.broadcast_to(c, v.shape) * fold)
        return v, f

    plain = lambda c: (lambda v: np.tile(c, (len(v), 1)))
    pick = lambda cond, a, b: np.where(np.asarray(cond)[:, None], a, b)
    on = lambda x, z, lift=0.0: np.array([x, S.front(TORSO + SLEEVE, [x], [z])[0] + lift, z])
    pants = lambda c, mat=None: wear(LEGS + [E((0, 0.0, -0.98), (0.455, 0.375, 0.17), k=0.1)], plain(c), mat)

    def seam(pts, r, m):
        p = S.smooth_line(pts, 30)
        p[:, 1] = S.front(TORSO + SLEEVE, p[:, 0], p[:, 2]) + r * 0.4
        S.tube(p, r, m)

    def cuffs(m, r=0.045, z=-0.93, x=0.79):
        for s in (-1, 1):
            t = np.linspace(0, 2 * np.pi, 30, endpoint=False)
            S.tube(np.stack([s * (x + np.cos(t) * 0.125), 0.1 + np.sin(t) * 0.14, z + np.cos(t) * 0.02], 1), r, m, close=True)

    def hem(m, z=-0.98, r=0.045, w=0.43, d=0.345):
        t = np.linspace(0, 2 * np.pi, 60, endpoint=False)
        S.tube(np.stack([np.cos(t) * w, np.sin(t) * d, np.full(60, z)], 1), r, m, close=True)

    def collar(m, r=0.055, z=-0.2, w=0.33):
        t = np.linspace(0, 2 * np.pi, 50, endpoint=False)
        S.tube(np.stack([np.cos(t) * w, np.sin(t) * 0.32, z - 0.05 * np.sin(t)], 1), r, m, close=True)

    def button(x, z, r, m):
        S.ball(on(x, z, 0.01), (r, r * 0.45, r), m, seg=20)

    knit = S.material('knit', col=P * 0.85, rough=0.9, sheen=0.3, bump=('weave', 60, 0.5))
    if name == 'hoodie':
        pants(srgb(0x2E3448))
        wear(TORSO + SLEEVE, plain(P))
        cuffs(knit)
        hem(knit)
        # the hood lies round the neck
        t = np.linspace(0, 2 * np.pi, 60, endpoint=False)
        S.tube(np.stack([np.cos(t) * 0.4, -0.08 + np.sin(t) * 0.36, -0.2 - 0.1 * np.sin(t)], 1), 0.13 - 0.03 * np.sin(t), S.material('hood', col=P, rough=0.85, sheen=0.35, bump=('weave', 34, 0.35)), close=True)
        w = solid(white, 0.6)
        for s in (-1, 1):
            p = S.smooth_line([on(s * 0.13, -0.34, 0.06), on(s * 0.14, -0.5, 0.05), on(s * 0.12, -0.64 - 0.05 * s, 0.05)], 14)
            S.tube(p, 0.02, w)
            S.ball(p[-1], (0.026, 0.026, 0.045), solid(srgb(0xB9BEC8), 0.25, metal=0.9), seg=14)
        seam([(-0.3, 0, -0.93), (-0.27, 0, -0.72), (0, 0, -0.69), (0.27, 0, -0.72), (0.3, 0, -0.93)], 0.018, knit)
    elif name == 'tshirt':
        pants(srgb(0x35507A))
        wear(TORSO + SHORT, plain(P))
        collar(knit, 0.045)
        a = np.linspace(0, 2 * np.pi, 11) + np.pi / 2
        r = np.where(np.arange(11) % 2 == 0, 0.23, 0.1)
        S.mesh(np.stack([*(on(np.cos(q) * w, -0.6 + np.sin(q) * w, 0.022) for q, w in zip(a, r)), on(0, -0.6, 0.026)]), [(i, i + 1, 11) for i in range(10)], solid(white, 0.6), smooth=False)
    elif name == 'bomber':
        pants(srgb(0x23242E))
        wear(TORSO + SLEEVE, lambda v: pick(np.abs(v[:, 0]) > 0.52, white * 0.92, P), cloth(0.45, ('noise', 16, 0.12)))
        rib = S.material('rib', col=black, rough=0.9, bump=('weave', 60, 0.5))
        cuffs(rib)
        hem(rib)
        collar(rib, 0.075)
        z = solid(srgb(0xC9CDD6), 0.2, metal=1)
        seam([(0, 0, -0.3), (0, 0, -0.6), (0, 0, -0.93)], 0.022, z)
        for k in range(16):
            S.ball(on(0, -0.33 - k * 0.038, 0.012), (0.03, 0.014, 0.008), z, seg=8)
        for s in (-1, 1):
            seam([(s * 0.24, 0, -0.7), (s * 0.33, 0, -0.84)], 0.016, rib)
    elif name == 'tracksuit':
        st = lambda v: np.abs(np.abs(v[:, 0]) - 0.7 + 0.1 * (v[:, 2] + 0.45)) < 0.035
        wear(LEGS + [E((0, 0, -0.98), (0.455, 0.375, 0.17), k=0.1)], lambda v: pick(np.abs(np.abs(v[:, 0]) - 0.5) < 0.03, white, P), cloth(0.5, ('noise', 14, 0.1)))
        wear(TORSO + SLEEVE, lambda v: pick(st(v) | (np.abs(np.abs(v[:, 0]) - 0.6 + 0.1 * (v[:, 2] + 0.45)) < 0.022), white, P), cloth(0.5, ('noise', 14, 0.1)))
        collar(S.material('k', col=P, rough=0.6), 0.09)
        seam([(0, 0, -0.3), (0, 0, -0.6), (0, 0, -0.93)], 0.02, solid(white, 0.4))
        cuffs(knit, 0.04)
        hem(knit, r=0.04)
    elif name == 'armour':
        steel = S.material('steel', col=srgb(0xB4BDCC), rough=0.22, metal=1, bump=('noise', 9, 0.12))
        edge = S.material('gold', col=gold, rough=0.2, metal=1)
        wear(LEGS, plain(srgb(0x8A94A8)), steel)
        S.mesh(*S.surface(TORSO, 0.03, (-1.2, -0.9, -1.5), (1.2, 0.9, 0.2)), steel)
        chain = S.material('chain', col=srgb(0x6A7284), rough=0.35, metal=1, bump=('scales', 30, 0.9))
        S.mesh(*S.surface(SLEEVE, 0.03, (-1.2, -0.9, -1.5), (1.2, 0.9, 0.2)), chain)
        for s in (-1, 1):
            for k in range(3):
                S.ball((s * (0.53 + k * 0.045), 0.0, -0.36 - k * 0.1), (0.2 - k * 0.012, 0.25, 0.11), steel, (0, s * 24, 0))
                t = np.linspace(-0.2, np.pi + 0.2, 24)
        hem(edge, -0.98, 0.03)
        collar(edge, 0.05)
        S.mesh(*S.surface([E((0, S.front(TORSO, [0], [-0.6])[0], -0.58), (0.19, 0.05, 0.22), k=0.03), E((0, S.front(TORSO, [0], [-0.8])[0], -0.76), (0.1, 0.05, 0.12), k=0.08)], 0.016, (-0.4, 0, -1), (0.4, 0.8, -0.2)), S.material('sh', col=P, rough=0.25, coat=1))
        for x, z in ((-0.36, -0.42), (0.36, -0.42), (-0.4, -0.8), (0.4, -0.8)):
            button(x, z, 0.03, edge)
    elif name == 'ninja':
        d = srgb(0x20212C)
        pants(d)
        wear(TORSO + SLEEVE, plain(d))
        sash = S.material('sash', col=P, rough=0.8, bump=('weave', 40, 0.4))
        t = np.linspace(0, 2 * np.pi, 60, endpoint=False)
        for k in range(3):
            S.tube(np.stack([np.cos(t) * 0.46, 0.02 + np.sin(t) * 0.37, -0.86 - k * 0.055 + 0.01 * np.sin(t * 3 + k)], 1), 0.045, sash, close=True)
        for s in (-1, 1):
            S.tube(S.smooth_line([on(0.3, -0.84, 0.06), on(0.36 + s * 0.04, -0.98, 0.1), (0.4 + s * 0.09, 0.5, -1.14)], 14), np.linspace(0.05, 0.065, 14), sash)
        S.ball(on(0.3, -0.84, 0.05), (0.075, 0.06, 0.07), sash)
        seam([(-0.34, 0, -0.26), (0, 0, -0.52), (0.26, 0, -0.76)], 0.035, solid(srgb(0x4A4C60), 0.8))
        seam([(0.34, 0, -0.26), (0.12, 0, -0.44), (0.02, 0, -0.52)], 0.035, solid(srgb(0x4A4C60), 0.8))
        cuffs(sash, 0.035)
        cuffs(sash, 0.035, -0.87, 0.78)
    elif name == 'space':
        w = srgb(0xEDEFF4)
        mat = cloth(0.4, ('noise', 13, 0.18), coat=0.2)
        wear(LEGS + [E((0, 0, -0.98), (0.44, 0.37, 0.16), k=0.1)], plain(w), mat)
        wear(TORSO + SLEEVE, plain(w), mat)
        g = solid(srgb(0x8A93A8), 0.3, metal=0.8)
        collar(g, 0.07, -0.18, 0.38)
        c = S.material('pc', col=P, rough=0.4, coat=0.4)
        cuffs(c, 0.055)
        hem(g, -0.9, 0.035)
        S.mesh(*S.surface([E((0, S.front(TORSO, [0], [-0.58])[0] + 0.02, -0.58), (0.27, 0.09, 0.17), k=0.02)], 0.02, (-0.5, 0, -1), (0.5, 0.9, -0.2)), solid(srgb(0x3A4256), 0.35, coat=0.5))
        for k, q in enumerate((0xFF4A4A, 0x4AE07A, 0x4AB4FF)):
            S.ball((-0.13 + k * 0.13, S.front(TORSO, [0], [-0.53])[0] + 0.1, -0.53), (0.036, 0.03, 0.036), S.material('led', col=srgb(q), rough=0.2, emit=(srgb(q), 1.2)), seg=16)
        S.ball((0, S.front(TORSO, [0], [-0.65])[0] + 0.095, -0.65), (0.14, 0.02, 0.03), c, seg=20)
        for s in (-1, 1):
            S.tube(S.smooth_line([on(s * 0.24, -0.62, 0.05), on(s * 0.4, -0.72, 0.1), on(s * 0.42, -0.5, 0.06)], 20), 0.03, g)
    elif name == 'tuxedo':
        pants(black)
        lap = lambda v: np.abs(v[:, 0]) < 0.24 + 0.32 * (v[:, 2] + 0.28)
        wear(TORSO + SLEEVE, lambda v: pick((v[:, 1] > 0.1) & (np.abs(v[:, 0]) < 0.21 + 0.3 * np.clip(v[:, 2] + 0.42, -0.6, 0.2)), white, black), cloth(0.55, ('weave', 60, 0.2)))
        silk = solid(srgb(0x34323F), 0.2, coat=0.5)
        for s in (-1, 1):
            seam([(s * 0.36, 0, -0.27), (s * 0.24, 0, -0.45), (s * 0.05, 0, -0.78)], 0.045, silk)
        b = S.material('bow', col=P, rough=0.35, sheen=0.4)
        f0 = on(0, -0.34, 0.06)
        for s in (-1, 1):
            S.ball(f0 + [s * 0.12, 0, 0], (0.12, 0.055, 0.085), b)
        S.ball(f0 + [0, 0.02, 0], (0.045, 0.05, 0.05), b)
        for k in range(2):
            button(0, -0.5 - k * 0.13, 0.024, solid(black, 0.2, coat=1))
        cuffs(solid(white, 0.5), 0.035)
        S.ball(on(0.34, -0.5, 0.02), (0.05, 0.03, 0.04), b)
    elif name == 'puffer':
        pants(srgb(0x2A2E3E))
        rings = [E((0, 0.01, -0.33 - k * 0.165), (0.53 + 0.02 * (k in (1, 2)), 0.42, 0.115), k=0.03) for k in range(4)]
        rings += [M((0.52 + 0.075 * k, 0.03 * k, -0.4 - 0.145 * k), (0.2, 0.21, 0.095), (0, 18, 0), k=0.03) for k in range(4)]
        wear(rings, plain(P), cloth(0.22, ('wrinkle', 10, 0.25), coat=0.5), 0.022)
        S.tube(np.stack([np.cos(t0 := np.linspace(0, 2 * np.pi, 50, endpoint=False)) * 0.36, np.sin(t0) * 0.33, -0.19 - 0.05 * np.sin(t0)], 1), 0.105, S.material('pu', col=P, rough=0.22, coat=0.5, bump=('wrinkle', 10, 0.25)), close=True)
        z = solid(srgb(0xD8DCE4), 0.2, metal=1)
        S.tube(np.stack([[0, S.front(rings, [0], [q])[0] + 0.01, q] for q in np.linspace(-0.28, -0.92, 30)]), 0.02, z)
        cuffs(solid(black, 0.8), 0.04)
    elif name == 'overalls':
        den = cloth(0.9, ('weave', 70, 0.45))
        wear(TORSO + SHORT, plain(white * 0.95))
        jean = P * 0.75 + srgb(0x24406E) * 0.35
        wear(LEGS + [E((0, 0.01, -0.86), (0.47, 0.38, 0.22), k=0.1)], plain(jean), den)
        bib = [E((0, S.front(TORSO, [0], [-0.6])[0] - 0.05, -0.58), (0.31, 0.09, 0.2), k=0.02)]
        S.mesh(*S.surface(bib, 0.02, (-0.6, 0, -1), (0.6, 0.9, -0.2)), S.material('d', col=jean, rough=0.9, bump=('weave', 70, 0.45)))
        st = S.material('st', col=jean * 0.85, rough=0.9, bump=('weave', 70, 0.45))
        thread = solid(srgb(0xF0B050), 0.6)
        for s in (-1, 1):
            seam([(s * 0.24, 0, -0.42), (s * 0.3, 0, -0.32), (s * 0.34, 0, -0.22)], 0.05, st)
            S.ball(on(s * 0.24, -0.45, 0.07), (0.045, 0.025, 0.045), S.material('b', col=gold, rough=0.2, metal=1), seg=20)
        q = [(x, S.front(bib, [x], [z])[0] + 0.012, z) for x, z in ((-0.15, -0.53), (-0.15, -0.67), (0, -0.71), (0.15, -0.67), (0.15, -0.53), (-0.15, -0.53))]
        S.tube(q, 0.011, thread)
    elif name == 'hawaii':
        pants(srgb(0xD8C49A))
        v, f = wear(TORSO + SHORT, plain(P), step=0.02)
        petals = [srgb(0xFFFFFF), srgb(0xFFE05A)]
        for x, z, r in ((-0.33, -0.45, 0.1), (0.3, -0.55, 0.11), (-0.18, -0.78, 0.1), (0.28, -0.88, 0.09), (-0.36, -0.7, 0.075), (0.12, -0.38, 0.07)):
            c = on(x, z, 0.012)
            for k in range(5):
                a = k * 1.2566 + x * 5
                S.ball(on(x + np.cos(a) * r * 0.6, z + np.sin(a) * r * 0.6, 0.008), (r * 0.42, 0.012, r * 0.42), solid(petals[0], 0.6), seg=16)
            S.ball(c + [0, 0.008, 0], (r * 0.28, 0.018, r * 0.28), solid(petals[1], 0.5), seg=14)
        leaf = solid(srgb(0x2F9A54), 0.6)
        for x, z, a in ((-0.12, -0.56, 30), (0.12, -0.72, -40), (0.3, -0.74, 20), (-0.3, -0.86, 60), (-0.36, -0.58, -30)):
            S.ball(on(x, z, 0.004), (0.09, 0.012, 0.032), leaf, (0, a, 0), 16)
        for s in (-1, 1):
            seam([(s * 0.36, 0, -0.24), (s * 0.18, 0, -0.34), (s * 0.03, 0, -0.44)], 0.05, S.material('co', col=P * 0.9, rough=0.8))
        for k in range(3):
            button(0, -0.52 - k * 0.15, 0.024, solid(srgb(0xFFF4DC), 0.3, coat=0.6))
    elif name == 'cyber':
        d = srgb(0x1C1E2A)
        mat = cloth(0.3, ('noise', 12, 0.1), coat=0.5)
        pants(d, mat)
        wear(TORSO + SLEEVE, plain(d), mat)
        glow_ = S.material('neon', col=P, rough=0.3, emit=(P, 1.6))
        for s in (-1, 1):
            seam([(s * 0.36, 0, -0.27), (s * 0.3, 0, -0.5), (s * 0.12, 0, -0.62), (s * 0.12, 0, -0.93)], 0.02, glow_)
            seam([(s * 0.46, 0, -0.5), (s * 0.42, 0, -0.7), (s * 0.44, 0, -0.9)], 0.014, glow_)
        S.ball(on(0, -0.46, 0.01), (0.085, 0.035, 0.085), glow_, seg=6)
        cuffs(glow_, 0.022)
        collar(solid(srgb(0x4A4E66), 0.25, metal=0.9), 0.06)
        plate = solid(srgb(0x3A3E54), 0.25, metal=0.8, coat=0.4)
        for s in (-1, 1):
            S.ball((s * 0.54, 0.0, -0.37), (0.2, 0.24, 0.1), plate, (0, s * 28, 0))
    elif name == 'football':
        pants(white * 0.95)
        wear(TORSO + SHORT, lambda v: pick(np.abs(v[:, 0]) > 0.52, white, P), cloth(0.6, ('scales', 46, 0.25)))
        collar(solid(white, 0.6), 0.045)
        w = solid(white, 0.55)
        # an 8 reads the same in a mirror
        t = np.linspace(0, 2 * np.pi, 40, endpoint=False)
        for z, r in ((-0.5, 0.085), (-0.7, 0.105)):
            S.tube(np.stack([on(np.cos(q) * r, z + np.sin(q) * r * 1.02, 0.014) for q in t]), 0.034, w, close=True)
    elif name == 'pirate':
        pants(srgb(0x3A2A24))
        wear(TORSO + SLEEVE, lambda v: pick((v[:, 1] > 0.05) & (np.abs(v[:, 0]) < 0.24), pick(np.sin(v[:, 2] * 38) > 0, white, srgb(0xB02A34)), P))
        g = S.material('g', col=gold, rough=0.2, metal=1)
        for s in (-1, 1):
            seam([(s * 0.3, 0, -0.26), (s * 0.26, 0, -0.6), (s * 0.28, 0, -0.94)], 0.028, g)
            for k in range(4):
                button(s * 0.35, -0.42 - k * 0.14, 0.032, g)
            S.ball((s * 0.54, 0.0, -0.33), (0.17, 0.21, 0.05), g, (0, s * 26, 0))
        cuffs(g, 0.04)
        hem(solid(srgb(0x4A2A1A), 0.5), -0.86, 0.06)
        S.mesh(*S.surface([E((0, 0.46, -0.86), (0.11, 0.06, 0.1), k=0.02), E((0, 0.52, -0.86), (0.065, 0.06, 0.055), k=0.02, cut=True)], 0.014, (-0.3, 0.2, -1.1), (0.3, 0.8, -0.6)), g)
    elif name == 'hero':
        wear(LEGS + [E((0, 0, -0.98), (0.46, 0.38, 0.17), k=0.1)], plain(P * 0.7), cloth(0.35, ('noise', 14, 0.08), coat=0.2))
        wear(TORSO + SLEEVE, plain(P), cloth(0.35, ('noise', 14, 0.08), coat=0.2))
        g = S.material('g', col=gold, rough=0.25, metal=0.7, coat=0.5)
        a = np.array([(0.2, -0.45), (0.0, -0.4), (-0.2, -0.45), (-0.16, -0.6), (0, -0.74), (0.16, -0.6)])
        S.mesh(np.stack([on(x, z, 0.03) for x, z in a] + [on(0, -0.55, 0.045)]), [(i, (i + 1) % 6, 6) for i in range(6)], g, smooth=False)
        S.tube([on(0.045, -0.46, 0.06), on(-0.04, -0.56, 0.06), on(0.04, -0.56, 0.06), on(-0.045, -0.67, 0.06)], 0.02, solid(srgb(0xD02A2A), 0.4))
        hem(g, -0.86, 0.045)
        S.ball((0, 0.47, -0.86), (0.09, 0.04, 0.075), g)
        cuffs(g, 0.05)
        cape(P)
        for s in (-1, 1):
            S.ball(on(s * 0.38, -0.29, 0.05), (0.06, 0.04, 0.06), g)
    else:
        v = srgb(0x7A1A2E)
        wear(LEGS + [E((0, 0, -0.98), (0.46, 0.38, 0.17), k=0.1)], plain(white * 0.9))
        wear(TORSO + SLEEVE, lambda p: pick((p[:, 1] > 0.05) & (np.abs(p[:, 0]) < 0.2), gold * 0.9 + 0.02, P), cloth(0.6, ('noise', 10, 0.12)))
        cape(P * 0.9)
        # ermine
        t = S.rng.uniform(0, 2 * np.pi, 26000)
        r = S.rng.uniform(0, 2 * np.pi, 26000)
        root = np.stack([np.cos(t) * (0.42 + 0.12 * np.cos(r)), np.sin(t) * (0.38 + 0.12 * np.cos(r)), -0.24 - 0.08 * np.sin(t) + 0.12 * np.sin(r)], 1)
        d = np.stack([np.cos(t) * np.cos(r), np.sin(t) * np.cos(r), np.sin(r) - 0.6], 1)
        spots = (np.sin(t * 13) > 0.86) & (np.cos(r) > 0.1)
        S.tube(np.stack([np.cos(q := np.linspace(0, 2 * np.pi, 50, endpoint=False)) * 0.42, np.sin(q) * 0.38, -0.24 - 0.08 * np.sin(q)], 1), 0.115, solid(white, 0.9), close=True)
        S.hairs(root, d, S.rng.uniform(0.05, 0.09, len(t)), np.full(len(t), 0.0055), np.where(spots[:, None], black, white), S.hair_material())
        g = S.material('g', col=gold, rough=0.2, metal=1)
        for k in range(3):
            button(0, -0.5 - k * 0.15, 0.036, S.material('ruby', col=srgb(0xE02048), rough=0.05, coat=1))
        for s in (-1, 1):
            seam([(s * 0.21, 0, -0.36), (s * 0.2, 0, -0.65), (s * 0.21, 0, -0.94)], 0.025, g)
        cuffs(solid(white, 0.9), 0.06)
        S.ball(on(0, -0.36, 0.08), (0.08, 0.05, 0.08), g)
    S.place(*S.CLOTHES, since, turn=not rear)
    if rear:
        from animals import around
        around()


def cape(col):
    m = S.material('cape', col=col, rough=0.6, sheen=0.4, bump=('noise', 6, 0.1))
    u, v = np.meshgrid(np.linspace(-1, 1, 60), np.linspace(0, 1, 40))
    x = u * (0.38 + 0.5 * v ** 0.8)
    f = -0.42 - 0.12 * v + 0.05 * np.cos(u * 14) * v + 0.25 * np.abs(u) * (1 - v)
    z = -0.24 - 0.98 * v + 0.05 * np.cos(u * 14) * v
    p = np.stack([x, f, z], -1).reshape(-1, 3)
    S.mesh(p, [(j * 60 + i, j * 60 + i + 1, (j + 1) * 60 + i + 1, (j + 1) * 60 + i) for j in range(39) for i in range(59)], m)
