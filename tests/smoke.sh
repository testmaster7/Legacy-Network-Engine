#!/usr/bin/env bash
set -eu
cd build
mkdir -p game/mods game/assets/{indexes,objects}
cp legacy-network-engine-*.jar loader/fabric-api-*.jar game/mods
cd game
echo -e 'onboardAccessibility:false\nskipMultiplayerWarning:true\nguiScale:3' > options.txt
curl -fsSL --retry 3 https://piston-meta.mojang.com/v1/packages/0e12c746b66ffa00caa857e5fefe7687857f1fde/34.json -o assets/indexes/34.json
python3 - <<'PY'
import json, pathlib, subprocess
index = pathlib.Path('assets/indexes/34.json')
objects = {k:v for k,v in json.loads(index.read_text())['objects'].items()
           if '/sounds/' not in k and '/lang/' not in k and not k.endswith('sounds.json')}
index.write_text(json.dumps({'objects':objects}))
def download(data):
    h=data['hash']
    obj=h[:2]+'/'+h
    subprocess.run(['curl','-fsSL','--retry','3','--create-dirs','https://resources.download.minecraft.net/'+obj,'-o','assets/objects/'+obj],check=True)
import concurrent.futures
with concurrent.futures.ThreadPoolExecutor(6) as pool:
    list(pool.map(download,objects.values()))
PY
java -Xmx2G -cp '../lib/*:../loader/*' net.fabricmc.loader.impl.launch.knot.KnotClient --gameDir . --assetsDir assets --assetIndex 34 --version 26.3 --accessToken dummy --username Tester --width 1200 --height 720 >client.log 2>&1 &
pid=$!
trap 'tail -100 client.log; kill "$pid" || true' EXIT
for i in {1..100}; do
    kill -0 "$pid"
    if grep -q 'Created:.*atlas' client.log; then break; fi
    sleep 1
done
sleep 16
set -x
window=$(xdotool search --onlyvisible --name Minecraft | tail -1)
xdotool windowraise "$window" windowfocus "$window"
xdotool mousemove --window "$window" 320 160 click 1
sleep 1
press() {
    xdotool keydown "$1"
    sleep 0.12
    xdotool keyup "$1"
    sleep 2
}
xdotool keydown Shift_L
sleep 0.2
press i
xdotool keyup Shift_L
press F2
import -window root desktop.png
press i
grep -q 'enabled=false' config/legacy-network.properties
press i
grep -q 'enabled=true' config/legacy-network.properties
press Escape
kill -0 "$pid"
find . -iname '*.png' | head
if compgen -G 'screenshots/*.png' >/dev/null; then
    cp screenshots/*.png panel.png
else
    cp desktop.png panel.png
fi
test "$(stat -c %s panel.png)" -gt 10000
