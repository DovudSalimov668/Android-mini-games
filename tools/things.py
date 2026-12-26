"""The hats and extras for sculpt.py. The head itself is only a hole in the picture, so that brims pass behind it."""
import numpy as np

import sculpt as S
from sculpt import E, srgb

TAU = 2 * np.pi
Z = 0.84


def ghost(neck=False, animal=None):
    """The head, or neck and chest, as a hole in the picture."""
    m = S.material('g', col=(0, 0, 0))
    if animal:
        from animals import ANIMALS
        o = [S.mesh(*S.surface(ANIMALS[animal]['parts'], 0.05), m)]
    elif neck:
        from clothes import TORSO
        o = [S.mesh(*S.surface(TORSO, 0.04), m), S.ball((0, 0, -0.12), (0.3, 0.32, 0.3), m)]
    else:
        o = [S.ball((0, -0.02, 0.22), (0.76, 0.74, 0.73), m)]
    for q in o:
        q.is_holdout = True


def mat(c, rough=0.5, **k):
    return S.material('m', col=srgb(c) if isinstance(c, int) else np.asarray(c, float), rough=rough, **k)


def felt(c):
    return mat(c, 0.95, sheen=0.5, bump=('noise', 40, 0.25))


def knit(c):
    return mat(c, 0.9, sheen=0.4, bump=('weave', 30, 0.6))


def metal(c, rough=0.18):
    return mat(c, rough, metal=1)


def lathe(profile, m, c=(0, 0, 0), seg=96, squash=0.93, wave=None, tilt=(0, 0, 0), n=60):
    """Turns a profile (radius, height) round the upright axis."""
    p = S.smooth_line(profile, n) if n else np.asarray(profile, float)
    t = np.linspace(0, TAU, seg, endpoint=False)
    r, z = p[:, 0][:, None], p[:, 1][:, None]
    if wave:
        k, a, lift = wave
        r = r * (1 + a * np.cos(k * t))
        z = z + lift * np.cos(k * t) * p[:, 0][:, None]
    v = np.stack([np.broadcast_to(np.cos(t) * r, (len(p), seg)), np.broadcast_to(np.sin(t) * r * squash, (len(p), seg)), np.broadcast_to(z, (len(p), seg))], -1).reshape(-1, 3)
    if any(tilt):
        v = S.turn(v, tilt)
    f = [(j * seg + i, j * seg + (i + 1) % seg, (j + 1) * seg + (i + 1) % seg, (j + 1) * seg + i) for j in range(len(p) - 1) for i in range(seg)]
    return S.mesh(v + np.array(c, float), f, m)


def ring(r, w, z, m, squash=0.93, f=0.0, x=0.0, a=(0, 0, 0)):
    t = np.linspace(0, TAU, 80, endpoint=False)
    p = np.stack([np.cos(t) * r, np.sin(t) * r * squash, 0 * t], 1)
    if any(a):
        p = S.turn(p, a)
    return S.tube(p + [x, f, z], w, m, close=True)


def line(pts, r, m, n=40):
    p = S.smooth_line(pts, n)
    return S.tube(p, np.interp(np.linspace(0, 1, n), np.linspace(0, 1, len(r)), r) if hasattr(r, '__len__') else r, m)


def blob(parts, m, step=0.03, col=None):
    v, f = S.surface(parts, step, (-1.7, -1.5, -1.5), (1.7, 1.7, 2.3))
    return S.mesh(v, f, m, None if col is None else col(v))


def star(c, r, m, tilt=0, depth=0.03, points=5, inner=0.42):
    a = np.linspace(0, TAU, points * 2 + 1)[:-1] + np.pi / 2
    q = np.where(np.arange(points * 2) % 2 == 0, r, r * inner)
    v = np.stack([np.cos(a) * q, 0 * a, np.sin(a) * q], 1)
    v = np.concatenate([v, [[0, depth, 0], [0, -depth, 0]]])
    if tilt:
        v = S.turn(v, (tilt, 0, 0))
    n = points * 2
    S.mesh(v + np.array(c), [(i, (i + 1) % n, n) for i in range(n)] + [((i + 1) % n, i, n + 1) for i in range(n)], m, smooth=False)


def fluff(root, n, col, length=0.09, thick=0.0055, down=0.3):
    N = len(root)
    c = np.stack([S.noise(root, 16, k) for k in (81, 82, 83)], 1) * 0.4
    S.hairs(root, n + c + S.rng.normal(size=(N, 3)) * 0.12, length * S.rng.uniform(0.6, 1.2, N), np.full(N, thick), np.broadcast_to(col, (N, 3)) * S.rng.uniform(0.75, 1.2, (N, 1)), S.hair_material(), bend=np.tile([0, 0, -down], (N, 1)))


def fur(parts, col, count, length=0.09, thick=0.0055, step=0.035):
    v, f = S.surface(parts, step, (-1.7, -1.5, -1.5), (1.7, 1.7, 2.3))
    S.mesh(v, f, mat(np.asarray(col) * 0.6 if not isinstance(col, int) else srgb(col) * 0.6, 0.9))
    root = S.sprinkle(v, f, count)
    fluff(root, S.grad(parts, root), srgb(col) if isinstance(col, int) else col, length, thick)


def torus(r, w, z, squash=0.93, k=12):
    t = np.linspace(0, TAU, 14, endpoint=False)
    return [E((np.cos(q) * r, np.sin(q) * r * squash, z), (r * 0.27, r * 0.27, w), k=0.08) for q in t]


def hat(n, rear=''):
    since = S.mark()
    make_hat(int(n))
    S.place(*S.HEAD, since, turn=not rear)
    if rear:
        from animals import around
        around()


