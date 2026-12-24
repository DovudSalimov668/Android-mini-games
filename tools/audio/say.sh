#!/bin/bash
# Speaks the English words of the School with Flite (apt install flite vorbis-tools ffmpeg).
# usage: say.sh lines.txt   one line per file: "file name<TAB>text"; see English.spoken() and Voice.file()
set -e
out="$(cd "$(dirname "$0")/../.." && pwd)/app/src/main/assets/say"
mkdir -p "$out"
export out
one() {
    IFS=$'\t' read -r name text <<< "$1"
    w=$(mktemp --suffix=.wav)
    flite -voice slt --setf duration_stretch=1.12 -t "$text" -o "$w"
    ffmpeg -v error -y -i "$w" -af "silenceremove=start_periods=1:start_threshold=-45dB,highpass=f=80,loudnorm=I=-16:TP=-1.5,aresample=22050,apad=pad_dur=0.08" -ac 1 -c:a libvorbis -q:a 1 "$out/$name.ogg"
    rm "$w"
}
export -f one
tr '\n' '\0' < "$1" | xargs -0 -P 4 -I{} bash -c 'one "$1"' _ {}
