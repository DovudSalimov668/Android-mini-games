# Cold Smoke

A run down one long mountain above a sea of clouds, on a snowboard or on skis, with near-photographic snow, rock and light.
Plain JavaScript modules and WebGL 2, no build step, and no libraries but one small decoder. Everything the page needs is in `page/` (36 MB, of which
one visit loads 20, and free roam 7 more).

## Play it here

```bash
npx --yes serve cold-smoke/page
```

Arrows or WASD carve, tuck and brake. Hold Space and let go to jump. In the air the arrows spin and flip, Space grabs.
P or Esc pauses, R starts over, M mutes. There is code for a gamepad and for touch.

On the title screen you choose:

- **Ride**: snowboard or skis.
- **Mode**: normal, avalanche (a wall of snow hunts you down the whole run, C looks back), free roam, or can't fall, where every landing is a good one, stones give way and the mountain keeps you on the run.
  Its best results are kept apart from the normal ones.
- **Sky**: clear, evening, night with northern lights, or snowfall.

## Customise

The Customise button on the title screen and in the pause menu, or L in free roam, opens a screen where everything can be changed while
he stands, walks, rides, flies or drives in front of you. All of it is free, and is kept.

- **Character**: 33 to choose from, by their pictures. People (the rider, a woman and a man in a suit, a ranger, a king, a pirate and others),
  animals (fox, wolf, husky, shiba, pug, stag, deer, frog), creatures (yeti, snowman, ninja, dragon, zombie, robot and others), or a 3D model of
  your own (below). Each is a file of its own that is loaded when it is chosen.
- **Clothes**: a colour for the jacket, shoulders, trousers, gloves and boots, any colour at all, and twelve patterns.
- **Head**: helmet or one of ten hats, goggles, face mask. **Extras**: a scarf or a cape that moves in the wind, the backpack.
- **Body**: name, height from 71 cm to 3.20 m, build, and seven ways of walking.
- **Board and skis, paraglider, snowmobile**: ten designs for the board, thirteen for the wing, paint, and a light under the machine.
- **Game**: the sky, how far the camera stands, field of view, mouse, texts and map on or off. For free roam also high jumps or a jump as on
  the moon, running like a superhero, and rocket engines.
- Three outfits can be kept, and one button makes up a new one.

### A character of your own

*Add your own 3D model*, or drop a file anywhere on the page. GLB, VRM, glTF, FBX and OBJ are read in the browser; the file is kept in
this browser (IndexedDB) and sent nowhere. What happens then:

- **With a skeleton**: its arms, legs and back are found whatever the bones are called (`rig.js` knows Mixamo, VRoid and VRM, Blender,
  3ds Max, Unreal, Japanese and plain names, and falls back on where the bones lie). They are matched to the seventeen bones of the rider,
  with the model's own proportions, so it walks, rides, skis, flies, drives and chops like him. Flat hands close a little.
- **Without one**: crotch, neck, shoulders and hands are looked for in the shape, and a skeleton is made from them. On seven test characters
  its joints lay 2 to 5 % of the height away from the real ones.
- **Four legs**: it trots. Front and back legs are known by their names, too. **Anything else** hops along like a toy.

If a model stands the wrong way it can be turned, tipped over, or told to move like a person or a toy. FBX files and files packed with Draco
need a decoder, which is fetched from jsDelivr (three.js 0.186.1) only then.

## Free roam

An open world of two mountains with a sea of clouds between them. A camp of log houses lies at the foot of the run, four huts stand higher
up, and people live there. A cable car goes from the camp over the clouds to the second mountain.

**The second mountain**, drawn as finely as the first (4 km by 4 km at two metres to a point):

- *Highgate*, a town of flat roofs, a rope bridge, a water tower and a crane; *The Wall*, a cliff of 325 m; *Mirror Lake* under the peak;
  *The Mast* on the highest point, 48 m of ladder.
- Two hot-air balloons, one there and one at the camp: climb in, fly up, step out whenever you like.
- Two lines to slide down, one from the crane, one 1.6 km long from the top of the mast.

**What a body can do**

- *Parkour*: Shift runs over crates and low walls by itself. Space at a wall runs up it and grabs the edge, Space along a wall runs along
  it, Space again jumps off. On an edge he hangs, moves sideways, climbs up or lets go. C slides, downhill for as long as it goes down.
  C or Space just before landing rolls, which saves falls of up to 30 m. Roofs, containers and boulders can be stood on.
