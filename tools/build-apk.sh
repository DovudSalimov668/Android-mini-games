#!/usr/bin/env bash
# Builds a signed ElbowRoom.apk without Android Studio, using only Debian/Ubuntu packages:
#   sudo apt install default-jdk-headless aapt zipalign apksigner dalvik-exchange libandroid-23-java
# Optional: KEYSTORE=/path/to/key.jks KEYPASS=secret tools/build-apk.sh   (alias must be "party")
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
main="$root/app/src/main"
out="$root/build/apk"
sdk="${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
key="${KEYSTORE:-$root/build/party.jks}"
pass="${KEYPASS:-elbowroom}"
code=$(sed -n 's/.*versionCode \([0-9]*\).*/\1/p' "$root/app/build.gradle")
name=$(sed -n 's/.*versionName "\(.*\)".*/\1/p' "$root/app/build.gradle")
min=$(sed -n 's/.*minSdk \([0-9]*\).*/\1/p' "$root/app/build.gradle")
target=$(sed -n 's/.*targetSdk \([0-9]*\).*/\1/p' "$root/app/build.gradle")

rm -rf "$out"
mkdir -p "$out/classes" "$out/dex"

# Gradle takes the package name from build.gradle; aapt wants it in the manifest.
sed 's#<manifest xmlns#<manifest package="com.elbowroom.game" xmlns#' "$main/AndroidManifest.xml" > "$out/AndroidManifest.xml"

echo "== resources"
aapt package -f -M "$out/AndroidManifest.xml" -S "$main/res" -A "$main/assets" -I "$sdk" -F "$out/raw.apk" \
    --min-sdk-version "$min" --target-sdk-version "$target" --version-code "$code" --version-name "$name"

echo "== java"
find "$main/java" -name '*.java' > "$out/sources"
# Compiling against Android's own class library catches anything a phone does not have.
javac -nowarn -encoding UTF-8 -Xlint:-options -source 8 -target 8 -bootclasspath "$sdk" -d "$out/classes" @"$out/sources"

echo "== dex"
dalvik-exchange --dex --min-sdk-version="$min" --output="$out/dex/classes.dex" "$out/classes"
(cd "$out/dex" && aapt add ../raw.apk classes.dex > /dev/null)

echo "== sign"
if [ ! -f "$key" ]; then
    keytool -genkeypair -keystore "$key" -storepass "$pass" -keypass "$pass" -alias party \
        -keyalg RSA -keysize 2048 -validity 10950 -dname "CN=Elbow Room" 2> /dev/null
fi
zipalign -f 4 "$out/raw.apk" "$out/aligned.apk"
mkdir -p "$root/dist"
apksigner sign --ks "$key" --ks-pass "pass:$pass" --ks-key-alias party --min-sdk-version "$min" \
    --out "$root/dist/ElbowRoom.apk" "$out/aligned.apk"
rm -f "$root/dist/ElbowRoom.apk.idsig"
apksigner verify --min-sdk-version "$min" "$root/dist/ElbowRoom.apk"
ls -l "$root/dist/ElbowRoom.apk"
