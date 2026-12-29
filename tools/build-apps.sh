#!/bin/bash
# build-apps.sh VERSION : makes "Dawn to Dominion.exe" and "Dawn to Dominion.apk" in ./out
# On a machine that cannot run the bundled 32-bit makensis (such as ARM), set ELECTRON_BUILDER_NSIS_DIR to a copy of it whose linux/makensis calls the system makensis.
# Run release.py with the same version first. Needs Node, a JDK, aapt, dalvik-exchange, zipalign, apksigner and Android platform 23.
set -e
R=$(cd "$(dirname "$0")/.." && pwd); V=$1; U=$(cat "$R/tools/update-url.txt"); PUB=$(cat "$R/tools/public-key.txt"); JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
: "${DAWN_KEY:?path of the signing key}" "${DAWN_KEY_PASS:?password of the signing key}"
mkdir -p "$R/out" "$R/apps/android/assets"
cd "$R/apps/android"; cp "$R/game.html" assets/game.html
printf 'package game.dawntodominion;\nclass Config { static final int VERSION = %s; static final String URL = "%s", PUB = "%s"; }\n' "$V" "$U" "$PUB" > src/game/dawntodominion/Config.java
sed -i 's/versionCode="[0-9]*" android:versionName="[0-9.]*"/versionCode="'$V'" android:versionName="'$V'.0"/' AndroidManifest.xml
O=$(mktemp -d); javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d "$O" src/game/dawntodominion/*.java
dalvik-exchange --dex --min-sdk-version=24 --output="$O/classes.dex" "$O"
aapt package -f -M AndroidManifest.xml -S res -A assets -I "$JAR" -0 arsc -F "$O/base.apk"; (cd "$O" && aapt add base.apk classes.dex >/dev/null && zipalign -f 4 base.apk al.apk)
apksigner sign --ks "$DAWN_KEY" --ks-pass env:DAWN_KEY_PASS --min-sdk-version 24 --out "$R/out/Dawn to Dominion.apk" "$O/al.apk"
cd "$R/apps/windows"; cp "$R/game.html" game.html; printf '{"version":%s,"url":"%s","pub":"%s"}' "$V" "$U" "$PUB" > update-config.json
sed -i 's/"version":"[0-9.]*","description"/"version":"'$V'.0.0","description"/' package.json
[ -d node_modules ] || npm ci
npx electron-builder --win portable --x64 --publish never; cp "dist/Dawn to Dominion.exe" "$R/out/"