def make_hat(n):
    ghost()
    gold = metal(0xF2B632)
    if n in (1, 39):
        body = gold if n == 1 else metal(0xDDE8F8, 0.08)
        t = np.linspace(0, TAU, 160, endpoint=False)
        k = 6
        top = 0.34 + 0.2 * (1 - np.abs(((t * k / TAU + 0.5 + 0.0) % 1) * 2 - 1)) ** 0.8
        h = np.linspace(0, 1, 10)[:, None]
        r = 0.6 + 0.14 * h
        for o in (0, 0.035):
            v = np.stack([np.cos(t) * (r - o), np.sin(t) * (r - o) * 0.93, Z - 0.04 + h * top], -1).reshape(-1, 3)
            S.mesh(v, [(j * 160 + i, j * 160 + (i + 1) % 160, (j + 1) * 160 + (i + 1) % 160, (j + 1) * 160 + i) for j in range(9) for i in range(160)], body)
        ring(0.61, 0.045, Z - 0.02, body)
        ring(0.645, 0.02, Z + 0.1, body)
        gems = (0xE8203A, 0x2A7AF0, 0x28C060) if n == 1 else (0xBFE8FF, 0xF0FAFF, 0xBFE8FF)
        for i in range(12):
            a = i * TAU / 12 + np.pi / 2
            S.ball((np.cos(a) * 0.66, np.sin(a) * 0.615, Z + 0.17), (0.05, 0.05, 0.06), mat(gems[i % 3], 0.04, coat=1, emit=(srgb(gems[i % 3]), 0.25)), seg=10 if n == 39 else 20)
        for i in range(6):
            a = (i + 0.5) * TAU / 6 - 0 + 0
            a = i * TAU / 6 + (0 if True else 0)
            p = (np.cos(a + TAU / 12 * 0) * 0.745, np.sin(a) * 0.69, Z + 0.52)
            S.ball(p, (0.055, 0.055, 0.055), mat(0xFFF8F0, 0.15, coat=1) if n == 1 else mat(0xDFF4FF, 0.03, coat=1, emit=(srgb(0x9ADCFF), 0.6)), seg=20 if n == 1 else 8)
        lathe([(0.56, Z), (0.5, Z + 0.22), (0.2, Z + 0.36), (0.02, Z + 0.37)], mat(0xA01838 if n == 1 else 0x3A4AA8, 0.9, sheen=0.8, bump=('noise', 12, 0.2)))
    elif n == 2:
        m = felt(0x2C2438)
        lathe([(0.48, Z), (0.46, Z + 0.3), (0.5, Z + 0.72), (0.49, Z + 0.78), (0.3, Z + 0.8), (0.01, Z + 0.8)], m)
        lathe([(0.45, Z + 0.02), (0.7, Z - 0.02), (0.84, Z + 0.06), (0.88, Z + 0.1), (0.84, Z + 0.03), (0.6, Z - 0.05), (0.45, Z - 0.01)], m)
        lathe([(0.49, Z + 0.04), (0.485, Z + 0.12), (0.48, Z + 0.2)], mat(0xD02A48, 0.35, sheen=0.4))
    elif n == 3:
        t = np.linspace(0, 1, 40)
        v0 = lathe([(0.5 * (1 - q) + 0.012, Z - 0.02 + q * 1.0) for q in t], mat(0x8A3FE0, 0.35, coat=0.6), n=0)
        for k, c in enumerate((0xFFD23F, 0x4FE8C0, 0xFF5A8A)):
            q = 0.16 + k * 0.24
            u = np.linspace(0, TAU, 90)
            rr = 0.5 * (1 - q - 0.1 * u / TAU * 0) + 0.018
            S.tube(np.stack([np.cos(u) * rr, np.sin(u) * rr * 0.93, Z - 0.02 + q + 0.03 * np.sin(u * 5)], 1), 0.024, mat(c, 0.3, coat=0.6), close=False)
        N = 5000
        d = S.rng.normal(size=(N, 3))
        d /= np.linalg.norm(d, axis=1, keepdims=True)
        S.hairs(np.tile([0, 0, Z + 0.98], (N, 1)), d, S.rng.uniform(0.13, 0.2, N), np.full(N, 0.007), np.tile(srgb(0xFFDC3A), (N, 1)), S.hair_material(0.2))
        ring(0.5, 0.03, Z - 0.02, mat(0xFFFFFF, 0.4))
    elif n == 4:
        cs = [srgb(c) for c in (0xE83A44, 0xF6C22A, 0x2FB45A, 0x2F7AE8)]
        v, f = S.surface([E((0, 0, Z - 0.02), (0.63, 0.6, 0.36))], 0.02)
        keep = [q for q in f if v[q[0], 2] > Z - 0.04]
        a = ((np.arctan2(v[:, 1], v[:, 0]) + 0.4) / TAU * 8).astype(int) % 4
        S.mesh(v, keep, S.material('q', attr='col', rough=0.7, sheen=0.4, bump=('weave', 34, 0.3)), np.stack(cs)[a])
        blob([E((0, 0.72, Z - 0.02), (0.4, 0.3, 0.035), (8, 0, 0))], mat(0x2F7AE8, 0.6), 0.02)
        S.tube([(0, 0, Z + 0.3), (0, 0, Z + 0.55)], 0.03, metal(0xC8CED8))
        S.ball((0, 0, Z + 0.34), (0.06, 0.06, 0.05), mat(0xE83A44, 0.4))
    elif n == 5:
        m = mat(0xFAFAFC, 0.85, sheen=0.4, bump=('noise', 8, 0.2))
        lathe([(0.56, Z - 0.05), (0.56, Z + 0.1), (0.57, Z + 0.3)], m)
        t = np.linspace(0, TAU, 8, endpoint=False)
        blob([E((np.cos(q) * 0.44, np.sin(q) * 0.4, Z + 0.5), (0.31, 0.3, 0.27), k=0.05) for q in t] + [E((0, 0, Z + 0.66), (0.42, 0.4, 0.25), k=0.08)], m, 0.025)
        for i in range(24):
            q = i * TAU / 24
            S.tube([(np.cos(q) * 0.565, np.sin(q) * 0.525, Z - 0.03), (np.cos(q) * 0.572, np.sin(q) * 0.532, Z + 0.3)], 0.012, m)
    elif n == 6:
        s = metal(0xB4BECE, 0.24)
        b = metal(0xC08A3A, 0.25)
        lathe([(0.64, Z - 0.06), (0.62, Z + 0.12), (0.46, Z + 0.34), (0.2, Z + 0.46), (0.01, Z + 0.48)], s)
        ring(0.65, 0.055, Z - 0.02, b)
        S.tube(S.smooth_line([(0, 0.62, Z), (0, 0.46, Z + 0.3), (0, 0, Z + 0.49), (0, -0.46, Z + 0.3)], 40), 0.045, b)
        S.tube(S.smooth_line([(-0.63, 0, Z), (-0.46, 0, Z + 0.3), (0, 0, Z + 0.49), (0.46, 0, Z + 0.3), (0.63, 0, Z)], 40), 0.04, b)
        for i in range(12):
            a = i * TAU / 12
            S.ball((np.cos(a) * 0.68, np.sin(a) * 0.63, Z - 0.02), (0.03, 0.03, 0.03), metal(0xF2D27A), seg=14)
        for q in (-1, 1):
            line([(q * 0.6, 0, Z + 0.12), (q * 0.95, 0.02, Z + 0.18), (q * 1.08, 0.05, Z + 0.46), (q * 1.0, 0.08, Z + 0.72)], [0.15, 0.13, 0.08, 0.012], mat(0xF0E4C8, 0.3, coat=0.4, bump=('noise', 9, 0.3)))
            ring(0.15, 0.03, Z + 0.13, b, x=q * 0.64, a=(0, 80, 0))
    elif n == 7:
        m = mat(0xA8652E, 0.7, sheen=0.3, bump=('noise', 24, 0.3))
        lathe([(0.5, Z), (0.47, Z + 0.3), (0.42, Z + 0.5), (0.25, Z + 0.52), (0.01, Z + 0.44)], m, wave=(2, 0.05, 0.1))
        t = np.linspace(0, TAU, 120, endpoint=False)
        g = np.linspace(0.42, 1.08, 14)[:, None]
        up = 0.3 * np.clip(np.abs(np.cos(t)), 0, 1) ** 2 * ((g - 0.42) / 0.66) ** 2
        for o in (0, -0.03):
            v = np.stack([np.cos(t) * g * (1 - 0.12 * up), np.sin(t) * g * 0.86, Z - 0.01 + up + o - 0.05 * ((g - 0.42) / 0.66) * np.abs(np.sin(t))], -1).reshape(-1, 3)
            S.mesh(v, [(j * 120 + i, j * 120 + (i + 1) % 120, (j + 1) * 120 + (i + 1) % 120, (j + 1) * 120 + i) for j in range(13) for i in range(120)], m)
        lathe([(0.505, Z + 0.03), (0.5, Z + 0.1), (0.49, Z + 0.17)], mat(0x5A2A18, 0.4, coat=0.3))
        star((0, 0.5, Z + 0.1), 0.1, gold)
    elif n == 8:
        p = mat(0xFF7ABF, 0.5, sss=0.3, bump=('noise', 9, 0.25))
        c = np.array([0.42, 0.5, Z + 0.02])
        for ringk, (cnt, r, w) in enumerate(((8, 0.2, 0.13), (6, 0.12, 0.09))):
            for i in range(cnt):
                a = i * TAU / cnt + ringk * 0.3
                S.ball(c + [np.cos(a) * r, 0.03 + ringk * 0.04, np.sin(a) * r], (w, 0.04, w * 0.72), p if ringk == 0 else mat(0xFFA6D6, 0.5, sss=0.3), (0, -np.degrees(a), 0), 24)
        S.ball(c + [0, 0.1, 0], (0.075, 0.06, 0.075), mat(0xFFC82A, 0.7, bump=('scales', 50, 0.8)))
        g = mat(0x3AA04A, 0.5, sss=0.2, bump=('wrinkle', 12, 0.3))
        for s in (-1, 1):
            S.ball(c + [s * 0.27, -0.04, -0.12], (0.19, 0.03, 0.08), g, (0, s * 30, 0), 24)
    elif n == 9:
        leather = mat(0x3E2A20, 0.7, bump=('noise', 20, 0.4))
        blob([E((0, 0, Z + 0.2), (0.6, 0.55, 0.4))], leather)
        band = torus(0.66, 0.2, Z + 0.06)
        fur(band, 0xA87A50, 34000, 0.1)
        fur([E((0, 0.6, Z + 0.24), (0.44, 0.13, 0.22))], 0xA87A50, 11000, 0.09)
        for s in (-1, 1):
            fur([E((s * 0.9, 0.05, 0.22), (0.17, 0.3, 0.52), (0, s * -4, 0))], 0xA87A50, 12000, 0.1)
        star((0, 0.8, Z + 0.24), 0.12, mat(0xD81E2C, 0.15, coat=1))
        ring(0.02, 0.02, Z + 0.24, gold, f=0.83, a=(90, 0, 0))
    elif n == 10:
        m = felt(0xD0202E)
        c = S.smooth_line([(0, 0, Z - 0.02), (0.0, 0.0, Z + 0.4), (0.3, 0.05, Z + 0.78), (0.78, 0.1, Z + 0.66), (0.98, 0.14, Z + 0.3)], 60)
        S.tube(c, np.interp(np.linspace(0, 1, 60), [0, 0.35, 0.7, 1], [0.62, 0.46, 0.22, 0.05]), m)
        fur(torus(0.62, 0.13, Z), 0xFFFFFF, 26000, 0.07)
        fur([E((1.0, 0.15, Z + 0.2), (0.15, 0.15, 0.15))], 0xFFFFFF, 7000, 0.08)
    elif n == 11:
        m = mat(0x17203C, 0.8, sheen=0.5, bump=('weave', 44, 0.4))
        t = np.linspace(0, TAU, 128, endpoint=False)
        z = np.linspace(0, 1, 24)[:, None]
        sq = 1 + 0.07 * np.cos(4 * t + np.pi)
        r = np.where(z < 0.6, 0.62 - 0.06 * z, 0.584 * np.sqrt(np.clip(1 - ((z - 0.6) / 0.42) ** 2, 0, 1))) * sq
        S.mesh(np.stack([np.cos(t) * r, np.sin(t) * r * 0.95, Z - 0.05 + 0.52 * z + 0 * r], -1).reshape(-1, 3), [(j * 128 + i, j * 128 + (i + 1) % 128, (j + 1) * 128 + (i + 1) % 128, (j + 1) * 128 + i) for j in range(23) for i in range(128)], m)
        silk = mat(0xF6F2E6, 0.35, sheen=0.5)
        red = mat(0xE8385A, 0.4)
        for i in range(8):
            a = i * TAU / 8 + np.pi / 2
            q = 0.625 * (1 + 0.07 * np.cos(4 * a + np.pi))
            p = np.array([np.cos(a) * q, np.sin(a) * q * 0.95, Z + 0.12])
            side = np.array([-np.sin(a), np.cos(a), 0])
            S.tube(S.smooth_line([p - side * 0.1 + [0, 0, -0.08], p - side * 0.08 + [0, 0, 0.04], p + [0, 0, 0.1], p + side * 0.09 + [0, 0, 0.0], p + side * 0.02 + [0, 0, -0.05]], 30), 0.017, silk)
            S.ball(p + [0, 0, 0.0], (0.032, 0.032, 0.032), red, seg=14)
        for i in range(44):
            a = i * TAU / 44
            q = 0.63 * (1 + 0.07 * np.cos(4 * a + np.pi))
            S.ball((np.cos(a) * q, np.sin(a) * q * 0.95, Z - 0.03), (0.024, 0.024, 0.03), gold if i % 2 else mat(0x3AD0B0, 0.2, coat=0.6), seg=12)
    elif n == 12:
        m = felt(0x2A2234)
        lathe([(0.52, Z), (0.46, Z + 0.3), (0.26, Z + 0.44), (0.01, Z + 0.46)], m)
        x = np.linspace(-1, 1, 70)
        for ff, s in ((0.5, 1), (-0.3, -1)):
            h = np.linspace(0, 1, 16)[:, None]
            top = 0.16 + 0.62 * np.exp(-(x / 0.5) ** 2) + 0.06 * np.abs(x)
            v = np.stack([x * (0.98 + 0.12 * h), ff * np.sqrt(np.clip(1.02 - x * x, 0, 1)) + s * 0.08 * h, Z - 0.04 - 0.02 * np.abs(x) + h * top], -1).reshape(-1, 3)
            S.mesh(v, [(j * 70 + i, j * 70 + i + 1, (j + 1) * 70 + i + 1, (j + 1) * 70 + i) for j in range(15) for i in range(69)], m)
            S.tube(v.reshape(16, 70, 3)[-1], 0.026, gold)
        b = mat(0xF4EEDC, 0.45, sss=0.1)
        S.ball((0, 0.62, Z + 0.34), (0.13, 0.05, 0.12), b)
        S.ball((0, 0.63, Z + 0.23), (0.07, 0.045, 0.06), b)
        d = mat(0x14101C, 0.7)
        for s in (-1, 1):
            S.ball((s * 0.05, 0.67, Z + 0.33), (0.034, 0.02, 0.038), d, seg=16)
            S.tube([(s * -0.17, 0.6, Z + 0.1), (s * 0.17, 0.62, Z + 0.2)], 0.025, b)
        for k in range(5):
            line([(0.5, 0.3, Z + 0.3), (0.72 + k * 0.03, 0.28, Z + 0.66 - k * 0.02), (0.98 + k * 0.04, 0.2, Z + 0.62 - k * 0.1)], [0.03, 0.045, 0.01], mat(0xE83048, 0.6, sheen=0.5))
    elif n == 13:
        m = felt(0x3A3FB8)
        lathe([(0.46, Z), (0.7, Z - 0.02), (0.95, Z + 0.03), (0.98, Z + 0.0), (0.7, Z - 0.05), (0.46, Z - 0.03)], m, wave=(3, 0, 0.03))
        c = S.smooth_line([(0, 0, Z - 0.03), (0.0, 0, Z + 0.45), (0.12, 0.02, Z + 0.85), (0.36, 0.06, Z + 1.05), (0.56, 0.1, Z + 0.96)], 60)
        S.tube(c, np.interp(np.linspace(0, 1, 60), [0, 0.4, 0.8, 1], [0.5, 0.3, 0.12, 0.02]) * (1 + 0.03 * np.sin(np.arange(60) * 0.9)), m)
        lathe([(0.51, Z + 0.02), (0.49, Z + 0.09), (0.46, Z + 0.15)], mat(0x7A3A18, 0.4, coat=0.3))
        S.mesh(*S.surface([E((0, 0.49, Z + 0.09), (0.09, 0.04, 0.08), k=0.02), E((0, 0.53, Z + 0.09), (0.05, 0.05, 0.042), k=0.02, cut=True)], 0.012, (-0.3, 0.2, Z - 0.2), (0.3, 0.8, Z + 0.3)), gold)
        for p, r in (((-0.18, 0.4, Z + 0.32), 0.085), ((0.17, 0.32, Z + 0.5), 0.07), ((0.03, 0.26, Z + 0.72), 0.055), ((0.6, 0.72, Z + 0.03), 0.08), ((-0.62, 0.68, Z + 0.0), 0.07)):
            star(p, r, mat(0xFFE05A, 0.2, emit=(srgb(0xFFD23A), 0.5)))
    elif n == 14:
        straw = mat(0xE8C070, 0.75, bump=('weave', 40, 0.7))
        lathe([(0.46, Z), (0.44, Z + 0.26), (0.3, Z + 0.52), (0.1, Z + 0.6), (0.01, Z + 0.6)], straw)
        lathe([(0.42, Z), (0.85, Z - 0.04), (1.25, Z + 0.06), (1.42, Z + 0.24), (1.4, Z + 0.27), (1.24, Z + 0.09), (0.85, Z - 0.0), (0.42, Z + 0.03)], straw, squash=0.8)
        for r, z, c in ((0.98, 0.012, 0xD83A2E), (1.14, 0.045, 0x2F9A54), (1.38, 0.225, 0xD83A2E)):
            t = np.linspace(0, TAU, 160, endpoint=False)
            S.tube(np.stack([np.cos(t) * (r + 0.025 * np.sin(t * 24)), np.sin(t) * (r + 0.025 * np.sin(t * 24)) * 0.8, 0 * t + Z + z + 0.02], 1), 0.022, mat(c, 0.7), close=True)
        lathe([(0.475, Z + 0.04), (0.47, Z + 0.1), (0.46, Z + 0.17)], knit(0xD83A2E))
        for i in range(22):
            a = i * TAU / 22
            S.ball((np.cos(a) * 1.41, np.sin(a) * 1.41 * 0.8, Z + 0.2), (0.045, 0.045, 0.045), felt(0xF6D23A if i % 2 else 0x2F9A54), seg=14)
    elif n == 15:
        m = felt(0x26243A)
        lathe([(0.58, Z - 0.05), (0.57, Z + 0.1), (0.5, Z + 0.26)], m)
        v = np.array([(np.cos(a) * 0.98, np.sin(a) * 0.62, z) for z in (Z + 0.26, Z + 0.32) for a in (0, np.pi / 2, np.pi, 3 * np.pi / 2)])
        S.mesh(v, [(0, 1, 2, 3), (4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7)], m, smooth=False)
        S.ball((0, 0, Z + 0.33), (0.05, 0.05, 0.035), gold)
        y = mat(0xF2C22E, 0.5, sheen=0.5)
        line([(0, 0, Z + 0.34), (0.4, 0.2, Z + 0.345), (0.72, 0.24, Z + 0.33), (0.78, 0.27, Z + 0.12), (0.78, 0.28, Z - 0.02)], 0.02, y)
        S.ball((0.78, 0.28, Z - 0.04), (0.045, 0.045, 0.045), y)
        N = 2500
        S.hairs(np.tile([0.78, 0.28, Z - 0.05], (N, 1)) + S.rng.normal(size=(N, 3)) * 0.013, np.tile([0, 0, -1.0], (N, 1)) + S.rng.normal(size=(N, 3)) * [0.16, 0.16, 0.05], S.rng.uniform(0.2, 0.26, N), np.full(N, 0.006), np.tile(srgb(0xF2C22E), (N, 1)), S.hair_material(0.25), bend=np.zeros((N, 3)))
    elif n == 16:
        ring(0.5, 0.06, Z + 0.52, mat(0xFFE27A, 0.15, emit=(srgb(0xFFD45A), 1.4)), 0.8, a=(12, 0, 0))
        ring(0.5, 0.028, Z + 0.52, mat(0xFFFFFF, 0.15, emit=(srgb(0xFFF6D0), 2.2)), 0.8, f=0.03, a=(12, 0, 0))
    elif n == 17:
        m = mat(0xF6B81E, 0.22, coat=0.8)
        lathe([(0.66, Z - 0.04), (0.65, Z + 0.1), (0.52, Z + 0.36), (0.26, Z + 0.5), (0.01, Z + 0.52)], m)
        for x in (-0.17, 0, 0.17):
            S.tube(S.smooth_line([(x, 0.62 - abs(x) * 0.2, Z + 0.06), (x, 0.42, Z + 0.4 - abs(x) * 0.2), (x, 0, Z + 0.53 - abs(x) * 0.15), (x, -0.42, Z + 0.36)], 40), 0.05, m)
        blob([E((0, 0.4, Z - 0.05), (0.66, 0.52, 0.035), (6, 0, 0))], m, 0.022)
        ring(0.665, 0.025, Z - 0.04, m)
        S.ball((0, 0.7, Z + 0.17), (0.13, 0.06, 0.1), mat(0x3A4252, 0.3, metal=0.6))
        S.ball((0, 0.76, Z + 0.17), (0.085, 0.03, 0.07), mat(0xFFFBE0, 0.1, emit=(srgb(0xFFF6C0), 1.6)))
    elif n == 18:
        w = mat(0xD99A4A, 0.7, bump=('weave', 18, 1.0))
        lathe([(0.5, Z - 0.05), (0.52, Z + 0.1), (0.56, Z + 0.12), (0.55, Z + 0.18), (0.4, Z + 0.18)], w)
        for p, r, c in (((-0.2, 0.05, Z + 0.36), 0.32, 0xFF9EBE), ((0.22, 0.08, Z + 0.36), 0.31, 0xFFF3D6), ((0.0, 0.0, Z + 0.72), 0.31, 0x7A4A2C)):
            blob([E(p, (r, r, r * 0.94)), E((p[0], p[1], p[2] - r * 0.62), (r * 1.08, r * 1.08, r * 0.22), k=0.05)], mat(c, 0.45, sss=0.25, coat=0.25, bump=('noise', 11, 0.6)), 0.022)
        S.ball((0.02, 0.04, Z + 1.08), (0.09, 0.09, 0.09), mat(0xD0102A, 0.08, coat=1, sss=0.2))
        line([(0.03, 0.04, Z + 1.14), (0.08, 0.05, Z + 1.24), (0.16, 0.05, Z + 1.29)], 0.012, mat(0x4A7A2A, 0.5))
        for i in range(40):
            a, h = S.rng.uniform(0, np.pi), S.rng.uniform(0.15, 1.2)
            q = 0.315
            S.ball((np.cos(a) * np.sin(h) * q, np.sin(a) * np.sin(h) * q, Z + 0.72 + np.cos(h) * q * 0.94), (0.012, 0.012, 0.032), mat([0xFF4A6A, 0x4AD0FF, 0xFFE04A, 0x6AE06A][i % 4], 0.3), tuple(S.rng.uniform(0, 180, 3)), 8)
    elif n == 19:
        m = mat(0xE8A02A, 0.4, coat=0.2, bump=('noise', 20, 0.2))
        r = lambda q: 0.47 * np.sqrt(np.clip(1 - (2 * q - 0.92) ** 2 * 0.8, 0.05, 1))
        blob([E((0, 0, Z + 0.3), (0.46, 0.44, 0.44))], mat(0xB06A18, 0.6))
        for j in range(9):
            q = j / 8
            z = Z - 0.06 + q * 0.74
            rr = 0.47 * np.sqrt(np.clip(1 - ((z - Z - 0.3) / 0.46) ** 2, 0.02, 1))
            for i in range(15):
                a = (i + (j % 2) / 2) * TAU / 15
                S.ball((np.cos(a) * rr, np.sin(a) * rr * 0.95, z), (0.09, 0.09, 0.06), m, seg=12)
                S.ball((np.cos(a) * (rr + 0.085), np.sin(a) * (rr + 0.085) * 0.95, z + 0.01), (0.013, 0.013, 0.035), mat(0x6A4A12, 0.6), seg=6)
        g = mat(0x3A9A3E, 0.45, sss=0.15, bump=('wrinkle', 9, 0.3))
        for k in range(3):
            for i in range(9 - k * 2):
                a = i * TAU / (9 - k * 2) + k
                o = 0.42 - k * 0.12
                line([(np.cos(a) * 0.1, np.sin(a) * 0.1, Z + 0.68), (np.cos(a) * o * 0.6, np.sin(a) * o * 0.6, Z + 0.95 + k * 0.1), (np.cos(a) * o, np.sin(a) * o, Z + 1.1 + k * 0.14)], [0.055, 0.05, 0.004], g, 16)
    elif n == 20:
        import bpy
        w = mat(0xEDF0F6, 0.3, coat=0.5)
        ring(0.8, 0.12, -0.42, w, 0.9)
        ring(0.8, 0.035, -0.31, mat(0xE8963A, 0.3, metal=0.6), 0.9)
        g = bpy.data.materials.new('glass')
        g.use_nodes = True
        t = g.node_tree
        t.nodes.remove(t.nodes['Principled BSDF'])
        a, b = t.nodes.new('ShaderNodeBsdfTransparent'), t.nodes.new('ShaderNodeBsdfGlossy')
        b.inputs['Roughness'].default_value = 0.02
        fr = t.nodes.new('ShaderNodeLayerWeight')
        fr.inputs[0].default_value = 0.32
        mx = t.nodes.new('ShaderNodeMixShader')
        t.links.new(fr.outputs['Facing'], mx.inputs[0])
        t.links.new(a.outputs[0], mx.inputs[1])
        t.links.new(b.outputs[0], mx.inputs[2])
        t.links.new(mx.outputs[0], t.nodes['Material Output'].inputs['Surface'])
        S.ball((0, 0.05, 0.36), (1.26, 1.2, 1.14), g, seg=96)
        glint = mat(0xFFFFFF, 0.1, emit=((1, 1, 1), 1.4))
        line([(-0.98, 0.72, 0.62), (-0.82, 0.8, 0.9), (-0.56, 0.86, 1.14)], [0.012, 0.045, 0.012], glint)
        S.ball((-1.02, 0.72, 0.38), (0.035, 0.02, 0.06), glint)
        for s in (-1, 1):
            S.ball((s * 1.2, 0.0, 0.2), (0.1, 0.2, 0.2), w)
        S.tube([(1.2, 0, 0.36), (1.26, 0, 0.92)], 0.018, metal(0xC8CED8))
        S.ball((1.26, 0, 0.95), (0.05, 0.05, 0.05), mat(0xFF3A3A, 0.2, emit=(srgb(0xFF3030), 1.5)))
    elif n == 21:
        k = mat(0x7A1420, 0.28, coat=0.7)
        lathe([(0.63, Z - 0.02), (0.6, Z + 0.16), (0.44, Z + 0.36), (0.2, Z + 0.46), (0.01, Z + 0.47)], k)
        for i in range(12):
            a = i * TAU / 12
            S.tube(S.smooth_line([(np.cos(a) * 0.635, np.sin(a) * 0.59, Z), (np.cos(a) * 0.47, np.sin(a) * 0.44, Z + 0.34), (np.cos(a) * 0.08, np.sin(a) * 0.08, Z + 0.475)], 20), 0.013, gold)
        for j in range(3):
            lathe([(0.64 + j * 0.13, Z - 0.02 - j * 0.12), (0.72 + j * 0.13, Z - 0.1 - j * 0.12), (0.78 + j * 0.12, Z - 0.17 - j * 0.12)], mat(0x2A1A24 if j % 2 else 0x7A1420, 0.3, coat=0.6), seg=96)
            ring(0.785 + j * 0.12, 0.016, Z - 0.17 - j * 0.12, gold)
        for s in (-1, 1):
            line([(s * 0.06, 0.66, Z + 0.12), (s * 0.4, 0.66, Z + 0.34), (s * 0.56, 0.6, Z + 0.72), (s * 0.44, 0.56, Z + 1.0)], [0.06, 0.075, 0.05, 0.008], gold)
        S.ball((0, 0.68, Z + 0.14), (0.13, 0.05, 0.13), gold)
        S.ball((0, 0.73, Z + 0.14), (0.055, 0.02, 0.055), k)
    elif n == 22:
        m = mat(0xD8283A, 0.75, sheen=0.4, bump=('weave', 50, 0.3))
        v, f = S.surface([E((0, 0, Z - 0.03), (0.66, 0.62, 0.44))], 0.02)
        S.mesh(v, [q for q in f if v[q[0], 2] > Z - 0.06], S.material('q', attr='col', rough=0.75, sheen=0.4, bump=('weave', 50, 0.3)), np.where((v[:, 1:2] > 0.12), srgb(0xF6F4F0), srgb(0x24242E)))
        blob([E((0, 0.78, Z - 0.04), (0.5, 0.42, 0.045), (10, 0, 0))], m, 0.02)
        S.ball((0, 0, Z + 0.41), (0.055, 0.055, 0.035), m)
        star((0, 0.62, Z + 0.17), 0.15, m, -20, 0.04)
        for a in (0.5, 1.2, 1.95, 2.64, 3.8, 5.6):
            S.tube(S.smooth_line([(np.cos(a) * 0.665, np.sin(a) * 0.625, Z), (np.cos(a) * 0.5, np.sin(a) * 0.47, Z + 0.27), (np.cos(a) * 0.05, np.sin(a) * 0.05, Z + 0.415)], 24), 0.009, mat(0xB8B8C0, 0.7))
    elif n == 23:
        t = np.linspace(0, TAU, 240, endpoint=False)
        z = np.linspace(0, 1, 40)[:, None]
        r = 0.66 * np.sqrt(np.clip(1 - (z * 0.99) ** 2.4, 0, 1)) * (1 + 0.022 * np.abs(np.sin(t * 22)))
        c = np.where((np.floor(z * 6) % 2 == 0)[..., None], srgb(0x2F8FD8), srgb(0xF2F4F8)) * np.ones((40, 240, 1))
        S.mesh(np.stack([np.cos(t) * r, np.sin(t) * r * 0.94, Z + 0.02 + 0.5 * z + 0 * r], -1).reshape(-1, 3), [(j * 240 + i, j * 240 + (i + 1) % 240, (j + 1) * 240 + (i + 1) % 240, (j + 1) * 240 + i) for j in range(39) for i in range(240)], S.material('q', attr='col', rough=0.95, sheen=0.5, bump=('weave', 40, 0.7)), c.reshape(-1, 3))
        for i in range(56):
            a = i * TAU / 56
            S.tube([(np.cos(a) * 0.69, np.sin(a) * 0.645, Z - 0.07), (np.cos(a) * 0.7, np.sin(a) * 0.655, Z + 0.14)], 0.036, knit(0x2F8FD8))
        fur([E((0, 0, Z + 0.6), (0.15, 0.15, 0.15))], 0xF6F8FF, 9000, 0.13, 0.007)
    elif n == 24:
        S.mesh(*S.surface([E((0, 0.05, Z + 0.24), (0.34, 0.33, 0.29)), E((0, 0.05, Z + 0.58), (0.09, 0.09, 0.1), k=0.05, cut=True)], 0.018, (-0.6, -0.6, Z - 0.3), (0.6, 0.6, Z + 0.8)), mat(0xF58A1A, 0.35, coat=0.35, sss=0.12, bump=('scales', 34, 0.45)))
        g = mat(0x3A9A3A, 0.35, sss=0.2, coat=0.3, bump=('wrinkle', 9, 0.3))
        line([(0, 0.05, Z + 0.48), (0.02, 0.05, Z + 0.6), (0.05, 0.05, Z + 0.68)], [0.028, 0.02, 0.024], mat(0x5A4A22, 0.8))
        S.ball((0.22, 0.08, Z + 0.66), (0.2, 0.035, 0.1), g, (0, 24, 0))
        S.ball((-0.12, 0.1, Z + 0.62), (0.12, 0.03, 0.065), g, (0, -22, 0))
    elif n == 25:
        m = mat(0xC01E30, 0.75, bump=('weave', 40, 0.4), sheen=0.3)
        for k in range(3):
            ring(0.72 - 0.035 * k, 0.05, Z - 0.16 + k * 0.07, m, a=(-6, 0, 0))
        blob([E((0, 0.72, Z - 0.02), (0.27, 0.05, 0.1), k=0.02)], metal(0xAAB4C6, 0.25), 0.016)
        ring(0.055, 0.012, Z - 0.02, mat(0x3A4252, 0.4), 1, f=0.775, a=(90, 0, 0))
        for s in (-1, 1):
            S.ball((s * 0.21, 0.755, Z - 0.02), (0.016, 0.012, 0.016), mat(0x3A4252, 0.4), seg=10)
        for k in range(2):
            line([(0.68, -0.2, Z - 0.08), (0.95, -0.25, Z + 0.02 - k * 0.14), (1.2, -0.25, Z - 0.1 - k * 0.2), (1.38, -0.25, Z + 0.0 - k * 0.24)], [0.04, 0.065, 0.06, 0.03], m)
    elif n == 26:
        m = mat(0xD02034, 0.1, coat=1)
        k = mat(0x181A26, 0.05, coat=1)
        blob([E((0, 0, 0.3), (1.02, 0.95, 0.92)), E((0, 0.5, -0.24), (0.66, 0.62, 0.36), k=0.15), E((0, 1.02, 0.26), (0.74, 0.5, 0.36), k=0.03, cut=True)], m, 0.024)
        blob([E((0, 0.38, 0.27), (0.86, 0.64, 0.4))], k, 0.024)
        w = mat(0xF6F6FA, 0.1, coat=1)
        for x in (-0.12, 0.12):
            S.tube(S.smooth_line([(x, 0.86, 0.72), (x, 0.6, 1.02), (x, 0, 1.225), (x, -0.6, 1.0)], 40), 0.045, w)
        for i in range(3):
            S.tube([(-0.2 + i * 0.2, 1.1, -0.3), (-0.2 + i * 0.2 * 0.9, 1.09, -0.4)], 0.035, k)
        for s in (-1, 1):
            S.ball((s * 0.93, 0.3, 0.3), (0.05, 0.11, 0.11), metal(0xC8CED8))
    elif n == 27:
        m = mat(0x7A1A24, 0.3, coat=0.5, bump=('noise', 10, 0.35))
        for s in (-1, 1):
            c = S.smooth_line([(s * 0.42, 0.15, Z - 0.02), (s * 0.66, 0.18, Z + 0.24), (s * 0.68, 0.24, Z + 0.52), (s * 0.5, 0.32, Z + 0.72)], 50)
            S.tube(c, np.interp(np.linspace(0, 1, 50), [0, 0.5, 1], [0.15, 0.1, 0.01]) * (1 + 0.025 * np.sin(np.arange(50) * 1.3)), m)
    elif n == 28:
        m = felt(0xC02438)
        blob([E((0.08, -0.02, Z + 0.17), (0.78, 0.7, 0.2), (0, -9, 0), k=0.1), E((0, 0, Z + 0.03), (0.6, 0.56, 0.12), k=0.1)], m, 0.025)
        ring(0.6, 0.035, Z - 0.05, mat(0x5A1220, 0.6))
        line([(0.08, 0, Z + 0.35), (0.1, 0, Z + 0.44), (0.14, 0, Z + 0.5)], [0.035, 0.025, 0.03], m)
    elif n == 29:
        def dots(v):
            u = np.arctan2(v[:, 1], v[:, 0]) * 3.4
            w = (v[:, 2] - Z) * 5.2
            d = np.hypot((u + 0.5 * (np.floor(w) % 2)) % 1 - 0.5, w % 1 - 0.5)
            return np.where((d < 0.24)[:, None], srgb(0xFFFFFF), srgb(0xD82434))
        v, f = S.surface([E((0, 0, Z - 0.05), (0.68, 0.64, 0.4))], 0.016)
        S.mesh(v, [q for q in f if v[q[0], 2] > Z - 0.1 + 0.05 * v[q[0], 1]], S.material('q', attr='col', rough=0.75, sheen=0.4, bump=('noise', 10, 0.2)), dots(v))
        m = mat(0xD82434, 0.75, sheen=0.4)
        ring(0.685, 0.035, Z - 0.09, m, a=(4, 0, 0))
        S.ball((0.68, 0.05, Z - 0.06), (0.09, 0.09, 0.08), m)
        for k in range(2):
            line([(0.7, 0.05, Z - 0.06), (0.95, 0.05, Z + 0.06 - k * 0.2), (1.14, 0.05, Z - 0.04 - k * 0.24)], [0.03, 0.09, 0.03], m)
    elif n == 30:
        ring(0.66, 0.035, Z - 0.02, mat(0xFF9CC4, 0.3, coat=0.4), 0.3)
        for s in (-1, 1):
            p = [E((s * 0.3, 0.02, Z + 0.55), (0.17, 0.09, 0.55), (0, s * 8, 0))]
            v, f = S.surface(p, 0.03)
            root = S.sprinkle(v, f, 16000)
            q = (np.abs((root[:, 0] - s * 0.3 - s * 0.14 * (root[:, 2] - Z - 0.55)) / 0.1) ** 2 + ((root[:, 2] - Z - 0.55) / 0.42) ** 2 < 1) & (root[:, 1] > 0.02)
            S.mesh(v, f, mat(0xF0E8EC, 0.9))
            c = np.where(q[:, None], srgb(0xFF9CB8), srgb(0xFFFFFF))
            fluff(root, S.grad(p, root) * 0.6 + [0, 0, 0.7], c, 0.05)
    elif n == 31:
        v, f = S.surface([E((0, 0, Z + 0.08), (0.92, 0.86, 0.5)), E((0, 0, Z - 0.42), (1.1, 1.0, 0.46), k=0.06, cut=True)], 0.022)
        P = np.array([(0, 0.9, 0.55), (-0.62, 0.7, 0.32), (0.62, 0.7, 0.34), (-0.3, 0.3, 0.95), (0.4, 0.2, 0.9), (-0.95, 0.1, 0.3), (0.95, 0.05, 0.36), (0.28, 0.95, 0.12), (-0.26, 0.95, 0.14),
                      (0, -0.9, 0.5), (-0.6, -0.7, 0.35), (0.6, -0.7, 0.35), (-0.9, -0.35, 0.2), (0.9, -0.4, 0.2), (0.05, -0.3, 1)])
        P = P / np.linalg.norm(P, axis=1, keepdims=True) * [0.92, 0.86, 0.5] + [0, 0, Z + 0.08]
        d = np.min(np.linalg.norm((v[:, None] - P[None]) * [1, 1, 1.4], axis=2) / np.array([0.2, 0.17, 0.16, 0.17, 0.15, 0.12, 0.13, 0.09, 0.08] + [0.17] * 6), axis=1)
        S.mesh(v, f, S.material('q', attr='col', rough=0.25, coat=0.6, sss=0.12), np.where((d < 1)[:, None], srgb(0xFFFBF0), srgb(0xD81E2A)))
    elif n == 32:
        w = mat(0xFAFAFE, 0.8, sheen=0.3, bump=('noise', 14, 0.15))
        lathe([(0.6, Z - 0.05), (0.62, Z + 0.12), (0.78, Z + 0.26), (0.74, Z + 0.34), (0.4, Z + 0.37), (0.01, Z + 0.37)], w)
        lathe([(0.625, Z - 0.06), (0.63, Z + 0.02), (0.635, Z + 0.1)], mat(0x24388A, 0.7))
        ring(0.64, 0.013, Z + 0.02, gold)
        S.tube([(0, 0.64, Z + 0.24), (0, 0.66, Z + 0.06)], 0.022, gold)
        ring(0.03, 0.013, Z + 0.26, gold, 1, f=0.65, a=(90, 0, 0))
        t = np.linspace(np.pi, TAU, 20)
        S.tube(np.stack([np.cos(t) * 0.085, 0 * t + 0.665, Z + 0.13 + np.sin(t) * 0.085], 1), 0.02, gold)
    elif n == 33:
        m = mat(0x1E2E5E, 0.65, sheen=0.3, bump=('weave', 60, 0.2))
        lathe([(0.6, Z + 0.06), (0.66, Z + 0.16), (0.86, Z + 0.32), (0.84, Z + 0.4), (0.5, Z + 0.45), (0.01, Z + 0.47)], m, tilt=(-5, 0, 0))
        lathe([(0.61, Z - 0.05), (0.615, Z + 0.02), (0.61, Z + 0.1)], mat(0x14161F, 0.4))
        blob([E((0, 0.56, Z - 0.06), (0.54, 0.38, 0.04), (14, 0, 0))], mat(0x0E0F16, 0.08, coat=1), 0.02)
        t = np.linspace(0.35, np.pi - 0.35, 40)
        S.tube(np.stack([np.cos(t) * 0.63, np.sin(t) * 0.6, 0 * t + Z + 0.03], 1), 0.024, gold)
        star((0, 0.7, Z + 0.24), 0.16, gold, 0, 0.05, 6, 0.62)
        S.ball((0, 0.75, Z + 0.24), (0.06, 0.025, 0.06), mat(0x2A4AB0, 0.2, coat=0.8))
    elif n == 34:
        m = mat(0x8A5E3A, 0.7, bump=('noise', 16, 0.5))
        for s in (-1, 1):
            main = [(s * 0.32, 0.05, Z), (s * 0.5, 0.0, Z + 0.35), (s * 0.86, 0.0, Z + 0.6), (s * 0.9, 0.05, Z + 0.98)]
            line(main, [0.075, 0.065, 0.055, 0.014], m)
            for a, b, c in (((0.46, 0.02, Z + 0.28), (0.36, 0.12, Z + 0.5), (0.3, 0.16, Z + 0.68)), ((0.68, 0.0, Z + 0.49), (0.6, 0.06, Z + 0.74), (0.62, 0.1, Z + 0.95)), ((0.84, 0.0, Z + 0.62), (1.06, 0.03, Z + 0.7), (1.18, 0.06, Z + 0.9))):
                line([(s * q[0], q[1], q[2]) for q in (a, b, c)], [0.052, 0.042, 0.01], m)
    elif n == 35:
        s = metal(0xD0A040, 0.22)
        lathe([(0.65, Z - 0.05), (0.62, Z + 0.14), (0.46, Z + 0.35), (0.2, Z + 0.46), (0.01, Z + 0.48)], s)
        blob([E((0, 0.56, Z - 0.02), (0.6, 0.18, 0.05), (-14, 0, 0))], s, 0.02)
        for q in (-1, 1):
            blob([E((q * 0.84, 0.18, 0.22), (0.06, 0.26, 0.42), (0, 0, q * -8))], s, 0.025)
        N = 30000
        t = S.rng.uniform(-1.4, 1.5, N)
        root = np.stack([S.rng.normal(size=N) * 0.045, np.sin(t) * 0.55, Z + 0.02 + np.cos(t) * 0.5], 1)
        d = np.stack([0.06 * S.rng.normal(size=N), np.sin(t), np.cos(t)], 1)
        S.hairs(root, d + S.rng.normal(size=(N, 3)) * 0.04, S.rng.uniform(0.34, 0.4, N), np.full(N, 0.0075), np.tile(srgb(0xD01E28), (N, 1)) * S.rng.uniform(0.7, 1.2, (N, 1)), S.hair_material(0.3), bend=np.zeros((N, 3)))
        S.tube(np.stack([0 * (q := np.linspace(-1.4, 1.5, 40)), np.sin(q) * 0.58, Z + 0.02 + np.cos(q) * 0.52], 1), 0.045, s)
    elif n == 36:
        from animals import flames
        import animals
        N = 26000
        t = S.rng.uniform(-1.25, 1.25, N)
        r = S.rng.uniform(0, 0.55, N)
        root = np.stack([np.sin(t) * (0.2 + r * 0.7), S.rng.uniform(-0.4, 0.42, N), Z + 0.02 - 0.2 * np.abs(np.sin(t))], 1)
        fire(root, np.stack([np.sin(t) * 0.35, 0 * t, 1 + 0 * t], 1), (0.34 + 0.5 * np.abs(np.sin(root[:, 0] * 7.5 + 0.8)) ** 2) * (1 - 0.35 * np.abs(root[:, 0])))
    elif n == 37:
        import bpy
        j, i = np.meshgrid(np.arange(18), np.arange(32), indexing='ij')
        c = np.array([0, 0.02, Z + 0.5])
        cols = [metal(q, 0.08) for q in (0xF0F4FF, 0xBFD0F0, 0xFFD8F4, 0xC8FFF4)]
        for a, b in zip(j.ravel(), i.ravel()):
            u, v = (np.array([a, a + 1]) + [0.06, -0.06]) * np.pi / 18, (np.array([b, b + 1]) + [0.06, -0.06]) * TAU / 32
            if np.sin((u[0] + v[0] * 0) % TAU + 0) < -2 or (b + 0.5) * TAU / 32 > np.pi + 0.3 and (b + 0.5) * TAU / 32 < TAU - 0.3:
                continue
            p = np.array([(np.sin(x) * np.cos(y), np.sin(x) * np.sin(y), np.cos(x)) for x, y in ((u[0], v[0]), (u[0], v[1]), (u[1], v[1]), (u[1], v[0]))])
            S.mesh(p * 0.5 + c, [(0, 1, 2, 3)], cols[(a * 7 + b * 5) % 4 if (a * 3 + b) % 5 == 0 else 0], smooth=False)
        S.ball(c, (0.485, 0.485, 0.485), mat(0x2A2E40, 0.5))
        S.tube([(0, 0.02, Z + 0.98), (0, 0.02, Z + 1.1)], 0.045, metal(0xC8CED8))
    elif n == 38:
        s = metal(0xB8C4D8, 0.15)
        c = Z + 0.5
        lathe([(0.01, c - 0.16), (0.4, c - 0.13), (0.9, c - 0.02), (1.0, c + 0.03), (0.88, c + 0.09), (0.4, c + 0.17), (0.3, c + 0.18)], s, squash=0.85)
        ring(1.0, 0.02, c + 0.03, metal(0xE8EEF8), 0.85)
        S.ball((0, 0, c + 0.16), (0.42, 0.38, 0.32), mat(0x8AE8FF, 0.03, coat=1, emit=(srgb(0x4AC8F0), 0.35)))
        for i in range(12):
            a = i * TAU / 12
            q = (0xFF4A6A, 0xFFE04A, 0x5AF08A)[i % 3]
            S.ball((np.cos(a) * 0.74, np.sin(a) * 0.63, c + 0.115), (0.055, 0.055, 0.04), mat(q, 0.15, emit=(srgb(q), 1.4)), seg=16)
        for q in (-1, 1):
            S.ball((q * 0.1, 0.33, c + 0.27), (0.045, 0.025, 0.06), mat(0x14202A, 0.1, coat=1))


