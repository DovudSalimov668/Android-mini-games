#!/usr/bin/env python3
"""Models, furs and photographs the detailed characters with Blender (Cycles).

Usage: python sculpt.py <out folder> <size> <samples> <job> [job ...]
  job: head:<animal>:<mood>   head:<animal>:rear   limbs:<animal>   body:<clothes>:<0|1>   (0 dark, 1 light: the difference takes the player's colour)
       hat:<number>   extra:<number> (neck and back)   and :rear at the end of any of them   face:<number>:<animal> (glasses and the like)
Needs: pip install bpy scikit-image scipy numpy

Units: the head is about 2 wide; x to the right, f towards the viewer, z up. All layers share one camera, so they fit on each other.
"""
import math
import os
import sys

import bpy
import numpy as np
from skimage import measure

rng = np.random.default_rng(7)
CX, CZ, SPAN = 0.0, 0.5, 4.0


def srgb(c):
    """0xRRGGBB to linear light."""
    v = np.array([(c >> 16) & 255, (c >> 8) & 255, c & 255]) / 255.0
    return np.where(v <= 0.04045, v / 12.92, ((v + 0.055) / 1.055) ** 2.4)


def noise(p, scale, seed=0):
    """Smooth noise -1..1 from a few turned waves."""
    q = np.random.default_rng(seed + 11)
    out = np.zeros(len(p))
    for k in range(7):
        d = q.normal(size=3)
        d /= np.linalg.norm(d)
        out += np.sin(p @ d * scale * q.uniform(0.6, 1.7) + q.uniform(0, 6.28))
    return out / 4.2


# ---------------------------------------------------------------- shapes

def rot(p, a):
    """Turns points by angles (degrees) round x, f, z."""
    for ax, ang in enumerate(a):
        if not ang:
            continue
        t = math.radians(ang)
        i, j = [(1, 2), (0, 2), (0, 1)][ax]
        p = p.copy()
        u, v = p[:, i].copy(), p[:, j].copy()
        p[:, i], p[:, j] = u * math.cos(t) - v * math.sin(t), u * math.sin(t) + v * math.cos(t)
    return p


class E:
    """An ellipsoid, or with taper a drop that gets thinner upwards."""

    def __init__(s, c, r, a=(0, 0, 0), k=0.16, taper=0.0, mirror=False, cut=False):
        s.c, s.r, s.a, s.k, s.taper, s.mirror, s.cut = np.array(c, float), np.array(r, float), a, k, taper, mirror, cut

    def one(s, p):
        q = rot(p - s.c, s.a)
        if s.taper:
            w = np.clip(1 - s.taper * (q[:, 2] / s.r[2] + 1) / 2, 0.12, 1.4)
            q = q.copy()
            q[:, 0] /= w
            q[:, 1] /= w
        n = np.linalg.norm(q / s.r, axis=1)
        m = np.linalg.norm(q / (s.r * s.r), axis=1)
        return n * (n - 1) / np.maximum(m, 1e-6)

    def d(s, p):
        v = s.one(p)
        if s.mirror:
            q = p.copy()
            q[:, 0] = -q[:, 0]
            v = np.minimum(v, s.one(q))
        return v


def blend(parts, p):
    d = np.full(len(p), 9.0)
    for e in parts:
        v = e.d(p)
        if e.cut:
            h = np.clip(0.5 - 0.5 * (d + v) / e.k, 0, 1)
            d = d * (1 - h) - v * h + e.k * h * (1 - h)
        else:
            h = np.clip(0.5 + 0.5 * (d - v) / e.k, 0, 1)
            d = v * h + d * (1 - h) - e.k * h * (1 - h)
    return d


def surface(parts, step=0.045, lo=(-1.75, -1.5, -1.5), hi=(1.75, 1.7, 2.3)):
    xs = [np.arange(lo[i], hi[i], step) for i in range(3)]
    g = np.stack(np.meshgrid(*xs, indexing='ij'), -1).reshape(-1, 3)
    v = np.concatenate([blend(parts, g[i:i + 200000]) for i in range(0, len(g), 200000)]).reshape([len(x) for x in xs])
    vert, face, _, _ = measure.marching_cubes(v, 0, spacing=(step,) * 3)
    return vert + np.array(lo), face


def grad(parts, p, h=0.01):
    n = np.zeros_like(p)
    for i in range(3):
        d = np.zeros(3)
        d[i] = h
        n[:, i] = blend(parts, p + d) - blend(parts, p - d)
    return n / np.maximum(np.linalg.norm(n, axis=1, keepdims=True), 1e-9)


