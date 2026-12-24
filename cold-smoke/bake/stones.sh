#!/bin/bash
# stones.sh scratch : shapes, places, light, packed for the page
S=$1; H=$(cd "$(dirname "$0")"&&pwd); D=$H/../page/data; cd $H; set -e
if [ "$2" != nocarve ]; then (cd $S && ./rocks shapes out >/dev/null); node thin.mjs $S/out $S/mo/package thin; fi
(cd $S && ./rocks place out && ./light near out && ./rocks light out); cp $S/out/town.json $D/town.json
export WEBPQ=${WEBPQ:-0}; cp $D/world.json $S/t1/; node thin.mjs $S/out $S/mo/package pack $D & python3 pack.py $S/out $S/t1 nearlight >/dev/null & cp $D/world.json $S/t3.json; python3 pack.py $S/out $D land > /dev/null & wait; cp $S/t1/near_*.webp $D/
