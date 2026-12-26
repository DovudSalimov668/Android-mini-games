"""Makes the relief pictures in assets/tex out of CC0 photographs from polyhaven.com.
Usage: python3 textures.py FOLDER   (downloads what is missing into FOLDER; needs Pillow and numpy)
Colour and large shadows are taken out: the game brings its own colours."""
import os
import sys
import urllib.request

import numpy as np
from PIL import Image

SOURCE = {'grass': 'leafy_grass', 'sand': 'sand_01', 'snow': 'snow_02', 'planks': 'raw_plank_wall', 'stone': 'rock_08', 'metal': 'blue_metal_plate', 'carpet': 'poly_wool_herringbone',
          'dirt': 'dirt_floor', 'rock': 'rock_face_03', 'leaves': 'leaves_forest_ground', 'asphalt': 'asphalt_02'}
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'app', 'src', 'main', 'assets', 'tex')


def blur(a, r):
    """Soft copy; the edges wrap around, so tiles stay seamless."""
    f = np.fft.fftfreq(a.shape[0])
    k = np.exp(-2 * (np.pi * r) ** 2 * (f[:, None] ** 2 + f[None, :] ** 2))
    return np.real(np.fft.ifft2(np.fft.fft2(a) * k))


os.makedirs(OUT, exist_ok=True)
for name, asset in SOURCE.items():
    path = os.path.join(sys.argv[1], asset + '.jpg')
    if not os.path.exists(path):
        q = urllib.request.Request('https://dl.polyhaven.org/file/ph-assets/Textures/jpg/1k/%s/%s_diff_1k.jpg' % (asset, asset), headers={'User-Agent': 'TextureFetch/1.0'})
        open(path, 'wb').write(urllib.request.urlopen(q, timeout=60).read())
    a = np.asarray(Image.open(path).convert('L').resize((512, 512), Image.LANCZOS), dtype=float)
    a = a - blur(a, 90 if name == 'planks' else 34)
    a = np.clip(a / a.std() * 40, -127, 127) + 128
    Image.fromarray(a.astype('uint8')).convert('RGB').save(os.path.join(OUT, name + '.webp'), quality=72, method=6)
