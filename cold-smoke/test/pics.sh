#!/bin/bash
# pics.sh scratch name '[places]' : pictures joined into one sheet
H=$(cd "$(dirname "$0")"&&pwd); S=$1; cd $H; rm -f $S/shots/$2[0-9]*.png
node look.js $S/shots/$2 "$3" ${4:-1280} ${5:-720} | grep -v 'LOG \[' ; python3 $S/tools/join.py $S/shots/$2.jpg ${6:-1000} $S/shots/$2[0-9]*.png