def fire(root, d, l):
    """Hair that burns: pale at the root, red at the tip."""
    import bpy
    N = len(root)
    m = bpy.data.materials.new('fire')
    m.use_nodes = True
    n = m.node_tree
    n.nodes.remove(n.nodes['Principled BSDF'])
    e, i, ramp = n.nodes.new('ShaderNodeEmission'), n.nodes.new('ShaderNodeHairInfo'), n.nodes.new('ShaderNodeValToRGB')
    c = ramp.color_ramp
    c.elements[0].color = (*srgb(0xFFF0A0), 1)
    c.elements[1].color = (*srgb(0xC81408), 1)
    for pos, v in ((0.3, 0xFFC02A), (0.62, 0xFF6A10)):
        c.elements.new(pos).color = (*srgb(v), 1)
    e.inputs[1].default_value = 1.15
    n.links.new(i.outputs['Intercept'], ramp.inputs[0])
    n.links.new(ramp.outputs[0], e.inputs[0])
    n.links.new(e.outputs[0], n.nodes['Material Output'].inputs['Surface'])
    S.hairs(root, d + np.stack([S.noise(root, 10, s) for s in (61, 62, 63)], 1) * 0.2, l * S.rng.uniform(0.7, 1.05, N), np.full(N, 0.013), np.ones((N, 3)), m, bend=np.tile([0, 0, 0.3], (N, 1)), seg=8)


