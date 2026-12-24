"""Builds the sound effects from recordings. Sources (see CREDITS.md):
  sp:  /usr/share/sonic-pi/samples   CC0 recordings from freesound.org
  gc:  sounds of GCompris-qt that are CC0 or CC-BY (folder given on the command line)
  gm(): notes and noises of the FluidR3 GM instrument library, MIT
  an:  animal recordings, public domain or CC0 (optional folder, see CREDITS.md)
Usage: python3 effects.py GCOMPRIS_WAVS OUTPUT_DIR [ANIMALS_DIR [effect ...]]"""
import os
import subprocess
import sys
import tempfile

import numpy as np
from scipy import signal

from band import Song, DRUM

SR = 44100
GC, OUT = sys.argv[1], sys.argv[2]
AN = sys.argv[3] if len(sys.argv) > 3 else None
rng = np.random.default_rng(4)


def load(path):
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-ac', '1', '-ar', str(SR), '-f', 'f32le', '-'], capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.float32).astype(float)


def sp(name):
    return load('/usr/share/sonic-pi/samples/%s.flac' % name)


def gc(name):
    return load('%s/%s.wav' % (GC, name))


def gm(prog, text='C4:1', bpm=120, tail=.6, up=0, vel=110, drum=False, bend=None):
    """Plays a few notes on a sampled instrument."""
    s = Song('fx', bpm, 8)
    ch = 9 if drum else 0
    s.part(ch, prog, 127, 64, 15)
    end = s.mel(ch, 0, text, vel, up, gate=1) * 4 * 60 / bpm
    with tempfile.TemporaryDirectory() as d:
        s.midi(d + '/a.mid', 1)
        subprocess.run(['fluidsynth', '-ni', '-q', '-g', '0.7', '-r', str(SR), '-F', d + '/a.wav', '/usr/share/sounds/sf2/FluidR3_GM.sf2', d + '/a.mid'],
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        return load(d + '/a.wav')[:int((end + tail) * SR)]


def hit(*names, bpm=120, gap=.25, tail=.5, vel=115):
    """Drum-kit hits: names from band.DRUM, '-' rests."""
    inv = 'C C# D D# E F F# G G# A A# B'.split()
    text = ' '.join(('-' if n == '-' else '[' + ','.join('%s%d' % (inv[DRUM[q] % 12], DRUM[q] // 12 - 1) for q in n.split('+')) + ']') + ':%.3f' % gap for n in names)
    return gm(0, text, bpm, tail, vel=vel, drum=True)


# ---------------------------------------------------------------- shaping

def speed(x, k):
    """Plays x faster (k > 1, higher) or slower. k may be a curve."""
    if np.isscalar(k):
        return np.interp(np.arange(0, len(x) - 1, k), np.arange(len(x)), x)
    n = len(k)
    pos = np.cumsum(k)
    return np.interp(pos[pos < len(x) - 1], np.arange(len(x)), x)


def curve(sec, *pts):
    return np.interp(np.linspace(0, 1, int(sec * SR)), np.linspace(0, 1, len(pts)), pts)


def cut(x, a=0.0, b=None):
    return x[int(a * SR):None if b is None else int(b * SR)].copy()


def fade(x, out=.05, inn=.002):
    x = x.copy()
    i, o = min(len(x), int(inn * SR)), min(len(x), int(out * SR))
    x[:i] *= np.linspace(0, 1, i)
    x[-o:] *= np.linspace(1, 0, o) ** 1.6
    return x


def filt(x, kind, *f, order=2):
    return signal.sosfilt(signal.butter(order, f if len(f) > 1 else f[0], kind, fs=SR, output='sos'), x)


def formant(x, *peaks):
    """Mouth-like resonances: (frequency, bandwidth, gain)."""
    y = np.zeros(len(x))
    for f, bw, g in peaks:
        b, a = signal.iirpeak(f, f / bw, fs=SR)
        y += signal.lfilter(b, a, x) * g
    return y


def morph(x, first, last, parts=24):
    """Glides from one mouth shape to another."""
    n = len(x)
    y = np.zeros(n)
    hop = n // parts + 1
    win = np.hanning(hop * 2)
    for i in range(-1, parts + 1):
        a, b = i * hop, (i + 2) * hop
        lo, hi = max(0, a), min(n, b)
        if hi - lo < 8:
            continue
        k = min(1, max(0, (i + 1) / parts))
        seg = np.zeros(hi - lo)
        for (f0, w0, g0), (f1, w1, g1) in zip(first, last):
            f = f0 * (f1 / f0) ** k
            bb, aa = signal.iirpeak(f, f / (w0 + (w1 - w0) * k), fs=SR)
            pre = max(0, lo - 800)
            seg += signal.lfilter(bb, aa, x[pre:hi])[lo - pre:] * (g0 + (g1 - g0) * k)
        y[lo:hi] += seg * win[lo - a:hi - a]
    return y


def mix(*layers):
    """Layers are (sound, volume, start in seconds)."""
    n = max(int(s * SR) + len(x) for x, v, s in layers)
    y = np.zeros(n)
    for x, v, s in layers:
        a = int(s * SR)
        y[a:a + len(x)] += x / (np.max(np.abs(x)) + 1e-9) * v
    return y


def drive(x, k):
    return np.tanh(x / (np.max(np.abs(x)) + 1e-9) * k)


def noise(sec):
    return rng.standard_normal(int(sec * SR))


def env(sec, *pts):
    return curve(sec, *pts)


def shape(x, *pts):
    return x * np.interp(np.linspace(0, 1, len(x)), np.linspace(0, 1, len(pts)), pts)


def animal(name, fallback, a=0.0, b=None, k=1.0):
    p = AN and next((os.path.join(AN, f) for f in sorted(os.listdir(AN)) if f.startswith(name + '.')), None)
    return speed(cut(load(p), a, b), k) if p else fallback()


def reed(note, sec, prog=68):
    """A steady stretch of a real double-reed instrument, long enough to be bent into a voice."""
    x = cut(gm(prog, note + ':8', 120, .2), .25)
    return np.tile(x, 2)


# ---------------------------------------------------------------- animal voices shaped from wind instruments

def honk(k=1.0):
    base = mix((reed('A3', 1, 68), 1, 0), (reed('A3', 1, 59), .8, 0), (reed('A3', 1, 70), .5, 0))
    def one(sec, *bend):
        x = speed(base, curve(sec, *bend) * k)
        x = drive(x, 2.4)
        x = formant(x, (780, 160, 1), (1250, 200, 1.1), (2450, 380, .5)) + x * .1
        return shape(x, 0, 1, .95, .85, .5, 0)
    return mix((one(.17, 1.15, 1.7, 1.5), .8, 0), (one(.34, 1.3, 2.0, 1.75, 1.35), 1, .15))


def moo():
    base = mix((reed('A2', 1, 57), 1, 0), (reed('A2', 1, 70), .7, 0))
    x = speed(base, curve(1.25, .8, 1.12, 1.18, 1.1, .82) * (1 + .012 * np.sin(np.linspace(0, 48, int(1.25 * SR)))))
    x = morph(drive(x, 1.8), ((260, 90, 1.2), (700, 200, .15), (2100, 300, .05)), ((480, 130, 1.2), (900, 200, .6), (2300, 350, .12)))
    return shape(x, 0, .7, 1, 1, .9, .5, 0)


def baa(k=1.0):
    n = int(.75 * SR)
    t = np.arange(n) / SR
    x = speed(reed('D4', 1, 68), curve(.75, 1.05, 1.12, 1.06, .96) * k * (1 + .05 * np.sin(2 * np.pi * 8.5 * t)))
    n = len(x)
    x = x * (.55 + .45 * np.sin(2 * np.pi * 8.5 * np.arange(n) / SR))
    x = formant(drive(x, 2), (700, 160, 1), (1750, 240, .8), (2600, 300, .5)) + x * .08
    return shape(x, 0, 1, 1, .8, 0)


def meow():
    x = speed(reed('A4', 1, 68), curve(.62, .95, 1.3, 1.35, 1.15, .85))
    x = morph(drive(x, 1.5), ((380, 110, 1), (2300, 300, .7), (3100, 400, .3)), ((620, 140, 1), (1000, 200, .6), (2800, 400, .15)))
    return shape(x, 0, .6, 1, .95, .6, 0)


def bark():
    def one(k):
        x = speed(reed('C3', 1, 57), curve(.13, 1.5, 2.2, 1.2) * k)
        x = x / np.max(np.abs(x)) + noise(len(x) / SR + .001)[:len(x)] * .35
        x = formant(drive(x, 3), (620, 220, 1), (1150, 260, .9), (2500, 500, .35))
        return shape(x, 0, 1, .8, .25, 0)
    return mix((one(1), 1, 0), (one(1.06), .9, .24))


def ribbit():
    def one(k, sec):
        t = np.arange(int(sec * SR)) / SR
        buzz = signal.sawtooth(2 * np.pi * np.cumsum(curve(sec, 95, 125) * k) / SR)
        x = buzz * (.3 + .7 * (np.sin(2 * np.pi * 42 * t) > 0))
        return shape(formant(x, (520, 120, 1), (1350, 200, .8), (2300, 300, .3)), 0, 1, 1, 0)
    return mix((one(1, .12), .8, 0), (one(1.35, .2), 1, .15))


def quack():
    def one(k):
        x = speed(reed('E4', 1, 68), curve(.17, 1.25, 1.2, .95) * k)
        return shape(formant(drive(x, 4), (950, 180, 1), (1900, 240, .9), (3100, 400, .5)), 0, 1, .8, .5, 0)
    return mix((one(1), 1, 0), (one(.95), .85, .22))


def squeak():
    return mix((slide(.1, .9, 1.6), 1, 0), (slide(.11, 1.6, 1.1), .9, .11))


def cluck():
    def one(k):
        x = speed(reed('F4', 1, 70), curve(.07, 1.1, 1.6, 1) * k)
        return shape(formant(drive(x, 2), (900, 200, 1), (1700, 260, .7)), 0, 1, .4, 0)
    return mix((one(1), .7, 0), (one(1.05), .7, .13), (one(.98), .7, .26), (speed(one(1.5), .6), 1, .39))


def voice(note, *bend):
    """Happy syllable for a character: a recorded choir singer, bent."""
    x = speed(cut(gm(53, note + ':4', 120, .2), .12), curve(.26, *bend))
    x = morph(drive(x, 1.4), ((420, 120, 1), (900, 180, .5), (2500, 400, .2)), ((800, 160, 1), (1250, 200, .8), (2700, 400, .3)))
    return shape(x, 0, 1, .9, .5, 0)


def slide(sec, a, b, prog=78):
    return shape(speed(reed('C5', 1, prog), curve(sec, a, b)), 0, 1, 1, 0)


water = gc('canal_lock_2')
snow = gc('reversecount_0')

FX = [
    # name, loudness 0..1, recipe
    ('tap', .5, lambda: fade(cut(hit('wood1', tail=.12), 0, .1), .05)),
    ('pop', .75, lambda: fade(mix((speed(sp('elec_pop'), .8), 1, 0), (speed(sp('elec_blip2'), curve(.09, .7, 1.8)), .5, 0)), .03)),
    ('boing', .75, lambda: fade(mix((speed(sp('elec_twang'), curve(.5, .8, 1.5, 1.1, 1.35, 1.2)), 1, 0), (gm(108, 'C4:.4', 120, .2), .35, 0)), .15)),
    ('coin', .7, lambda: fade(cut(gc('money_0'), .05, .6), .2)),
    ('hit', .9, lambda: fade(mix((cut(sp('perc_impact2'), 0, .35), 1, 0), (cut(sp('drum_tom_mid_hard'), 0, .3), .7, 0)), .2)),
    ('lose', .75, lambda: mix((gm(57, 'G3:.6 F#3:.6 F3:.6', 150, .05), 1, 0), (speed(cut(gm(57, 'E3:3', 150, .2), .05), curve(.8, 1, .99, .96, .86)) * 1, 1, .72))),
    ('win', .8, lambda: mix((gm(61, '[C4,E4,G4]:.5 [C4,E4,G4]:.25 [E4,G4,C5]:1.6', 160, .25), 1, 0), (fade(cut(sp('drum_splash_hard'), 0, .9), .5), .35, .28))),
    ('tick', .45, lambda: fade(cut(hit('clave', tail=.1), 0, .07), .04)),
    ('honk', .95, lambda: fade(animal('goose', honk), .05)),
    ('splash', .85, lambda: fade(mix((shape(speed(cut(water, .3, 1.1), 1.15), 0, 1, .7, .45, .28, .15, .06, 0), 1, .02), (shape(speed(cut(water, 1.2, 1.5), .5), 1, .3, 0), .7, 0), (sp('elec_blup'), .4, .05)), .1)),
    ('whoosh', .5, lambda: fade(cut(speed(sp('perc_swoosh'), 1.2), .05, .42), .1)),
    ('boom', 1.0, lambda: fade(mix((cut(sp('bd_boom'), 0, 1.0), .8, 0), (cut(gm(127, 'C3:2', 120, .3), 0, 1.0), .9, 0), (cut(sp('perc_impact1'), 0, .6), .6, 0)), .45)),
    ('moo', .9, lambda: fade(animal('cow', moo), .12)),
    ('drum', .85, lambda: fade(mix((cut(sp('drum_tom_hi_hard'), 0, .4), 1, 0), (cut(hit('conga2'), 0, .3), .7, 0)), .2)),
    ('hat', .4, lambda: fade(cut(sp('drum_cymbal_closed'), 0, .12), .06)),
    ('buzz', .75, lambda: fade(mix((drive(gm(58, 'E2:.35', 120, .03), 3), 1, 0), (drive(gm(70, 'Bb2:.35', 120, .03), 2), .7, 0), (drive(gm(58, 'Eb2:.7', 120, .05), 3), 1, .2)), .08)),
    ('chomp', .85, lambda: fade(mix((cut(speed(snow, .9), .02, .22), 1, 0), (cut(speed(snow, 1.1), .1, .3), .8, .17), (sp('elec_pop'), .35, 0)), .06)),
    ('squeak', .55, lambda: fade(animal('mouse', squeak), .03)),
    ('bell', .65, lambda: fade(cut(speed(sp('perc_bell2'), 1.5), 0, 1.1), .8)),
    ('crash', .9, lambda: fade(mix((gc('scalesboard_0'), .9, 0), (speed(gc('scalesboard_0'), 1.45), .8, .07), (speed(gc('scalesboard_0'), 1.9), .7, .15), (cut(gm(8, '[C7,Eb7,F#7,B7]:.2 [D7,F7,A7]:.2', 160, .2)), .4, .05), (fade(cut(sp('drum_splash_soft'), 0, .7), .4), .5, 0)), .25)),
    ('chop', .85, lambda: fade(mix((cut(sp('perc_impact1'), 0, .18), .8, 0), (cut(hit('wood2'), 0, .15), 1, 0), (cut(sp('drum_snare_soft'), 0, .12), .35, 0)), .08)),
    ('note0', .8, lambda: fade(gm(12, 'G4:.5', 120, .45), .3)),
    ('note1', .8, lambda: fade(gm(12, 'B4:.5', 120, .45), .3)),
    ('note2', .8, lambda: fade(gm(12, 'D5:.5', 120, .45), .3)),
    ('note3', .8, lambda: fade(gm(12, 'G5:.5', 120, .45), .3)),
    ('count', .8, lambda: fade(mix((gm(47, 'G2:.4', 120, .3), 1, 0), (gm(12, 'G4:.3', 120, .3), .7, 0)), .25)),
    ('go', .95, lambda: fade(mix((gm(55, 'C4:.8', 120, .3), 1, 0), (cut(sp('drum_splash_hard'), 0, 1.0), .5, 0), (gm(47, 'C3:.6', 120, .3), .7, 0)), .5)),
    ('fanfare', .9, lambda: fade(mix((gm(61, '[C4,E4,G4]:.33 [C4,E4,G4]:.33 [C4,E4,G4]:.34 [C4,F4,A4]:1 [C4,E4,G4]:.67 [D4,F4,B4]:.33 [E4,G4,C5]:2.5', 138, .4), 1, 0),
                                      (gm(56, 'G5:.33 G5:.33 G5:.34 A5:1 G5:.67 B5:.33 C6:2.5', 138, .4), .8, 0), (cut(sp('drum_roll'), .4, 1.75), .35, 0), (cut(sp('drum_splash_hard'), 0, 1.5), .5, 1.3)), .7)),
    ('applause', .7, lambda: fade(cut(gm(126, '[C4,E4,G4]:7', 120, .1), .2, 3.2), 1.2, .15)),
    ('ui', .45, lambda: fade(gm(108, 'C6:.15', 120, .12), .08)),
    ('open', .55, lambda: fade(mix((cut(speed(sp('perc_swoosh'), .9), 0, .5), .6, 0), (gm(9, 'G5:.12 C6:.12 E6:.3', 130, .4), .7, .08)), .3)),
    ('jump', .5, lambda: slide(.16, .7, 1.35)),
    ('land', .55, lambda: fade(filt(cut(sp('perc_impact2'), 0, .16), 'low', 900), .1)),
    ('zap', .75, lambda: fade(shape(speed(cut(sp('glitch_perc1'), 0, .7), 1.6), 1, .9, .7, .8, .3, 0), .1)),
    ('power', .7, lambda: fade(mix((gm(46, 'C5:.1 E5:.1 G5:.1 B5:.1 C6:.1 E6:.1 G6:.4', 120, .5), 1, 0), (gm(9, 'C7:.3', 120, .5), .6, .3)), .4)),
    ('card', .6, lambda: fade(cut(gc('memory_0'), 0, .5), .1)),
    ('metal', .75, lambda: fade(gc('scalesboard_0'), .15)),
    ('arrow', .7, lambda: fade(cut(gc('target_0'), .72, 1.0), .1)),
    ('slide', .6, lambda: fade(cut(gc('align4_2players_0'), .1, .65), .12)),
    ('door', .7, lambda: fade(cut(gc('canal_lock_1'), 0, .55), .15)),
    ('bubble', .6, lambda: fade(cut(speed(sp('elec_blup'), 1.3), 0, .4), .15)),
    ('meow', .8, lambda: fade(animal('cat', meow), .06)),
    ('baa', .8, lambda: fade(animal('sheep', baa), .08)),
    ('bark', .8, lambda: fade(animal('dog', bark), .05)),
    ('ribbit', .75, lambda: fade(animal('frog', ribbit), .05)),
    ('caw', .75, lambda: fade(sp('misc_crow'), .08)),
    ('burp', .8, lambda: fade(sp('misc_burp'), .1)),
    ('quack', .8, lambda: fade(animal('duck', quack), .05)),
    ('cluck', .75, lambda: fade(animal('hen', cluck), .05)),
    ('whistle', .7, lambda: fade(mix((cut(hit('whistle', gap=1, tail=.1), 0, .5), 1, 0)), .08)),
    ('till', .75, lambda: fade(cut(sp('perc_till'), 0, 1.5), .5)),
    ('roll', .6, lambda: fade(cut(sp('drum_roll'), .3, 1.9), .15, .2)),
    ('hurry', .7, lambda: fade(gm(14, 'C6:.25 C6:.25 C6:.5', 130, .5), .4)),
    ('gong', .85, lambda: fade(mix((cut(gm(14, 'C3:4', 120, .5), 0, 1.6), .8, 0), (cut(sp('drum_cymbal_soft'), 0, .9), .5, 0), (cut(gm(116, 'C3:2', 120, .4), 0, 1.0), .9, 0)), .9)),
    ('engine', .6, lambda: fade(gc('traffic_0'), .1, .05)),
    ('step', .4, lambda: fade(cut(snow, .05, .2), .06)),
    ('voice0', .7, lambda: voice('E3', 1, 1.25, 1.5)),
    ('voice1', .7, lambda: voice('B3', 1, 1.3, 1.2)),
    ('voice2', .7, lambda: voice('G3', 1.2, 1, 1.45)),
    ('voice3', .7, lambda: voice('E4', 1, 1.35, 1.6)),
    ('shot', .8, lambda: fade(mix((cut(gm(127, 'C4:.5', 120, .1), 0, .3), 1, 0), (cut(sp('drum_snare_hard'), 0, .12), .6, 0), (cut(sp('bd_tek'), 0, .15), .7, 0)), .14)),
    ('shotgun', .95, lambda: fade(mix((cut(gm(127, 'C3:1', 120, .2), 0, .6), 1, 0), (cut(sp('drum_heavy_kick'), 0, .3), .9, 0), (cut(sp('sn_dolf'), 0, .3), .5, 0), (cut(gc('canal_lock_1'), 0, .18), .28, .34), (cut(gc('canal_lock_1'), .02, .16), .22, .5)), .2)),
    ('laser', .6, lambda: fade(shape(mix((speed(sp('elec_twip'), curve(.22, 2.2, .7)), 1, 0), (drive(speed(reed('C6', 1, 80), curve(.2, 2.1, .35)), 2), .7, 0)), 1, .8, .4, 0), .06)),
    ('rocket', .85, lambda: fade(mix((shape(filt(noise(.75), 'band', 180, 1900), 0, 1, .7, .45, .2, 0), 1, 0), (cut(speed(sp('ambi_dark_woosh'), 2.6), 0, .75), .9, 0), (cut(sp('bd_tek'), 0, .2), .6, 0)), .25)),
    ('growl', .8, lambda: fade(animal('growl', lambda: shape(speed(drive(sp('misc_burp'), 3), .6), 0, 1, .8, 0)), .15)),
    ('roar', 1.0, lambda: fade(mix((animal('roar', lambda: speed(drive(sp('misc_burp'), 3), .45), k=.62), 1, 0), (cut(sp('misc_cineboom'), 0, 1.8), .55, 0)), .6)),
    ('heal', .65, lambda: fade(gm(10, 'C6:.12 G6:.12 E7:.4', 130, .5), .4)),
    ('reload', .7, lambda: fade(mix((cut(gc('canal_lock_1'), 0, .12), 1, 0), (cut(hit('rim', tail=.1), 0, .1), .7, .02), (cut(speed(gc('canal_lock_1'), 1.5), 0, .12), .9, .16)), .06)),
    ('drift', .5, lambda: fade(shape(mix((filt(noise(.5), 'band', 880, 1220, order=4), 1, 0), (filt(noise(.5), 'band', 1900, 2450, order=4), .45, 0)), 0, 1, .9, .85, .6, 0), .15)),
    ('slash', .65, lambda: fade(mix((cut(speed(sp('perc_swoosh'), 1.7), .02, .3), 1, 0), (cut(speed(sp('perc_bell'), 3.2), 0, .22), .28, .05)), .1)),
    ('emp', .9, lambda: fade(mix((cut(speed(sp('ambi_dark_woosh'), 1.8), 0, 1.1), 1, 0), (speed(cut(sp('elec_fuzz_tom'), 0, .4), .5), .8, 0), (cut(speed(sp('ambi_glass_hum'), 2.5), 0, .9), .3, .05)), .5)),
    ('punch', .9, lambda: fade(mix((cut(sp('perc_impact1'), 0, .22), .9, 0), (cut(sp('bd_gas'), 0, .2), .9, 0), (cut(sp('perc_snap'), 0, .1), .5, 0), (cut(speed(sp('perc_swoosh'), 2), .05, .16), .3, 0)), .1)),
    ('sword', .7, lambda: fade(mix((cut(speed(sp('perc_swoosh'), 1.9), .02, .26), .9, 0), (cut(speed(gc('scalesboard_0'), 1.7), 0, .3), .6, .07), (cut(speed(sp('perc_bell'), 2.6), 0, .3), .3, .07)), .12)),
    ('dig', .8, lambda: fade(mix((cut(speed(snow, .7), .02, .26), 1, 0), (cut(sp('perc_impact2'), 0, .16), .7, 0), (cut(speed(snow, 1.2), .1, .26), .5, .12)), .08)),
    ('ball', .85, lambda: fade(mix((cut(sp('bd_tek'), 0, .16), 1, 0), (speed(cut(sp('drum_tom_mid_hard'), 0, .22), 1.5), .7, 0), (cut(sp('perc_snap'), 0, .06), .4, 0)), .08)),
    ('crowd', .8, lambda: fade(mix((cut(gm(126, '[C4,E4,G4,C5]:5', 120, .1), .1, 2.4), 1, 0), (morph(speed(cut(gm(52, '[G3,C4,D4,E4,G4]:4', 120, .2), .1), curve(1.6, .9, 1.12, 1.06, .92)),
                                                                                                     ((500, 160, 1), (900, 200, .6), (2400, 400, .2)), ((800, 200, 1), (1200, 240, .8), (2600, 500, .3))), .9, .05)), .9, .08)),
    ('plane', .6, lambda: fade(shape(mix((filt(drive(speed(gm(81, 'C2:2', 120, .1), curve(.9, 1, 1.12, 1.02, .82)), 2.5), 'low', 1500), 1, 0), (filt(noise(.9), 'band', 300, 1400), .35, 0)), 0, 1, .9, .5, 0), .2, .05)),
    ('build', .75, lambda: fade(mix((cut(hit('wood2'), 0, .14), 1, 0), (cut(sp('perc_impact1'), 0, .14), .6, 0), (cut(hit('wood2'), 0, .14), .9, .15), (cut(hit('wood1'), 0, .14), 1, .3), (cut(sp('perc_impact1'), 0, .2), .7, .3)), .1)),
    ('magic', .65, lambda: fade(mix((gm(46, 'E5:.07 G#5:.07 B5:.07 D6:.07 F#6:.07 A6:.07 C#7:.3', 120, .5), 1, 0), (cut(speed(sp('ambi_glass_hum'), curve(.9, 2, 3.2)), 0, .9), .6, 0), (gm(98, 'E6:.6', 120, .3), .5, .05)), .4)),
    ('chest', .8, lambda: fade(mix((cut(gc('canal_lock_1'), 0, .3), .9, 0), (gm(46, 'G4:.1 B4:.1 D5:.1 G5:.1 B5:.1 D6:.1 G6:.5', 120, .5), 1, .18), (cut(gc('money_0'), .05, .6), .6, .5), (gm(9, 'G6:.1 B6:.1 D7:.4', 120, .4), .5, .5)), .4)),
    ('levelup', .85, lambda: fade(mix((gm(61, '[C4,E4,G4]:.25 [C4,E4,G4]:.25 [F4,A4,C5]:.5 [G4,B4,D5]:.5 [C5,E5,G5]:1.5', 150, .4), 1, 0), (gm(9, 'C6:.25 E6:.25 A6:.5 B6:.5 C7:1', 150, .5), .7, 0), (cut(sp('drum_splash_hard'), 0, 1.0), .4, .6)), .5)),
]


def level(x, want):
    """Same perceived loudness for everything: the loudest 60 ms decide, a soft limiter protects the peaks."""
    x = filt(x - np.mean(x), 'high', 45)
    n = int(.06 * SR)
    y = filt(x, 'high', 250, order=1)
    e = np.sqrt(np.convolve(y ** 2, np.ones(n) / n, 'same')).max() if len(x) > n else np.sqrt(np.mean(y ** 2) + 1e-12)
    x = x / (e + 1e-9) * .26 * want
    return np.tanh(x * 1.05) * .93


if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    total = 0
    only = sys.argv[4:]
    for name, want, make in FX:
        if only and name not in only:
            continue
        x = level(make(), want)
        p = '%s/%s.ogg' % (OUT, name)
        subprocess.run(['ffmpeg', '-y', '-v', 'error', '-f', 'f32le', '-ar', str(SR), '-ac', '1', '-i', '-', '-ar', '32000', '-c:a', 'libvorbis', '-q:a', '2.5', p],
                       input=x.astype(np.float32).tobytes(), check=True)
        total += os.path.getsize(p)
        print('%-9s %.2f s  peak %.2f  %2d KB' % (name, len(x) / SR, np.max(np.abs(x)), os.path.getsize(p) // 1024))
    print(len(FX), 'effects', total // 1024, 'KB')
