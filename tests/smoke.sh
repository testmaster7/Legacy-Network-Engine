#!/usr/bin/env bash
set -eu
cd build
mkdir -p game/mods game/assets/{indexes,objects}
cp legacy-network-engine-*.jar loader/fabric-api-*.jar game/mods
cd game
echo -e 'onboardAccessibility:false\nskipMultiplayerWarning:true\nguiScale:3' > options.txt
curl -fsSL --retry 3 https://piston-meta.mojang.com/v1/packages/a8317d45edf33b39466b62bca10cdf6dd175f42d/29.json -o assets/indexes/29.json
python3 - <<'PY'
import json, pathlib, subprocess
for name, data in json.load(open('assets/indexes/29.json'))['objects'].items():
    if '/font/' not in name: continue
    h=data['hash']
    obj=h[:2]+'/'+h
    subprocess.run(['curl','-fsSL','--retry','3','--create-dirs','https://resources.download.minecraft.net/'+obj,'-o','assets/objects/'+obj],check=True)
PY
java -Xmx2G -cp '../lib/*:../loader/*' net.fabricmc.loader.impl.launch.knot.KnotClient --gameDir . --assetsDir assets --assetIndex 29 --version 1.21.11 --accessToken dummy --username Tester --width 1200 --height 720 >client.log 2>&1 &
pid=$!
trap 'tail -40 client.log; kill "$pid" || true' EXIT
for i in {1..100}; do
    kill -0 "$pid"
    if grep -q 'Created:.*atlas' client.log; then break; fi
    sleep 1
done
sleep 8
window=$(xdotool search --onlyvisible --name Minecraft | head -1)
xdotool windowfocus "$window"
xdotool key --delay 150 shift+i
sleep 3
xdotool key F2
sleep 3
cp screenshots/*.png panel.png
xdotool key i
sleep 2
grep -q 'enabled=false' config/legacy-network.properties
xdotool key i
sleep 2
grep -q 'enabled=true' config/legacy-network.properties
xdotool key Escape
sleep 2
kill -0 "$pid"
