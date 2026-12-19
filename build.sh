#!/bin/bash
set -eu
sdk="${ANDROID_HOME:?}"
export PATH="$sdk/build-tools/35.0.0:$PATH"
platform="$sdk/platforms/android-36/android.jar"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/classes"
cp -R res "$out/res"
cp LICENSE "$out/res/raw/gpl.txt"
aapt2 compile --dir "$out/res" -o "$out/resources.zip"
aapt2 link -I "$platform" --java "$out" --manifest AndroidManifest.xml -o "$out/app.apk" "$out/resources.zip"
javac -encoding UTF-8 --release 8 -cp "$platform" -d "$out/classes" *.java "$out/br/app/soagenda/R.java"
d8 --lib "$platform" --min-api 29 --output "$out" "$out"/classes/br/app/soagenda/*.class
zip -qj "$out/app.apk" "$out/classes.dex"
zipalign -f 4 "$out/app.apk" "$out/aligned.apk"
apksigner sign --ks "${KEYSTORE:?}" --ks-pass env:STOREPASS --out SoAgenda.apk "$out/aligned.apk"
apksigner verify --verbose SoAgenda.apk
aapt dump badging SoAgenda.apk | head -6

if [[ "${BUNDLE:-0}" == 1 ]]; then
  tool=.build/bundletool.jar
  mkdir -p .build
  if [[ ! -f "$tool" ]]; then
    curl -fLsS --retry 3 https://github.com/google/bundletool/releases/download/1.18.2/bundletool-all-1.18.2.jar -o "$out/tool.jar"
    mv "$out/tool.jar" "$tool"
  fi
  echo "378b5434cd1378bef6b2bc527b8c7f0ff2584b273830335bce54d6d0813c8584  $tool" | sha256sum -c -
  aapt2 link --proto-format -I "$platform" --manifest AndroidManifest.xml -o "$out/base.zip" "$out/resources.zip"
  mkdir -p "$out/base/manifest" "$out/base/dex"
  unzip -q "$out/base.zip" -d "$out/base"
  mv "$out/base/AndroidManifest.xml" "$out/base/manifest/"
  cp "$out/classes.dex" "$out/base/dex/"
  (cd "$out/base" && zip -qr ../module.zip .)
  java -jar "$tool" build-bundle --modules="$out/module.zip" --output="$out/app.aab"
  jarsigner -keystore "$KEYSTORE" -storepass:env STOREPASS "$out/app.aab" "${KEY_ALIAS:-soagenda}"
  jarsigner -verify "$out/app.aab"
  java -jar "$tool" validate --bundle="$out/app.aab"
  cp "$out/app.aab" SoAgenda.aab
fi