def front(parts, x, z):
    """How far the surface comes forward at x, z."""
    x, z = np.atleast_1d(np.array(x, float)), np.atleast_1d(np.array(z, float))
    f = np.full(len(x), 1.68)
    for _ in range(60):
        f -= np.maximum(blend(parts, np.stack([x, f, z], 1)), 0.0) * 0.8
    return np.maximum(f, -1)


# ---------------------------------------------------------------- materials

def material(name, col=None, attr=None, rough=0.5, metal=0, sss=0, coat=0, sheen=0, bump=None, spec=0.5, emit=None):
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    t = m.node_tree
    b = t.nodes['Principled BSDF']
    if col is not None:
        b.inputs['Base Color'].default_value = (*col, 1)
    if attr:
        a = t.nodes.new('ShaderNodeAttribute')
        a.attribute_name = attr
        t.links.new(a.outputs['Color'], b.inputs['Base Color'])
    b.inputs['Roughness'].default_value = rough
    b.inputs['Metallic'].default_value = metal
    b.inputs['Specular IOR Level'].default_value = spec
    b.inputs['Coat Weight'].default_value = coat
    b.inputs['Coat Roughness'].default_value = 0.04
    b.inputs['Sheen Weight'].default_value = sheen
    if sss:
        b.inputs['Subsurface Weight'].default_value = sss
        b.inputs['Subsurface Scale'].default_value = 0.08
        b.inputs['Subsurface Radius'].default_value = (1, 0.45, 0.3)
    if emit is not None:
        b.inputs['Emission Color'].default_value = (*emit[0], 1)
        b.inputs['Emission Strength'].default_value = emit[1]
    if bump:
        kind, scale, strength = bump
        tc = t.nodes.new('ShaderNodeTexCoord')
        n = t.nodes.new({'noise': 'ShaderNodeTexNoise', 'scales': 'ShaderNodeTexVoronoi', 'weave': 'ShaderNodeTexWave', 'wrinkle': 'ShaderNodeTexNoise'}[kind])
        n.inputs['Scale'].default_value = scale
        if kind == 'noise':
            n.inputs['Detail'].default_value = 8
        if kind == 'wrinkle':
            n.inputs['Detail'].default_value = 6
            n.inputs['Distortion'].default_value = 1.4
        t.links.new(tc.outputs['Object'], n.inputs['Vector'])
        bp = t.nodes.new('ShaderNodeBump')
        bp.inputs['Strength'].default_value = strength
        bp.inputs['Distance'].default_value = 0.03
        out = n.outputs['Distance'] if kind == 'scales' else n.outputs[0]
        if kind == 'weave':
            n.inputs['Distortion'].default_value = 0.6
            w = t.nodes.new('ShaderNodeTexWave')
            w.bands_direction = 'Z'
            w.inputs['Scale'].default_value = scale
            w.inputs['Distortion'].default_value = 0.6
            t.links.new(tc.outputs['Object'], w.inputs['Vector'])
            mu = t.nodes.new('ShaderNodeMath')
            mu.operation = 'MULTIPLY'
            t.links.new(n.outputs[1], mu.inputs[0])
            t.links.new(w.outputs[1], mu.inputs[1])
            out = mu.outputs[0]
        t.links.new(out, bp.inputs['Height'])
        t.links.new(bp.outputs['Normal'], b.inputs['Normal'])
    return m


def hair_material(rough=0.35):
    m = bpy.data.materials.new('hair')
    m.use_nodes = True
    t = m.node_tree
    t.nodes.remove(t.nodes['Principled BSDF'])
    h = t.nodes.new('ShaderNodeBsdfHairPrincipled')
    h.parametrization = 'COLOR'
    h.inputs['Roughness'].default_value = rough
    h.inputs['Radial Roughness'].default_value = 0.55
    a = t.nodes.new('ShaderNodeAttribute')
    a.attribute_name = 'col'
    d = t.nodes.new('ShaderNodeBsdfDiffuse')
    mix = t.nodes.new('ShaderNodeMixShader')
    mix.inputs[0].default_value = 0.45
    t.links.new(a.outputs['Color'], h.inputs['Color'])
    t.links.new(a.outputs['Color'], d.inputs['Color'])
    t.links.new(h.outputs[0], mix.inputs[1])
    t.links.new(d.outputs[0], mix.inputs[2])
    t.links.new(mix.outputs[0], t.nodes['Material Output'].inputs['Surface'])
    return m


