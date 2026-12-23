"""A tiny music notation and MIDI writer, enough to score the soundtrack of Elbow Room.

Notes are written as text: "C5:.5 E5 G5:1 -:1" (pitch:length in beats, '-' is a rest, a missing
length repeats the last one, '|' is decoration, '!' accents, [C4,E4]:1 is a chord).
Drums are step strings, 16 steps to a bar: X loud, x normal, o soft, . silent.
"""
import random
import re
import struct

STEP = {'C': 0, 'D': 2, 'E': 4, 'F': 5, 'G': 7, 'A': 9, 'B': 11}
QUAL = {'': (0, 4, 7), 'm': (0, 3, 7), '7': (0, 4, 7, 10), 'm7': (0, 3, 7, 10), 'M7': (0, 4, 7, 11), '6': (0, 4, 7, 9), 'm6': (0, 3, 7, 9),
        '9': (0, 4, 10, 14), 'm9': (0, 3, 10, 14), 'dim': (0, 3, 6), 'dim7': (0, 3, 6, 9), 'sus': (0, 5, 7), 'aug': (0, 4, 8), '5': (0, 7), 'M9': (0, 4, 11, 14),
        'm7b5': (0, 3, 6, 10)}
DRUM = dict(kick=36, snare=38, rim=37, clap=39, hat=42, pedal=44, open=46, crash=49, ride=51, bell=53, splash=55, tom1=50, tom2=47, tom3=43, tom4=41,
            tamb=54, cow=56, conga1=62, conga2=63, conga3=64, bongo1=60, bongo2=61, shaker=70, maracas=70, guiro=73, clave=75, wood1=76, wood2=77, tri=81,
            agogo1=67, agogo2=68, timb=65, vibra=58, whistle=72, cabasa=69, sleigh=83)


def pitch(name):
    m = re.match(r'([A-G])([#b]*)(-?\d)$', name)
    if not m:
        raise ValueError('bad note ' + name)
    return STEP[m[1]] + m[2].count('#') - m[2].count('b') + (int(m[3]) + 1) * 12


def chord(name):
    m = re.match(r'([A-G][#b]?)([^/]*)(?:/([A-G][#b]?))?$', name)
    root = pitch(m[1] + '0') % 12
    bass = pitch(m[3] + '0') % 12 if m[3] else root
    return root, bass, [(root + i) % 12 for i in QUAL[m[2]]]