def extra(n, rear=''):
    """What is worn round the neck or on the back."""
    since = S.mark()
    n = int(n)
    if n == 9:
        headphones(0.8)
        S.place(*S.HEAD, since, turn=not rear)
    else:
        make_extra(n, rear)
        (x, f, z), k = S.CLOTHES
        S.place((x, f - (0.07 if n in (3, 4, 12, 15) else 0), z), k, since, turn=not rear)
    if rear:
        from animals import around
        around()


def face(n, animal):
    """What is worn on the face is made to measure for every animal."""
    from animals import ANIMALS, eye_place
    since = S.mark()
    n = int(n)
    parts = ANIMALS[animal]['parts']
    X, ef, EZ, er = eye_place(animal)
    y = lambda x, z: S.front(parts, [x], [z])[0]
    if n == 9:
        zz = np.linspace(-0.1, 0.4, 6)
        xs = np.linspace(0, 1.3, 120)
        w = max(max([x for x in xs if S.blend(parts, np.array([[x, 0.0, z]]))[0] < 0] or [0.5]) for z in zz)
        ghost(animal=animal)
        headphones(w, parts)
    else:
        ghost(animal=animal)
        if n in (1, 2, 14, 13, 10, 7, 6):
            goggles(n, X, EZ, max(0.17, min(er * 1.4, X * 0.93)), ef + er + 0.1, y)
        elif n == 5:
            moustache(parts, y)
        else:
            beard(parts, y)
    S.place(*S.HEAD, since)


