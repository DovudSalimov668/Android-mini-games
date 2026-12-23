"""Records the soundtrack: scores -> MIDI -> FluidR3 GM (MIT) through FluidSynth -> seamless OGG loops.
Needs: fluidsynth, fluid-soundfont-gm, ffmpeg.   Usage: python3 render.py OUTPUT_DIR [track ...]"""
import os
import subprocess
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor

import songs

FONT = '/usr/share/sounds/sf2/FluidR3_GM.sf2'


def record(f, out):
    s = f()
    t = s.seconds()
    with tempfile.TemporaryDirectory() as d:
        mid, wav = d + '/a.mid', d + '/a.wav'
        s.midi(mid, 2)
        subprocess.run(['fluidsynth', '-ni', '-q', '-g', '0.42', '-r', '44100', '-o', 'synth.reverb.room-size=0.5', '-o', 'synth.reverb.level=0.35',
                        '-o', 'synth.chorus.level=0.6', '-o', 'synth.polyphony=512', '-F', wav, FONT, mid], check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        # The second time round carries the echoes of the first, so cutting there loops without a seam.
        # Then: remove rumble, tame peaks, add a little air, even out the loudness between tracks.
        probe = subprocess.run(['ffmpeg', '-hide_banner', '-ss', '%.4f' % t, '-t', '%.4f' % t, '-i', wav, '-af', 'highpass=f=38,ebur128', '-f', 'null', '-'], capture_output=True, text=True).stderr
        lufs = float([x for x in probe.split('\n') if ' I: ' in x][-1].split()[1])
        gain = -17.0 - lufs
        name = out + '/' + s.name + '.ogg'
        subprocess.run(['ffmpeg', '-y', '-v', 'error', '-ss', '%.4f' % t, '-t', '%.4f' % t, '-i', wav, '-af',
                        'highpass=f=38,treble=g=1.5:f=6000,volume=%.2fdB,alimiter=limit=0.89:attack=4:release=60:level=0' % gain,
                        '-ar', '32000', '-c:a', 'libvorbis', '-q:a', '0.8', '-metadata', 'title=' + s.name, name], check=True)
        return '%-20s %5.1f s  %6.1f LUFS before, gain %+5.1f dB  %4d KB' % (s.name, t, lufs, gain, os.path.getsize(name) // 1024)


if __name__ == '__main__':
    out, only = sys.argv[1], sys.argv[2:]
    os.makedirs(out, exist_ok=True)
    with ThreadPoolExecutor(4) as p:
        for line in p.map(lambda f: record(f, out), [f for f in songs.ALL if not only or f.__name__ in only]):
            print(line)
