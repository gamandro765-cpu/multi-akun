#!/bin/bash
# Build Multi Akun Simpel (com.rf7.simplemulti) dengan plain javac/aapt2.
# Jalankan dari direktori proyek:  bash build.sh
set -e
export PATH="$HOME/workspace/tools/android/jdk-17/bin:$PATH"
ROOT="$(cd "$(dirname "$0")" && pwd)"
JDK="$HOME/workspace/tools/android/jdk-17"
SDK="$HOME/workspace/tools/android/sdk"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
APP_NAME="rf7-multi-akun-simpel-1.0.3.apk"

cd "$ROOT"
echo "== gen slot activities + manifest =="
python3 gen_slots.py
echo "== icon =="
python3 make_icon.py
echo "== aapt2 compile =="
rm -rf build/compiled-res.zip build/gen build/classes build/dex build/app-unsigned.apk build/app-aligned.apk build/app-signed.apk
mkdir -p build/gen build/classes build/dex
"$BT/aapt2" compile --dir res -o build/compiled-res.zip
echo "== aapt2 link =="
"$BT/aapt2" link -o build/app-unsigned.apk -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --min-sdk-version 28 --target-sdk-version 34 \
  --java build/gen \
  build/compiled-res.zip
echo "== javac =="
find src -name "*.java" > build/sources.txt
"$JDK/bin/javac" -encoding UTF-8 -cp "$ANDROID_JAR" -d build/classes \
  @build/sources.txt build/gen/com/rf7/simplemulti/R.java
echo "== d8 =="
"$JDK/bin/jar" cf build/classes.jar -C build/classes .
"$BT/d8" --output build/dex build/classes.jar --lib "$ANDROID_JAR"
echo "== tambah dex ke apk =="
(cd build/dex && "$JDK/bin/jar" uf ../app-unsigned.apk classes.dex)
echo "== zipalign =="
"$BT/zipalign" -f 4 build/app-unsigned.apk build/app-aligned.apk
echo "== apksigner =="
PASS="$(cat keystore-pass.txt)"
"$BT/apksigner" sign --ks release.keystore --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
  --out build/app-signed.apk build/app-aligned.apk
echo "== verify =="
"$BT/apksigner" verify -v build/app-signed.apk
cp build/app-signed.apk "$HOME/workspace/your_files/$APP_NAME"
ls -la "$HOME/workspace/your_files/$APP_NAME"
echo "SELESAI: $HOME/workspace/your_files/$APP_NAME"