def temples(X, EZ, F, w, m, y):
    for s in (-1, 1):
        line([(s * (X + w), F - 0.02, EZ + 0.04), (s * max(X + w + 0.05, 0.74), F * 0.5, EZ + 0.06), (s * 0.8, 0.0, EZ + 0.07)], 0.024, m)


def goggles(n, X, EZ, R, F, y):
    gold = metal(0xF2B632)
    q = R / 0.3
    shine = lambda e: mat(0xFFFFFF, 0.1, emit=((1, 1, 1), e))
    bridge = max(y(0, EZ + 0.1) + 0.03, F - 0.02)
    if n in (1, 2, 14):
        fr = mat(0x1C1A26, 0.2, coat=0.8) if n != 14 else mat(0xF0285E, 0.15, coat=1)
        t = np.linspace(0, TAU, 60, endpoint=False)
        for s in (-1, 1):
            if n == 1:
                S.tube(np.stack([s * X + np.cos(t) * R, 0 * t + F, EZ + np.sin(t) * R], 1), 0.034, fr, close=True)
                line([(s * X - 0.16 * q, F + 0.02, EZ + 0.1 * q), (s * X - 0.05 * q, F + 0.02, EZ + 0.2 * q)], [0.004, 0.014, 0.004], shine(0.8))
            elif n == 2:
                blob([E((s * X, F, EZ), (R * 1.06, 0.045, R * 0.85), k=0.02), E((s * X, F, EZ + 0.12 * q), (R * 1.1, 0.05, R * 0.44), k=0.06)], mat(0x0C0C16, 0.04, coat=1), 0.016)
                line([(s * X - 0.2 * q, F + 0.06, EZ), (s * X - 0.06 * q, F + 0.062, EZ + 0.15 * q)], [0.008, 0.026, 0.008], shine(0.55))
            else:
                a = np.linspace(0, TAU, 80, endpoint=False)
                hx, hz = 16 * np.sin(a) ** 3 / 17, (13 * np.cos(a) - 5 * np.cos(2 * a) - 2 * np.cos(3 * a) - np.cos(4 * a)) / 17
                p = np.stack([s * X + hx * R * 1.12, 0 * a + F, EZ + 0.03 + hz * R * 1.08], 1)
                S.tube(p, 0.034, fr, close=True)
                S.mesh(np.concatenate([p, [[s * X, F + 0.03, EZ]]]), [(i, (i + 1) % 80, 80) for i in range(80)], mat(0xFF7AA8, 0.05, coat=1))
                S.ball((s * X - 0.13 * q, F + 0.035, EZ + 0.13 * q), (0.045 * q, 0.012, 0.028 * q), shine(0.8), (0, -30, 0), 14)
        temples(X, EZ, F, R, fr, y)
        line([(-X + R, F, EZ + 0.07 * q), (0, bridge + 0.02, EZ + 0.12 * q), (X - R, F, EZ + 0.07 * q)], 0.028, fr)
    elif n == 6:
        ring(R, 0.034, EZ, gold, 1, f=F, x=X, a=(90, 0, 0))
        line([(X - 0.16 * q, F + 0.03, EZ + 0.08 * q), (X - 0.05 * q, F + 0.03, EZ + 0.18 * q)], [0.005, 0.018, 0.005], shine(0.8))
        for p in S.smooth_line([(X + R * 0.9, F, EZ - R * 0.4), (0.74, 0.62, -0.2), (0.62, 0.5, -0.62)], 28):
            S.ball(p, (0.018, 0.018, 0.024), gold, seg=10)
    elif n == 7:
        k = mat(0x181620, 0.45, coat=0.2, bump=('noise', 16, 0.35))
        blob([E((X, F - 0.05, EZ - 0.01), (R * 1.08, 0.07, R * 1.08))], k, 0.018)
        st = mat(0x181620, 0.6)
        S.tube([(x, max(y(x, z), 0) + 0.05, z) for x, z in S.smooth_line([(X + R * 0.7, EZ + R * 0.7), (0.62, 0.5), (0.72, 0.62)], 12)[:, :2]], 0.022, st)
        S.tube([(x, max(y(x, z), 0) + 0.05, z) for x, z in S.smooth_line([(X - R * 0.7, EZ + R * 0.7), (0.0, 0.52), (-0.4, 0.66), (-0.66, 0.72)], 24)[:, :2]], 0.022, st)
    elif n == 10:
        p = [E((s * X, F - 0.1, EZ + 0.02), (R * 1.45, 0.09, R * 1.1), k=0.08) for s in (-1, 1)] + [E((s * (X + R * 1.2), F - 0.18, EZ + R * 0.75), (R * 0.85, 0.07, R * 0.5), (0, s * -28, 0), k=0.08) for s in (-1, 1)]
        p += [E((s * X, F - 0.02, EZ), (R * 0.86, 0.5, R * 0.82), k=0.02, cut=True) for s in (-1, 1)]
        blob(p, mat(0x3A2A7A, 0.35, sheen=0.5, coat=0.4), 0.015)
        t = np.linspace(0, TAU, 60, endpoint=False)
        for s in (-1, 1):
            S.tube(np.stack([s * X + np.cos(t) * R * 0.9, 0 * t + F - 0.02, EZ + np.sin(t) * R * 0.86], 1), 0.016, gold, close=True)
        S.ball((0, bridge + 0.02, EZ + 0.14 * q), (0.045, 0.03, 0.05), mat(0xE02048, 0.05, coat=1), seg=12)
        temples(X, EZ, F - 0.1, R * 1.3, mat(0x3A2A7A, 0.4), y)
    else:
        w = X + R * 1.25
        d = F - 0.25
        t = np.linspace(-1.2, 1.2, 50)
        h = np.linspace(-1, 1, 14)[:, None]
        lift = np.maximum(0, bridge + 0.03 - F) * np.exp(-(t / 0.3) ** 2)
        v = np.stack([np.sin(t) * w * np.ones_like(h), d + np.cos(t) * (F - d) + lift + 0.05 * (1 - h ** 2), EZ + 0.02 + h * R * 0.8 + 0 * t], -1).reshape(-1, 3)
        S.mesh(v, [(j * 50 + i, j * 50 + i + 1, (j + 1) * 50 + i + 1, (j + 1) * 50 + i) for j in range(13) for i in range(49)], mat(0x12131E, 0.08, coat=1))
        S.tube(np.stack([np.sin(t) * w * 0.99, d + np.cos(t) * (F - d) + lift + 0.06, 0 * t + EZ + 0.02], 1), 0.032, mat(0x5AF4FF, 0.2, emit=(srgb(0x30E8FF), 2.0)))
        temples(X, EZ, F - 0.25, R * 1.1, metal(0x8A94AA, 0.25), y)


