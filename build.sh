#!/bin/bash
# Plain build (no Gradle/Maven needed): aapt2 + javac + dx + apksigner
set -e
cd "$(dirname "$0")"
BT=/usr/lib/android-sdk/build-tools/debian
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
OUT=build; rm -rf $OUT; mkdir -p $OUT/res $OUT/classes $OUT/jxl $OUT/gen $OUT/assets
# 1) optional JPEG XL decoder add-on: Java 8 bytecode with lambdas -> its own dex (needs Android 8.0+)
javac -nowarn --release 8 -d $OUT/jxl $(find jxl -name '*.java')
$BT/dx --dex --min-sdk-version=26 --output=$OUT/assets/jxl.dex $OUT/jxl 2>&1 | grep -v '^WARNING' || true
[ -s $OUT/assets/jxl.dex ]
# 2) resources
$BT/aapt2 compile --dir res -o $OUT/res
$BT/aapt2 link -o $OUT/base.apk -I $JAR --manifest AndroidManifest.xml -A $OUT/assets \
  --java $OUT/gen --min-sdk-version 17 --target-sdk-version 26 \
  --version-code 5 --version-name "2.1" $OUT/res/*.flat
# 3) the app itself: plain Java 8 without lambdas, dexed for API 17
javac -nowarn -source 8 -target 8 -Xlint:-options -bootclasspath $JAR -classpath $JAR -d $OUT/classes \
  $(find src $OUT/gen -name '*.java')
$BT/dx --dex --min-sdk-version=17 --output=$OUT/classes.dex $OUT/classes
cd $OUT && cp base.apk unsigned.apk && zip -q -j unsigned.apk classes.dex && cd ..
$BT/zipalign -f 4 $OUT/unsigned.apk $OUT/aligned.apk
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Techno" >/dev/null 2>&1
$BT/apksigner sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out HoloGallery_v2.1.apk $OUT/aligned.apk
echo "Built: $(pwd)/HoloGallery_v2.1.apk"
