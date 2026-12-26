#!/usr/bin/env python3
"""Crops the renders of sculpt.py and puts them into app/src/main/assets/live, with a list of where they belong.

Usage: pack_live.py <folder with the renders>
"""
import os
import sys

from PIL import Image

src = sys.argv[1]
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'app', 'src', 'main', 'assets', 'live')
os.makedirs(out, exist_ok=True)
lines = []
for f in sorted(os.listdir(src)):
    im = Image.open(os.path.join(src, f)).convert('RGBA')
    if im.split()[3].getextrema()[1] < 6:
        # an animal without a tail
        continue
    size = im.width
    name = f[:-4]
    if name.startswith('body_'):
        # the dark and the light picture have to be cut alike
        k = name.split('_')
        box = None
        for lamp in '01':
            k[2] = lamp
            b = Image.open(os.path.join(src, '_'.join(k) + '.png')).split()[3].point(lambda v: 255 if v > 5 else 0).getbbox()
            box = b if box is None else (min(b[0], box[0]), min(b[1], box[1]), max(b[2], box[2]), max(b[3], box[3]))
    else:
        box = im.split()[3].point(lambda v: 255 if v > 5 else 0).getbbox()
    im.crop(box).save(os.path.join(out, name + '.webp'), quality=88, method=6)
    lines.append('%s %d %d %d' % (name, box[0], box[1], size))
# seats of the hats and places of the eyes, in thousandths of a unit
lines += open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'places.txt')).read().split('\n')[:-1]
open(os.path.join(out, 'index.txt'), 'w').write('\n'.join(lines) + '\n')
print(len(lines) - 96, 'pictures')