def moustache(parts, y):
    z0 = parts[-3].c[2] if False else -0.25
    f0 = max(y(0, z) for z in (-0.3, -0.24, -0.18)) + 0.04
    for s in (-1, 1):
        N = 16000
        t = S.rng.uniform(0, 1, N)
        c = S.smooth_line([(0, f0, z0 + 0.02), (s * 0.17, f0 - 0.0, z0 - 0.04), (s * 0.36, f0 - 0.08, z0 + 0.0), (s * 0.5, f0 - 0.14, z0 + 0.13)], 50)
        i = (t * 47).astype(int)
        d = c[i + 1] - c[i]
        d /= np.linalg.norm(d, axis=1, keepdims=True)
        w = np.interp(t, [0, 0.35, 1], [0.05, 0.075, 0.006])[:, None]
        S.hairs(c[i] + S.rng.normal(size=(N, 3)) * w * 0.55, d + S.rng.normal(size=(N, 3)) * 0.1, S.rng.uniform(0.07, 0.13, N), np.full(N, 0.006), np.tile(srgb(0x3A2418), (N, 1)) * S.rng.uniform(0.6, 1.5, (N, 1)), S.hair_material(0.3), bend=np.zeros((N, 3)))


def beard(parts, y):
    N = 46000
    x = S.rng.uniform(-0.62, 0.62, N)
    z = -0.36 + 0.34 * (np.abs(x) / 0.62) ** 2 - 0.12 * S.rng.uniform(0, 1, N)
    f = np.maximum(S.front(parts, x, z), 0.0) + 0.01
    root = np.stack([x, f, z], 1)
    c = np.stack([S.noise(root, 11, s) for s in (91, 92, 93)], 1) * 0.35
    d = np.stack([x * 0.45, 0.25 + 0 * x, -0.8 + 0 * x], 1) + c + S.rng.normal(size=(N, 3)) * 0.1
    S.hairs(root, d, S.rng.uniform(0.24, 0.42, N) * (1.05 - 0.5 * np.abs(x) / 0.62), np.full(N, 0.006), np.tile(srgb(0xF6F6F8), (N, 1)) * S.rng.uniform(0.75, 1.1, (N, 1)), S.hair_material(0.3), bend=np.tile([0, 0, -0.3], (N, 1)), seg=7)