class Song:
    def __init__(self, name, bpm, bars, meter=4, swing=0.0, seed=1):
        self.name, self.bpm, self.bars, self.meter, self.swing = name, bpm, bars, meter, swing
        self.beats = bars * meter
        self.ev = {}
        self.ch = {}
        self.tempo = [(0, bpm)]
        self.rnd = random.Random(seed)
        self.warn = []

    def part(self, ch, prog, vol=90, pan=64, rev=40, cho=0):
        self.ch[ch] = (prog, vol, pan, rev, cho)
        self.ev.setdefault(ch, [])
        return ch

    def put(self, ch, at, dur, p, vel):
        # Off-beat eighths move back when the tune swings.
        if self.swing and abs(at % 1 - .5) < .01:
            at += self.swing
            dur = max(.1, dur - self.swing)
        self.ev[ch].append((max(0, at), dur, int(p), max(1, min(127, int(vel)))))

    def mel(self, ch, bar, text, vel=92, up=0, gate=.92, double=None):
        """Writes a melody from the given bar on; returns the bar after it."""
        at, last = bar * self.meter, 1.0
        for tok in text.replace('|', ' | ').split():
            if tok == '|':
                if abs(at / self.meter - round(at / self.meter)) > 1e-6:
                    self.warn.append('channel %d: bar line at beat %.2f (bar %.2f)' % (ch, at, at / self.meter))
                continue
            acc = tok.endswith('!')
            tok = tok.rstrip('!')
            body, _, ln = tok.partition(':') if not tok.startswith('[') else (tok[:tok.index(']') + 1], '', tok[tok.index(']') + 2:])
            last = float(ln) if ln else last
            if body != '-':
                for q in body.strip('[]').split(','):
                    v = vel + (14 if acc else 0) + (4 if at % 1 == 0 else 0) + self.rnd.randint(-5, 5)
                    self.put(ch, at + self.rnd.uniform(-.008, .008), last * gate, pitch(q) + up, v)
                    if double is not None:
                        self.put(double[0], at + self.rnd.uniform(-.008, .008), last * gate, pitch(q) + up + double[1], v - 12)
            at += last
        return at / self.meter

    def drums(self, bar, bars, vel=96, **pat):
        self.ev.setdefault(9, [])
        self.ch.setdefault(9, (0, 116, 64, 30, 0))
        step = .25
        for name, s in pat.items():
            s = s.replace(' ', '').replace('|', '')
            per = self.meter * 4
            for i in range(bars * per):
                c = s[i % len(s)]
                if c == '.':
                    continue
                v = {'X': 1.18, 'x': 1, 'o': .62, 'g': .4}[c] * vel * {'hat': .72, 'ride': .7, 'shaker': .7, 'open': .8, 'crash': .95, 'tamb': .7}.get(name, 1)
                self.put(9, bar * self.meter + i * step + (0 if name in ('kick', 'snare') else self.rnd.uniform(-.006, .006)), .2, DRUM[name], v + self.rnd.randint(-6, 6))

    def comp(self, ch, bar, prog, rhythm, vel=70, lo=55, gate=.8, spread=0.0):
        """Chord comping. prog: "C:4 Am:4 ...", rhythm: 16-step string per bar ('x' stab, '-' hold)."""
        at, prev = bar * self.meter, None
        rhythm = rhythm.replace(' ', '')
        for tok in prog.split():
            if tok == '|':
                continue
            nm, ln = tok.split(':')
            ln = float(ln)
            _, _, tones = chord(nm)
            best = None
            for inv in range(len(tones)):
                v, p = [], lo - 1
                for t in tones[inv:] + tones[:inv]:
                    p += 1
                    while p % 12 != t:
                        p += 1
                    v.append(p)
                mid = sum(v) / len(v)
                cost = abs(mid - (prev if prev else lo + 7))
                if best is None or cost < best[0]:
                    best = (cost, v, mid)
            prev = best[2]
            i = 0
            n = int(ln * 4)
            while i < n:
                c = rhythm[int((at * 4 + i)) % len(rhythm)]
                if c in 'xXo':
                    j = i + 1
                    while j < n and rhythm[int((at * 4 + j)) % len(rhythm)] == '-':
                        j += 1
                    for k, p in enumerate(best[1]):
                        self.put(ch, at + i / 4 + k * spread + self.rnd.uniform(-.006, .006), (j - i) / 4 * gate, p,
                                 vel * {'x': 1, 'X': 1.2, 'o': .65}[c] + self.rnd.randint(-4, 4))
                    i = j
                else:
                    i += 1
            at += ln
        return at / self.meter

    def bass(self, ch, bar, prog, pattern, vel=96, octave=2, gate=.85):
        """pattern: tokens per bar such as "R:.5 5:.5 R8:.5 3:.5": chord degrees R,3,5,7,R8,and L (leading note into the next chord)."""
        toks = [t.split(':') for t in pattern.split()]
        seq = [t.split(':') for t in prog.split() if t != '|']
        at = bar * self.meter
        for k, (nm, ln) in enumerate(seq):
            root, bs, tones = chord(nm)
            nxt = chord(seq[(k + 1) % len(seq)][0])[1]
            base = 12 * (octave + 1) + bs
            if bs > 7:
                base -= 12
            rootp = 12 * (octave + 1) + root - (12 if root > 7 else 0)
            t, end, i = 0.0, float(ln), 0
            while t < end - 1e-6:
                d, l = toks[i % len(toks)]
                l = min(float(l), end - t)
                p = None
                if d == 'R':
                    p = base
                elif d == 'R8':
                    p = base + 12
                elif d == '5':
                    p = rootp + (tones[2] - root) % 12 if len(tones) > 2 else rootp + 7
                elif d == '3':
                    p = rootp + (tones[1] - root) % 12
                elif d == '7':
                    p = rootp + 10
                elif d == '6':
                    p = rootp + 9
                elif d == 'L':
                    q = 12 * (octave + 1) + nxt - (12 if nxt > 7 else 0)
                    p = q - 1 if self.rnd.random() < .6 else q + 1
                if p is not None:
                    self.put(ch, at + t, l * gate, p, vel + self.rnd.randint(-6, 6))
                t += l
                i += 1
            at += end
        return at / self.meter

    def arp(self, ch, bar, prog, order, step=.25, vel=74, lo=60, gate=.7):
        at = bar * self.meter
        for tok in prog.split():
            if tok == '|':
                continue
            nm, ln = tok.split(':')
            _, _, tones = chord(nm)
            notes, p = [], lo - 1
            for o in range(3):
                for t in tones:
                    p += 1
                    while p % 12 != t:
                        p += 1
                    notes.append(p)
            for i in range(int(float(ln) / step)):
                self.put(ch, at + i * step, step * gate, notes[order[i % len(order)]], vel + (8 if i % 4 == 0 else 0) + self.rnd.randint(-4, 4))
            at += float(ln)
        return at / self.meter

    # ---------------------------------------------------------------- MIDI

    def seconds(self):
        s, t = 0.0, sorted(self.tempo) + [(self.beats, 0)]
        for (b0, q), (b1, _) in zip(t, t[1:]):
            s += (b1 - b0) * 60 / q
        return s

    def midi(self, path, loops=2):
        ppq = 480

        def var(n):
            out = [n & 127]
            n >>= 7
            while n:
                out.insert(0, n & 127 | 128)
                n >>= 7
            return bytes(out)

        def track(events):
            events.sort(key=lambda e: (e[0], e[1]))
            data, last = b'', 0
            for t, _, b in events:
                data += var(t - last) + b
                last = t
            data += var(0) + b'\xff\x2f\x00'
            return b'MTrk' + struct.pack('>I', len(data)) + data

        tr = [track([(int((b + k * self.beats) * ppq), 0, b'\xff\x51\x03' + struct.pack('>I', int(6e7 / q))[1:]) for k in range(loops) for b, q in self.tempo])]
        for ch, (prog, vol, pan, rev, cho) in self.ch.items():
            e = [(0, 0, bytes([0xC0 | ch, prog]))] + [(0, 0, bytes([0xB0 | ch, c, v])) for c, v in ((7, vol), (10, pan), (91, rev), (93, cho))]
            for k in range(loops):
                for at, dur, p, v in self.ev.get(ch, []):
                    a = int((at + k * self.beats) * ppq)
                    e.append((a, 2, bytes([0x90 | ch, p, v])))
                    e.append((a + max(20, int(dur * ppq)), 1, bytes([0x80 | ch, p, 0])))
            tr.append(track(e))
        with open(path, 'wb') as f:
            f.write(b'MThd' + struct.pack('>IHHH', 6, 1, len(tr), ppq) + b''.join(tr))