- *Rope*: Q throws a hook at anything within 75 m, a wall, a tree, a rock, a cable. Swing, Space pulls up, C lets out, Q lets go. On the
  board or on skis the rope pulls him forward.
- *Cables*: E hangs on, also on those of the cable car. S brakes.
- *Free fall* begins by itself on a long fall: W dives head first (270 km/h), S slows, Space spreads a wingsuit, V opens the paraglider.
  Flying close past the snow pays. If he forgets to open his wing, the pack does it.
- *Slow motion*: Z, for seven seconds, then it fills up again.
- *First person*: O, or the eye on a phone, looks through his own eyes, on foot, on the board, driving, flying and on the run.
- *Map*: M shows both mountains. Click a place to go there or to jump from the sky above it, or put a mark of your own anywhere.

And on both mountains:

- Walk, run and jump; take a snowmobile and drive anywhere; strap in and ride from wherever you stand.
- B puts on the snowboard, N the skis, anywhere outside.
- The lodge can be entered: a fire, darts, soup, and a counter where money buys a tuned engine, race wax, a patrol scanner,
  fireworks and a golden snowmobile.
- No laws: the patrol is off unless you switch it on in the pause menu. Every hut opens, cliffs can be climbed, and the land goes on
  for kilometres, also under the clouds.
- Any tree can be felled: E, then a click when the mark is in the light. Logs are sold to Ivar, split against the clock, or built with.
- T builds: floors, walls, windows, doors, roofs, stairs, ramps, a big jump, fires, lamps, snowmobiles. Pieces snap together, carry
  whoever walks, drives or rides over them, and are still there next time.
- A paraglider is in the backpack: V opens it on any slope, on foot, on skis or on the board, and in the air. W dives, S slows,
  Space sinks straight down. Air rises along slopes and where birds circle. Flying low and fast pays.
- Eleven jobs, marked by yellow light, pay money. Among them post by air through nine rings, a race against three snowmobiles, a run over the
  roofs against the clock, rings to fall through, and a lamp to change on top of the mast.
- A forest of snow-laden spruces. Hit a trunk and the snow comes down.
- Animals: a dog at the camp, one at the Cloud hut and one in Highgate come along once they have been patted. Foxes, wolves and a stag with his
  deer keep their distance and run when somebody comes too close.
- A yeti lives in the wood below the Cloud hut. He throws snowballs back, runs from engines, and becomes a friend for a soup. The patrol comes when you take what is not yours or knock people over: get far
  away from it, or hide underground, until the stars go out.
- Up the slope above the camp, by the blue light, a steel door leads into a bunker (blue dot on the map, or use the pause menu): break its code, repair the generator, watch the cameras, tune the
  radio, play the arcade machine.
- Small things: sit by the fire, look through the telescope, switch the lights, knock on doors, talk, build and break snowmen,
  practise with snowballs, sleep until the sky has changed.

W A S D moves and drives, the mouse looks round, Shift runs, Space jumps and climbs, C slides, rolls or walks slowly, Q is the rope, Z slow motion,
M the map, L opens Customise, E uses, F or a click throws, H is the horn, R the radio, G a firework. On a gamepad the stick clicks are slow motion and
rope, the triggers duck and run, and Back opens the map.

## How the picture is made

Most of the look is worked out beforehand by the programs in `bake/`, so that the browser only has to light and draw it.

| Program | What it makes |
| --- | --- |
| `world.cpp` | Both mountains: ridges cut by running water, crags, then snow that falls and slides until it lies still |
| `rocks.cpp`, `thin.mjs` | Seven sculpted stones, 239 of them placed along the run, each with its own baked light |
| `light.cpp` | Sun and open sky for every point of the ground |
| `sky.cpp` | The sky, high cloud, the cloud sea and the far ranges, as one picture for each of the four skies. The sun, or the moon, always stands in the same place, so the baked shadows fit them all |
| `rider.cpp`, `thin-rider.mjs` | The rider: every garment with its own folds, tied to seventeen bones. Built with `-DSKI` he stands on skis |
| `props.cpp`, `thin-props.mjs` | Log houses, the snowmobile, the bunker inside and out, the town, cable car, crane and balloons, and small things |
| `pack.py` | Packs all of it into `page/data` |
| `cast.py`, `cards.js`, `cards.py` | Slims the characters made by others; takes their portraits on the mountain; puts these on one sheet |

