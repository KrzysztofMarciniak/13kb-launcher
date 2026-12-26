#!/bin/sh
# Run from the repo root: sh build.sh
set -e
E=https://dl-cdn.alpinelinux.org/alpine/edge
apk add openjdk17 zip unzip wget
apk add android-build-tools --repository=$E/main --repository=$E/community --repository=$E/testing

G=https://dl.google.com/android/repository
mkdir -p sdk out/classes
[ -d sdk/android-15 ] || { wget -O sdk/bt.zip $G/build-tools_r35_linux.zip; unzip -q sdk/bt.zip -d sdk; }
[ -d sdk/android-35 ] || { wget -O sdk/p.zip $G/platform-35_r02.zip; unzip -q sdk/p.zip -d sdk; }
JAR=sdk/android-35/android.jar
LIB=sdk/android-15/lib

aapt2 compile --dir res -o out/res.zip
aapt2 link -o out/base.apk --manifest AndroidManifest.xml -I $JAR out/res.zip \
  --min-sdk-version 24 --target-sdk-version 34 --version-code 1 --version-name 1.0

javac --release 8 -classpath $JAR -d out/classes MainActivity.java
java -cp $LIB/d8.jar com.android.tools.r8.D8 --lib $JAR --min-api 24 --output out $(find out/classes -name '*.class')
(cd out && zip -q base.apk classes.dex)
zipalign -f 4 out/base.apk out/aligned.apk

[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias debug -keyalg RSA -validity 10000 -dname CN=debug
java -jar $LIB/apksigner.jar sign --ks debug.keystore --ks-pass pass:android --out 13kb-launcher.apk out/aligned.apk
echo "Done: 13kb-launcher.apk"