def headphones(w, parts=None):
    k = mat(0x23232F, 0.3, coat=0.5)
    top = 0.98 if parts is None else max(z for z in np.linspace(0.4, 1.5, 80) if S.blend(parts, np.array([[0.0, 0.0, z]]))[0] < 0)
    w += 0.1
    t = np.linspace(-0.1, np.pi + 0.1, 60)
    S.tube(np.stack([np.cos(t) * w, 0 * t, 0.12 + np.sin(t) * (top - 0.02)], 1), 0.05, k)
    S.tube(np.stack([np.cos(t) * (w - 0.055), 0 * t, 0.12 + np.sin(t) * (top - 0.075)], 1), 0.04, mat(0x3A3A4A, 0.9, bump=('noise', 20, 0.3)))
    for s in (-1, 1):
        blob([E((s * w, 0.05, 0.1), (0.11, 0.25, 0.27), k=0.03)], k, 0.02)
        blob([E((s * (w - 0.09), 0.05, 0.1), (0.1, 0.24, 0.26), k=0.03)], mat(0x4A4A5C, 0.8, bump=('noise', 20, 0.3)), 0.02)
        ring(0.15, 0.018, 0.1, metal(0xD8DEE8), 1, f=0.05, x=s * (w + 0.1), a=(0, 90, 0))
        S.ball((s * (w + 0.09), 0.05, 0.1), (0.03, 0.085, 0.085), mat(0x4AE0FF, 0.2, emit=(srgb(0x30C8F8), 1.0)))