| Page module | What is in it |
| --- | --- |
| `shaders.js`, `draw.js`, `gl.js` | Snow, stone, haze, shadows, tracks, glow and film tone |
| `world.js`, `things.js`, `tracks.js` | Heights and the line of the run, the stones, old tracks |
| `rider.js`, `pose.js`, `pose-ski.js` | His cloth and gear, and how he holds himself on a board and on skis |
| `roam.js`, `town.js`, `places.js`, `games.js`, `map.js`, `props.js`, `pose-foot.js` | Free roam: people, machines, patrol and jobs; the camp; the bunker and small things to do; the small games; the map |
| `look.js`, `stage.js`, `cloth.js` | Everything that can be chosen, and the screen for it; where he stands meanwhile; the cape and the scarf |
| `model.js`, `rig.js`, `own.js` | Reading a character file; finding or making its skeleton; drawing it, moving it, keeping it |
| `wild.js` | The animals, and the people of Highgate |
| `meshopt.js` | The decoder of meshoptimizer (MIT licence, Arseny Kapoulkine), for packed GLB files |
| `avalanche.js` | The wall of snow |
| `yeti.js` | What the yeti does |
| `wood.js`, `make.js` | The axe, falling trees and the splitting block; building |
| `fly.js`, `wing.js` | How the paraglider flies; the cloth, its lines, rings and birds |
| `south.js`, `blocks.js`, `cords.js`, `atlas.js` | The second mountain: town, cable car, balloons, mast, lake, jobs; what can be stood on; ropes, cables, ice and the wingsuit's cloth; the big map |
| `moves.js`, `pose-free.js` | Parkour, rope, cables, free fall, slow motion; how he holds himself meanwhile |
| `eyes.js` | The view through his own eyes |
| `game.js`, `fx.js`, `sound.js`, `main.js` | Riding, tricks, camera, powder, sound, screens |

Building the data again needs g++ with OpenMP, Python with numpy and Pillow, and the npm packages `meshoptimizer` and
`aframe-enviropacks` (for the scans below).

What cannot be seen is not drawn. Besides everything outside the view, the hills themselves cover ground, stones, houses and
people (`horizon` in `draw.js`), and nobody out of sight moves his limbs. `test/hidden.js` draws eleven views with and without
this and compares them: no pixel differs.

## Tests

`test/ride.js` lets a pilot ride the run and takes pictures, or, with `clumsy`, somebody who leans on random keys, which is how
the can't-fall mode is checked. `test/play.js` opens the real page and presses real keys.
`test/roam.js` plays free
roam: every job, a chase, an arrest, and everything in the bunker. `test/moves.js` films the movements of
the body frame by frame, `test/gait.js` measures them (`prompts/movement.md` says what they have to reach), `test/cost.js` counts what a picture costs,
`test/abilities.js` plays every new ability, the three jobs of the second mountain and the map, and checks that no limb jumps between two
pictures, `test/view.js` takes pictures from anywhere,
`test/adapt.js` plays seven kinds of machines to the part that adapts the size of the picture (a smaller picture is kept only if it makes the
game quicker; a phone that saves power shows 30 pictures a second whatever is in them),
`test/eyes.js` taps the eye on a phone, upright and on its side,
`test/phone.js` taps the buttons on a phone screen, `test/custom.js` clicks through the Customise screen and checks every rule,
`test/mirror.js` photographs it. `test/rig.js` says which bones it finds in a character file, `test/own.js` brings files into the real page and
plays with them. Some of the characters used for this may not be passed on and are not in this repository. All need Playwright. They were run on a software renderer, so they say nothing about frame rate on a real graphics card.

## Credits

Snow, rock and wood surface scans, all CC0: Snow003, Snow004 and Wood027 from ambientCG, rock_05 and sandstone_cracks from
Poly Haven.
Characters: a woman and a man in a suit from Microsoft Rocketbox (MIT); the fox by PixelMannen, tomkranis, AsoboStudio and scurest (CC BY 4.0);
Ren, made with VRoid Studio (free to share); 24 characters and animals by Quaternius and 2 by Kenney (CC0). The full terms are in
`page/data/cast/LICENSES.txt`.

Everything else, the mountain, the sky, the stones, the rider, the yeti and the sounds, is made by the code in this folder.
