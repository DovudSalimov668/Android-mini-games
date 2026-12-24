# Cold Smoke

A run down one long mountain above a sea of clouds, on a snowboard or on skis, with near-photographic snow, rock and light.
Plain JavaScript modules and WebGL 2, no libraries, no build step. Everything the page needs is in `page/` (21 MB, of which
one run loads about 17).

## Play it here

```bash
npx --yes serve cold-smoke/page
```

Arrows or WASD carve, tuck and brake. Hold Space and let go to jump. In the air the arrows spin and flip, Space grabs.
P or Esc pauses, R starts over, M mutes. There is code for a gamepad and for touch.

On the title screen you choose:

- **Ride**: snowboard or skis.
- **Mode**: normal, or can't fall, where every landing is a good one, stones give way and the mountain keeps you on the run.
  Its best results are kept apart from the normal ones.
- **Sky**: clear, evening, night with northern lights, or snowfall.

## How the picture is made

Most of the look is worked out beforehand by the programs in `bake/`, so that the browser only has to light and draw it.

| Program | What it makes |
| --- | --- |
| `world.cpp` | The mountain: ridges cut by running water, crags, then snow that falls and slides until it lies still |
| `rocks.cpp`, `thin.mjs` | Seven sculpted stones, 239 of them placed along the run, each with its own baked light |
| `light.cpp` | Sun and open sky for every point of the ground |
| `sky.cpp` | The sky, high cloud, the cloud sea and the far ranges, as one picture for each of the four skies. The sun, or the moon, always stands in the same place, so the baked shadows fit them all |
| `rider.cpp`, `thin-rider.mjs` | The rider: every garment with its own folds, tied to seventeen bones. Built with `-DSKI` he stands on skis |
| `pack.py` | Packs all of it into `page/data` |

| Page module | What is in it |
| --- | --- |
| `shaders.js`, `draw.js`, `gl.js` | Snow, stone, haze, shadows, tracks, glow and film tone |
| `world.js`, `things.js`, `tracks.js` | Heights and the line of the run, the stones, old tracks |
| `rider.js`, `pose.js`, `pose-ski.js` | His cloth and gear, and how he holds himself on a board and on skis |
| `game.js`, `fx.js`, `sound.js`, `main.js` | Riding, tricks, camera, powder, sound, screens |

Building the data again needs g++ with OpenMP, Python with numpy and Pillow, and the npm packages `meshoptimizer` and
`aframe-enviropacks` (for the scans below).

## Tests

`test/ride.js` lets a pilot ride the run and takes pictures, or, with `clumsy`, somebody who leans on random keys, which is how
the can't-fall mode is checked. `test/play.js` opens the real page and presses real keys.
Both need Playwright. They were run on a software renderer, so they say nothing about frame rate on a real graphics card.

## Credits

Snow and rock surface scans, all CC0: Snow003 and Snow004 from ambientCG, rock_05 and sandstone_cracks from Poly Haven.
Everything else, the mountain, the sky, the stones, the rider and the sounds, is made by the code in this folder.
