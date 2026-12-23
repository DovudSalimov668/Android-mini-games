#!/bin/bash
# build the mountain and look at it from above
S=${1:?scratch}; H=$(cd "$(dirname "$0")"&&pwd); cd $S
g++ -O3 -march=native -fopenmp -std=c++17 $H/world.cpp -o world || exit 1
(./world big out && ./world far out && ./world near out) 2>&1 | tail -3
python3 $H/shade.py out/far_h.f32 2048 10 shots/far.png out/far_s.f32 & python3 $H/shade.py out/near_h.f32 2048 2 shots/near.png out/near_s.f32; wait
python3 -c "
from PIL import Image
a=Image.open('shots/far.png').resize((900,900));b=Image.open('shots/near.png').resize((900,900));c=Image.new('RGB',(1800,900));c.paste(a,(0,0));c.paste(b,(900,0));c.save('shots/maps.jpg',quality=88)"
