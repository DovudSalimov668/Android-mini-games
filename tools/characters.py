#!/usr/bin/env python3
"""Makes the heads of the characters in other drawing styles (app/src/main/assets/style).

The drawings come from open collections, taken from the npm packages @iconify-json/<name>:
  1 fluent-emoji   Microsoft, MIT
  2 twemoji        Twitter and others, CC BY 4.0
  3 noto           Google, Apache 2.0
  4 openmoji       OpenMoji, CC BY-SA 4.0
  5 emojione       Emoji One 2 / EmojiTwo, CC BY 4.0
Animals that a collection lacks are made from a relative by changing its colours.

Usage: characters.py <folder with the unpacked packages> [contact sheet.png]
Needs: pip install cairosvg pillow numpy
"""
import io
import json
import os
import sys

import cairosvg
import numpy as np
from PIL import Image, ImageFilter

SETS = ['fluent-emoji', 'twemoji', 'noto', 'openmoji', 'emojione']
NAMES = ('fox cat capybara raccoon panda red_panda wolf shiba tiger bunny bear frog axolotl penguin owl dragon lion koala hedgehog crocodile shark unicorn elephant alien '
         'fire_fox monkey pig cow mouse hamster chicken octopus').split()
SOURCE = dict(cat='cat-face', capybara='bear', raccoon='panda', red_panda='panda', shiba='dog-face', tiger='tiger-face', bunny='rabbit-face', axolotl='frog', dragon='dragon-face',
              fire_fox='fox', monkey='monkey-face', pig='pig-face', cow='cow-face', mouse='mouse-face')
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'app', 'src', 'main', 'assets', 'style')
SIZE = 256


def load(folder, name):
    return json.load(open(os.path.join(folder, '_iconify-json_' + name, 'icons.json')))


def find(pack, name):
    icons = pack['icons']
    for n in (name, name + '-face', name.replace('-face', '')):
        if n in icons:
            return n
    return None


def draw(pack, name, size=720):
    i = pack['icons'][name]
    w, h = i.get('width', pack.get('width', 16)), i.get('height', pack.get('height', 16))
    svg = ('<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 0 %s %s" width="%d" height="%d">%s</svg>'
           % (w, h, size, size, i['body']))
    return Image.open(io.BytesIO(cairosvg.svg2png(svg.encode()))).convert('RGBA')


def tint(im, col):
    a = np.asarray(im).astype(float)
    rgb, al = a[..., :3], a[..., 3:]
    l = (rgb @ [0.3, 0.59, 0.11])[..., None] / 255
    top = np.percentile(l[al[..., 0] > 200], 92)
    l = np.clip(l / top, 0, 1.15)
    out = np.clip(l, 0, 1.15) ** 0.55 * (l > 0.24) * np.array(col, float) + (l <= 0.24) * rgb * 0.8
    return Image.fromarray(np.concatenate([np.clip(out, 0, 255), al], 2).astype('uint8'), 'RGBA')


def panda(im, fur, pale):
    """A panda whose white fur takes a colour; the chin stays pale."""
    a = np.asarray(im).astype(float)
    rgb, al = a[..., :3], a[..., 3:]
    l = (rgb @ [0.3, 0.59, 0.11])[..., None] / 255
    h = a.shape[0]
    ys = np.where(al[..., 0] > 128)[0]
    y = np.linspace(0, 1, h)[:, None, None]
    lo = ys.min() / h + (ys.max() - ys.min()) / h * 0.66
    mix = np.clip((y - lo) / 0.06, 0, 1)
    f = np.array(fur, float) * (1 - mix) + np.array(pale, float) * mix
    # the black parts become dark brown or dark grey
    out = np.where(l > 0.45, f * np.clip(l * 1.08, 0, 1.08), rgb * 0.75 + np.array(fur, float) * 0.13)
    return Image.fromarray(np.concatenate([np.clip(out, 0, 255), al], 2).astype('uint8'), 'RGBA')


def flames(fox, fire):
    a = np.asarray(fox).astype(float)
    rgb, al = a[..., :3], a[..., 3:]
    l = (rgb @ [0.3, 0.59, 0.11]) / 255
    ramp = np.array([[40, 10, 20], [150, 20, 16], [236, 62, 18], [255, 138, 24], [255, 214, 70], [255, 250, 200]], float)
    q = np.clip(l * 5.2, 0, 4.999)
    k = q.astype(int)
    out = ramp[k] + (ramp[k + 1] - ramp[k]) * (q - k)[..., None]
    head = crop(Image.fromarray(np.concatenate([out, al], 2).astype('uint8'), 'RGBA'))
    s = 720
    im = Image.new('RGBA', (s, s))
    fire = crop(fire)
    for x, w, h, y in ((-20, 330, 560, 40), (410, 330, 560, 40), (150, 420, 640, 0)):
        im.alpha_composite(fire.resize((w, h), Image.LANCZOS), (max(0, x), y))
    z = min(600 / head.width, 540 / head.height)
    head = head.resize((round(z * head.width), round(z * head.height)), Image.LANCZOS)
    im.alpha_composite(head, ((s - head.width) // 2, s - head.height))
    return im


def crop(im):
    return im.crop(im.split()[3].point(lambda v: 255 if v > 20 else 0).getbbox())


def rim(im, w, col):
    a = im.split()[3]
    big = a.filter(ImageFilter.GaussianBlur(w * 0.75)).point(lambda v: min(255, max(0, (v - 26) * 6)))
    base = Image.new('RGBA', im.size, col + (0,))
    base.putalpha(big)
    base.alpha_composite(im)
    return base


def main():
    packs = [load(sys.argv[1], n) for n in SETS]
    sheet = Image.new('RGB', (132 * 16, 132 * 2 * 5), (118, 168, 140))
    for s, pack in enumerate(packs):
        folder = os.path.join(OUT, str(s + 1))
        os.makedirs(folder, exist_ok=True)
        for k, name in enumerate(NAMES):
            src = SOURCE.get(name, name)
            from_, n = pack, find(pack, src)
            if name in ('raccoon',) and s < 2:
                n = 'raccoon'
            if n is None:
                # the relative nearest in style
                from_, n = packs[1], find(packs[1], src)
                print('borrowed', SETS[s], name)
            im = draw(from_, n)
            if name == 'capybara':
                im = tint(im, (214, 158, 102))
            elif name == 'raccoon' and s >= 2:
                im = panda(im, (158, 166, 186), (240, 243, 250))
            elif name == 'red_panda':
                im = panda(im, (226, 98, 42), (255, 236, 214))
            elif name == 'axolotl':
                im = tint(im, (255, 176, 200))
            elif name == 'fire_fox':
                im = flames(im, draw(from_, find(from_, 'fire')))
            im = crop(im)
            z = (SIZE - 16) / max(im.size)
            im = im.resize((max(1, round(im.width * z)), max(1, round(im.height * z))), Image.LANCZOS)
            sq = Image.new('RGBA', (SIZE, SIZE))
            # everything stands on the lower edge
            sq.alpha_composite(im, ((SIZE - im.width) // 2, SIZE - 8 - im.height))
            if s != 3:
                sq = rim(sq, 5, (42, 26, 58))
            sq.save(os.path.join(folder, '%d.webp' % k), quality=88, method=6)
            t = sq.resize((128, 128), Image.LANCZOS)
            sheet.paste(t, (k % 16 * 132 + 2, (s * 2 + k // 16) * 132 + 2), t)
    if len(sys.argv) > 2:
        sheet.save(sys.argv[2])


main()
