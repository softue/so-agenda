#!/bin/bash
set -eu
sdk="${ANDROID_HOME:?}"
export PATH="$sdk/build-tools/35.0.0:$PATH"
platform="$sdk/platforms/android-35/android.jar"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/classes"
aapt2 compile --dir res -o "$out/resources.zip"
aapt2 link -I "$platform" --manifest AndroidManifest.xml -o "$out/app.apk" "$out/resources.zip"
javac -encoding UTF-8 --release 8 -cp "$platform" -d "$out/classes" *.java
d8 --lib "$platform" --min-api 29 --output "$out" "$out"/classes/br/app/soagenda/*.class
zip -qj "$out/app.apk" "$out/classes.dex"
zipalign -f 4 "$out/app.apk" "$out/aligned.apk"
apksigner sign --ks "${KEYSTORE:?}" --ks-pass env:STOREPASS --out SoAgenda.apk "$out/aligned.apk"
apksigner verify --verbose SoAgenda.apk
aapt dump badging SoAgenda.apk | head -6
