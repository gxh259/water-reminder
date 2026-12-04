#!/bin/bash
# 喝水打卡 APK 一键构建脚本（无需 Android Studio / Gradle）
set -e
cd "$(dirname "$0")"
PROJ="$PWD"
TOOLS="$(cd "$PROJ/../.android-build" && pwd)"
export JAVA_HOME="$TOOLS/jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$TOOLS/sdk"
BT="$(ls -d "$SDK/build-tools"/*/ | sort | tail -1)"
BT="${BT%/}"
AJAR="$SDK/platforms/android-34/android.jar"
AAPT2="$BT/aapt2"
D8="$BT/d8"
ZIPALIGN="$BT/zipalign"
APKSIGNER="$BT/apksigner"
OUT="$PROJ/喝水打卡-v1.0.apk"

for f in "$AAPT2" "$D8" "$ZIPALIGN" "$APKSIGNER" "$AJAR"; do
  if [ ! -f "$f" ]; then echo "缺少工具：$f"; exit 1; fi
done

rm -rf build/flat build/classes build/dex build/apk gen build/sources.txt build/classes.txt
mkdir -p build/flat build/classes build/dex build/apk gen

echo "[1/7] 生成图标"
python3 tools/gen_icons.py

echo "[2/7] 编译资源"
"$AAPT2" compile --dir res -o build/flat/res.zip

echo "[3/7] 链接资源与清单"
"$AAPT2" link -o build/apk/base.apk -I "$AJAR" \
  --manifest AndroidManifest.xml \
  --java gen \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 1 --version-name 1.0 \
  build/flat/res.zip

echo "[4/7] 编译 Java"
find src gen -name "*.java" > build/sources.txt
"$JAVA_HOME/bin/javac" --release 8 -encoding UTF-8 -nowarn \
  -classpath "$AJAR" \
  -d build/classes @build/sources.txt

echo "[5/7] 生成 dex"
"$D8" --lib "$AJAR" --min-api 26 --output build/dex \
  $(find build/classes -name "*.class" | sort)

echo "[6/7] 打包、对齐、签名"
cp build/apk/base.apk build/apk/unsigned.apk
zip -q -j build/apk/unsigned.apk build/dex/classes.dex
"$ZIPALIGN" -f 4 build/apk/unsigned.apk build/apk/aligned.apk
if [ ! -f build/water.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -alias water -keyalg RSA -keysize 2048 \
    -validity 10000 -keystore build/water.keystore \
    -storepass water123 -keypass water123 \
    -dname "CN=GuGe, OU=Self, O=Self, L=Hangzhou, ST=Zhejiang, C=CN" >/dev/null 2>&1
fi
"$APKSIGNER" sign --ks build/water.keystore --ks-pass pass:water123 \
  --key-pass pass:water123 --v1-signing-enabled true --v2-signing-enabled true \
  --out "$OUT" build/apk/aligned.apk

echo "[7/7] 校验"
"$APKSIGNER" verify --verbose "$OUT" | head -8
"$AAPT2" dump badging "$OUT" | head -5
ls -lh "$OUT"
echo "构建完成：$OUT"
