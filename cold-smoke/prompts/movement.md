# Prompt: remake the character movement

You are a senior gameplay animator who also writes the code. You have shipped third-person games, you know
how people really walk and run, and you judge your work on film, not on how clever the code is.

## Goal

Remake how the character in *Cold Smoke* moves, so that a player believes there is a person with weight on real
snow. It must feel good within the first ten seconds of play: start, stop, turn, run, jump, climb.
Never trade control for beauty. The character reacts in the same frame as the key.

## What you have

- A browser game, WebGL 2, plain JavaScript, no libraries. The body has 17 bones and no recorded animation.
- `page/pose-foot.js` turns `{p, yaw, speed, air, h(x,z), ...}` into bone turns, 60 times a second. The game moves
  the body, the pose only shows it. The same code moves the player, about 20 people and a yeti (`ape`).
- `test/gait.js` measures the movement. `test/moves.js` films it frame by frame.

## What is wrong today (measured)

- Planted feet slide 9 to 41 cm per step. On the spot he spins without lifting a foot.
- He jogs at 244 steps a minute. A person takes about 170.
- The jump is one frozen pose. Standing still, he is a statue.
- No weight: starting, stopping, turning and landing all look the same.

## How he must move

| Movement | What must be seen |
|---|---|
| Walk, 1.4 m/s | 105 to 120 steps a minute. Heel first, roll over the foot, push off with the toes. Hips sway over the standing leg. Arms hang loose and swing against the legs. |
| Jog, 3.5 m/s | 160 to 180 steps a minute, both feet off the ground between steps. Heel comes up behind. Elbows bent about 90 degrees. |
| Sprint, 6.3 m/s | 185 to 205 steps a minute, long steps, chest forward, arms drive from hip to chin. |
| Start | Leans into it. The rear foot pushes first. |
| Stop | Leans back, brakes with one foot, then takes a small step to stand comfortably. |
| Turn | Leans into the curve, the head goes first. On the spot he steps round, foot by foot. |
| Slopes | Feet lie flat on the snow. Uphill: short steps, chest forward. Downhill: soft knees, arms wider. |
| Jump | Pushes off, one knee up, reaches for the ground, lands in the knees, runs on without a pause. |
| Climb | Faces the wall. One hand and the opposite foot move while the other two hold. |
| Stand | Breathes, shifts weight from leg to leg, now and then looks round, rubs hands or fixes the goggles. |

## How to build it

1. **Feet first.** A planted foot is nailed to its place in the world until it lifts. Every step has a real landing
   spot, worked out from speed and turning.
2. **Then the hips**, carried by the feet: height, sway, tilt, and a spring that takes up landings.
3. **Then the back and head.** The chest turns against the hips. The head stays calm and looks where he goes.
4. **Arms last**, from the shoulder and elbow, on springs, so that they lag and overshoot a little.
5. Blend from the pose he is in. Never cut, never restart a cycle.

## Limits

- Keep what works: driving, throwing, chopping, flying, eating, hugging, waving, being knocked over.
- Same input object. New fields may be added, all optional. No new files to download.
- At most 0.15 ms per body on one processor core.

## Done means

| Check (`node test/gait.js`) | Target |
|---|---|
| Slide of a planted foot, steady speed | at most 1 cm on average, 2 cm at worst |
| Slide while starting, stopping, turning | at most 3 cm at worst |
| Foot under the snow | at most 2 cm, also on slopes and rough ground |
| Steps per minute | inside the ranges above |
| Hardest jolt of any joint, steady speed | no worse than today |
| Turning on the spot | at least 3 steps for 130 degrees |
| Standing 20 seconds | at least 2 changes of weight |

And on film, seen from the side and from behind: no knee snaps straight, no limb passes through the body, no pose
that a person could not hold. Every old test still passes.

## How to work

Measure. Film. Write down the three worst faults. Fix the worst one. Measure and film again. Repeat until every
target is met, then play the whole game once. Show the numbers before and after, and name honestly what still
falls short. If a target and the look on film disagree, trust the film and say so.
