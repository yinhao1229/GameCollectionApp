#!/bin/bash
# ==========================================
# 游戏乐园 — APK 构建脚本（纯原生版）
# aapt2 + javac + d8 + apksigner
# 无第三方依赖，仅使用 Android SDK
# ==========================================
set -e

echo "=========================================="
echo "  🎮 游戏乐园 APK 构建"
echo "=========================================="

JAVA_HOME=/usr/lib/jvm/java-17-alibaba-dragonwell-17.0.19.0.20.10-1.al8.x86_64
ANDROID_HOME=/opt/android-sdk
PATH=$JAVA_HOME/bin:$ANDROID_HOME/build-tools/34.0.0:$ANDROID_HOME/platform-tools:$PATH

PRJ=/workspace/Android/games/GameCollectionApp
SRC=$PRJ/app/src/main
BLD=$PRJ/app/build
mkdir -p $BLD/flat $BLD/out $BLD/gen $BLD/classes $BLD/dex

ANDROID_JAR=$ANDROID_HOME/platforms/android-34/android.jar

# 1. 编译资源
echo ""
echo "【1/5】编译资源 (aapt2 compile)..."
$ANDROID_HOME/build-tools/34.0.0/aapt2 compile --dir $SRC/res -o $BLD/flat/compiled.zip
rm -f $BLD/flat/*.flat 2>/dev/null
cd $BLD/flat && unzip -q -o compiled.zip && rm -f compiled.zip
FLATS=$(ls *.flat | tr '\n' ' ')

# 2. 链接资源
echo ""
echo "【2/5】链接资源 (aapt2 link)..."
$ANDROID_HOME/build-tools/34.0.0/aapt2 link \
    -o $BLD/out/unaligned.apk \
    -I $ANDROID_JAR \
    --manifest $SRC/AndroidManifest.xml \
    --java $BLD/gen \
    --auto-add-overlay \
    --min-sdk-version 24 \
    --target-sdk-version 34 \
    --version-code 1 \
    --version-name "1.0" \
    $FLATS

# 3. 编译Java
echo ""
echo "【3/5】编译Java源码 (javac)..."
javac -d $BLD/classes -classpath $ANDROID_JAR -source 17 -target 17 \
    $BLD/gen/com/gamecollection/R.java
find $SRC/java -name "*.java" > $BLD/java_files.txt
javac -d $BLD/classes -classpath $ANDROID_JAR:$BLD/classes -source 17 -target 17 \
    @$BLD/java_files.txt

# 4. DEX转换
echo ""
echo "【4/5】DEX转换 (d8)..."
find $BLD/classes -name "*.class" > $BLD/class_files.txt
$ANDROID_HOME/build-tools/34.0.0/d8 \
    --lib $ANDROID_JAR \
    --output $BLD/dex \
    --min-api 24 \
    @$BLD/class_files.txt

# 5. 打包 + 对齐 + 签名
echo ""
echo "【5/5】打包 + 对齐 + 签名..."
cd $BLD/dex
zip -q $BLD/out/unaligned.apk classes.dex
cd $PRJ

$ANDROID_HOME/build-tools/34.0.0/zipalign -f -p 4 $BLD/out/unaligned.apk $BLD/out/unsigned.apk

KEYSTORE=$HOME/.android/debug.keystore
if [ ! -f "$KEYSTORE" ]; then
    mkdir -p $HOME/.android
    keytool -genkey -v -keystore $KEYSTORE -alias androiddebugkey \
        -storepass android -keypass android -keyalg RSA -keysize 2048 \
        -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi

$ANDROID_HOME/build-tools/34.0.0/apksigner sign \
    --ks $KEYSTORE --ks-pass pass:android --key-pass pass:android \
    --out $BLD/out/game_collection.apk $BLD/out/unsigned.apk

echo ""
echo "=========================================="
echo "  ✅ 构建成功！"
echo "=========================================="
echo "  APK: $BLD/out/game_collection.apk"
ls -lh $BLD/out/game_collection.apk
echo "=========================================="