def make_extra(n, rear):
    gold = metal(0xF2B632)
    if n in (3, 4, 12, 15):
        ghost(neck=True)
    if n == 3:
        m = mat(0xD8283E, 0.4, sheen=0.4, bump=('noise', 10, 0.2))
        for s in (-1, 1):
            blob([E((s * 0.2, 0.62, -0.42), (0.17, 0.09, 0.15), k=0.05), E((s * 0.3, 0.62, -0.42), (0.1, 0.1, 0.18), k=0.06)], m, 0.018)
        S.ball((0, 0.68, -0.42), (0.075, 0.08, 0.085), m)
    elif n == 4:
        def stripes(v):
            return np.where((np.sin(np.arctan2(v[:, 1], v[:, 0]) * 11) > 0.2)[:, None], srgb(0xD8283E), srgb(0xF6F4EE))
        m = S.material('q', attr='col', rough=0.95, sheen=0.5, bump=('weave', 36, 0.7))
        t = np.linspace(0, TAU, 60, endpoint=False)
        ringp = [E((np.cos(q) * 0.52, 0.03 + np.sin(q) * 0.47, -0.36 - 0.04 * np.sin(q)), (0.15, 0.15, 0.12), k=0.07) for q in t[::3]]
        v, f = S.surface(ringp, 0.024)
        S.mesh(v, f, m, stripes(v))
        if not rear:
            v, f = S.surface([E((0.22, 0.6, -0.42), (0.13, 0.1, 0.12), k=0.05), E((0.27, 0.62, -0.7), (0.13, 0.07, 0.28), (0, 6, 0), k=0.05)], 0.02)
            S.mesh(v, f, m, np.where((np.sin(v[:, 2] * 32) > 0.2)[:, None], srgb(0xD8283E), srgb(0xF6F4EE)))
            for k in range(9):
                S.tube([(0.2 + k * 0.022, 0.63, -0.95), (0.195 + k * 0.024, 0.65, -1.06)], 0.012, mat(0xD8283E if k % 2 else 0xF6F4EE, 0.9))
    elif n == 8:
        from clothes import cape
        cape(srgb(0xC81E34))
    elif n == 12:
        for s, c in ((-1, 0x2A6AE0), (1, 0xE02A3A)):
            for k in range(3):
                line([(s * (0.36 + k * 0.03), 0.45, -0.3), (s * (0.2 + k * 0.02), 0.62, -0.5), (s * 0.03 + k * 0.01, 0.68, -0.7)], 0.03, mat(c if k != 1 else 0xF6F6FA, 0.5, sheen=0.4))
        S.ball((0, 0.7, -0.82), (0.18, 0.045, 0.18), gold)
        ring(0.17, 0.02, -0.82, metal(0xFFD870), 1, f=0.73, a=(90, 0, 0))
        star((0, 0.745, -0.82), 0.12, metal(0xFFE28A, 0.1))
    elif n == 15:
        t = np.linspace(0.12, np.pi - 0.12, 26)
        for k, q in enumerate(t):
            p = (np.cos(q) * 0.44, 0.42 + np.sin(q) * 0.2, -0.3 - np.sin(q) ** 1.5 * 0.4)
            ring(0.055, 0.02, 0, gold, 0.8, a=(90 if k % 2 else 20, 0, np.degrees(q)))
            import bpy
            o = bpy.context.scene.collection.objects[-1]
            o.location = (p[0], -p[1], p[2])
        S.ball((0, 0.66, -0.8), (0.14, 0.04, 0.14), gold)
        star((0, 0.7, -0.8), 0.1, metal(0xFFE28A, 0.1))
    elif n == 16:
        for s in (-1, 1):
            for lay, (cnt, ln, z0, spread) in enumerate(((9, 0.95, -0.15, 1.5), (8, 0.66, -0.12, 1.35), (7, 0.4, -0.1, 1.2))):
                for k in range(cnt):
                    a = 1.05 - spread * k / (cnt - 1)
                    r0 = np.array([s * (0.42 + 0.05 * k * 0.6), -0.55 + lay * 0.05, z0 - 0.06 * k * 0.8])
                    dirv = np.array([s * np.cos(a), 0, np.sin(a)])
                    L = ln * (1 - 0.35 * (k / (cnt - 1)) ** 1.5)
                    c = np.stack([r0 + dirv * L * q + np.array([0, 0, -0.12 * q * q]) for q in np.linspace(0, 1, 24)])
                    N = 5200
                    t = S.rng.uniform(0.02, 0.98, N)
                    side = np.sign(S.rng.uniform(-1, 1, N))[:, None] * np.array([-dirv[2], 0, dirv[0]])
                    root = c[(t * 23).astype(int)]
                    w = np.sin(np.clip(t * 0.93 + 0.07, 0, 1) * np.pi) ** 0.5
                    S.hairs(root, side * 0.75 + dirv * 0.75, 0.13 * w * S.rng.uniform(0.85, 1.05, N) * (1 - 0.15 * lay), np.full(N, 0.0125), np.tile(srgb(0xFFFFFF if lay else 0xF2F6FF), (N, 1)) * S.rng.uniform(0.86, 1.05, (N, 1)), S.hair_material(0.3), bend=np.zeros((N, 3)))
                    S.tube(c, np.linspace(0.014, 0.004, 24), mat(0xF6F0E4, 0.4))
    elif n == 17:
        m = metal(0xC4CCDC, 0.2)
        r = mat(0xE03A48, 0.25, coat=0.7)
        for s in (-1, 1):
            x = s * 0.72
            blob([E((x, -0.55, -0.42), (0.23, 0.23, 0.46), k=0.02)], m, 0.024)
            lathe([(0.225, 0.0), (0.16, 0.16), (0.06, 0.28), (0.005, 0.3)], r, (x, -0.55, -0.12), 40)
            lathe([(0.1, 0.0), (0.13, -0.08), (0.19, -0.16)], mat(0x3A3E4E, 0.4, metal=0.8), (x, -0.55, -0.86), 40)
            ring(0.235, 0.025, -0.42, r, 1, f=-0.55, x=x)
            N = 7000
            root = np.stack([x + S.rng.normal(size=N) * 0.06, -0.55 + S.rng.normal(size=N) * 0.06, np.full(N, -1.0)], 1)
            fire(root, np.stack([(root[:, 0] - x) * 1.2, 0 * root[:, 0], np.full(N, -1.0)], 1), np.full(N, 0.3))