# ---------------------------------------------------------------- objects

def b3(p):
    """Our axes to those of Blender."""
    return np.stack([p[:, 0], -p[:, 1], p[:, 2]], 1)


def mesh(vert, face, mat, col=None, smooth=True):
    me = bpy.data.meshes.new('m')
    me.from_pydata(b3(np.asarray(vert)).tolist(), [], [list(map(int, f)) for f in face])
    me.update()
    if smooth:
        me.polygons.foreach_set('use_smooth', [True] * len(me.polygons))
    if col is not None:
        a = me.attributes.new('col', 'FLOAT_COLOR', 'POINT')
        a.data.foreach_set('color', np.concatenate([np.clip(col, 0, 1), np.ones((len(col), 1))], 1).ravel())
    o = bpy.data.objects.new('m', me)
    o.data.materials.append(mat)
    bpy.context.scene.collection.objects.link(o)
    return o


def ball(c, r, mat, a=(0, 0, 0), seg=48, taper=0.0):
    u, v = np.meshgrid(np.linspace(0, 2 * math.pi, seg, endpoint=False), np.linspace(0, math.pi, seg // 2 + 1))
    p = np.stack([np.sin(v) * np.cos(u), np.sin(v) * np.sin(u), np.cos(v)], -1).reshape(-1, 3) * np.array(r, float)
    if taper:
        w = 1 - taper * (p[:, 2:3] / r[2] + 1) / 2
        p[:, :2] *= w
    p = rot(p, [-x for x in a][::1]) if not any(a) else turn(p, a)
    f = []
    for j in range(seg // 2):
        for i in range(seg):
            f.append((j * seg + i, j * seg + (i + 1) % seg, (j + 1) * seg + (i + 1) % seg, (j + 1) * seg + i))
    return mesh(p + np.array(c), f, mat)


def turn(p, a):
    """The inverse of rot."""
    for ax in (2, 1, 0):
        if a[ax]:
            b = [0, 0, 0]
            b[ax] = -a[ax]
            p = rot(p, b)
    return p


def tube(pts, r, mat, close=False):
    cu = bpy.data.curves.new('t', 'CURVE')
    cu.dimensions = '3D'
    cu.bevel_depth = 1
    cu.bevel_resolution = 5
    s = cu.splines.new('POLY')
    pts = b3(np.asarray(pts, float))
    s.points.add(len(pts) - 1)
    r = np.broadcast_to(np.asarray(r, float), (len(pts),))
    for k, q in enumerate(pts):
        s.points[k].co = (*q, 1)
        s.points[k].radius = r[k]
    s.use_cyclic_u = close
    s.use_smooth = True
    cu.use_fill_caps = True
    o = bpy.data.objects.new('t', cu)
    o.data.materials.append(mat)
    bpy.context.scene.collection.objects.link(o)
    return o


def smooth_line(pts, n=24):
    from scipy.interpolate import CubicSpline
    pts = np.asarray(pts, float)
    t = np.linspace(0, 1, len(pts))
    return CubicSpline(t, pts)(np.linspace(0, 1, n))


def hairs(root, dirs, length, radius, col, mat, bend=None, seg=5):
    n = len(root)
    t = np.linspace(0, 1, seg)[None, :, None]
    if bend is None:
        bend = np.tile([0, 0, -0.35], (n, 1))
    pts = root[:, None] + dirs[:, None] * t * length[:, None, None] + bend[:, None] * (t ** 2) * length[:, None, None]
    c = bpy.data.hair_curves.new('h')
    c.add_curves([seg] * n)
    c.points.foreach_set('position', b3(pts.reshape(-1, 3)).ravel())
    rad = (np.asarray(radius)[:, None] * np.linspace(1, 0.18, seg)[None]).ravel()
    c.points.foreach_set('radius', rad)
    a = c.attributes.new('col', 'FLOAT_COLOR', 'CURVE')
    a.data.foreach_set('color', np.concatenate([np.clip(col, 0.004, 1), np.ones((n, 1))], 1).ravel())
    o = bpy.data.objects.new('h', c)
    o.data.materials.append(mat)
    bpy.context.scene.collection.objects.link(o)
    return o


def sprinkle(vert, face, n):
    a, b, c = vert[face[:, 0]], vert[face[:, 1]], vert[face[:, 2]]
    w = np.linalg.norm(np.cross(b - a, c - a), axis=1)
    k = rng.choice(len(face), n, p=w / w.sum())
    u, v = rng.random(n), rng.random(n)
    s = u + v > 1
    u[s], v[s] = 1 - u[s], 1 - v[s]
    return a[k] + (b[k] - a[k]) * u[:, None] + (c[k] - a[k]) * v[:, None]


# ---------------------------------------------------------------- studio

def studio(size, samples):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    import addon_utils
    addon_utils.enable('cycles')
    s = bpy.context.scene
    s.render.engine = 'CYCLES'
    s.cycles.samples = samples
    s.cycles.use_denoising = True
    s.cycles.max_bounces = 6
    s.cycles.transparent_max_bounces = 4
    s.cycles.film_exposure = 1.18
    s.render.film_transparent = True
    s.render.resolution_x = s.render.resolution_y = size
    s.render.image_settings.file_format = 'PNG'
    s.render.image_settings.color_mode = 'RGBA'
    s.view_settings.view_transform = 'Standard'
    s.render.threads_mode = 'FIXED'
    s.render.threads = int(os.environ.get('THREADS', '4'))
    cam = bpy.data.cameras.new('c')
    cam.type = 'ORTHO'
    cam.ortho_scale = SPAN
    o = bpy.data.objects.new('c', cam)
    o.location = (CX, -12, CZ + 0.9)
    o.rotation_euler = (math.radians(90 - 4.3), 0, 0)
    s.collection.objects.link(o)
    s.camera = o

    def light(loc, size, power, col):
        l = bpy.data.lights.new('l', 'AREA')
        l.energy = power
        l.size = size
        l.color = col
        q = bpy.data.objects.new('l', l)
        q.location = loc
        d = -np.array(loc) + np.array([0, 0, 0.2])
        q.rotation_euler = (math.atan2(math.hypot(d[0], d[1]), -d[2]), 0, math.atan2(-d[0], d[1]) + 0)
        s.collection.objects.link(q)

    light((-3.6, -5, 4.6), 2.2, 520, (1, 0.93, 0.82))
    light((4.6, -4, 0.8), 3.5, 150, (0.72, 0.82, 1))
    light((2.6, 3.6, 3.8), 2, 420, (1, 0.95, 0.9))
    light((-3.4, 3.4, 2.4), 2, 260, (0.8, 0.9, 1))
    w = bpy.data.worlds.new('w')
    w.use_nodes = True
    w.node_tree.nodes['Background'].inputs[0].default_value = (0.75, 0.82, 1, 1)
    w.node_tree.nodes['Background'].inputs[1].default_value = 0.42
    s.world = w


# a big head on a small body
TURN = 20
HEAD = ((0.0, 0.08, 0.42), (0.98, 0.98, 0.98))
BODY = ((0.0, 0.0, -0.33), (1.08, 1.12, 0.74))
CLOTHES = ((0.0, 0.0, 0.014), (0.82, 0.86, 0.84))


def place(where, scale, since=0, turn=True):
    """Puts everything that was made since a mark at its place on the figure, and turns the figure."""
    e = bpy.data.objects.new('place', None)
    bpy.context.scene.collection.objects.link(e)
    root = bpy.data.objects.get('root')
    if root is None:
        root = bpy.data.objects.new('root', None)
        bpy.context.scene.collection.objects.link(root)
        root.rotation_euler = (0, 0, math.radians(-TURN if turn else 0))
    e.parent = root
    e.location = (where[0], -where[1], where[2])
    e.scale = scale
    for o in list(bpy.context.scene.collection.objects)[since:]:
        if o.type not in ('CAMERA', 'LIGHT') and o.name not in ('place', 'root') and not o.name.startswith('place') and o.parent is None and o is not root:
            o.parent = e


def mark():
    return len(bpy.context.scene.collection.objects)


def shoot(path):
    bpy.context.scene.render.filepath = path
    bpy.ops.render.render(write_still=True)


if __name__ == '__main__':
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from animals import head, limbs
    from clothes import body
    from things import extra, face, hat
    out, size, samples = sys.argv[1], int(sys.argv[2]), int(sys.argv[3])
    for job in sys.argv[4:]:
        kind, a, *b = job.split(':')
        rng = np.random.default_rng(7)
        studio(size, samples)
        {'head': head, 'limbs': limbs, 'body': body, 'hat': hat, 'extra': extra, 'face': face}[kind](a, *b)
        shoot(os.path.join(out, job.replace(':', '_') + '.png'))
        print('DONE', job, flush=True)
