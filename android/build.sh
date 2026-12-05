#!/usr/bin/env bash
set -euo pipefail

repo=$(cd "$(dirname "$0")/.." && pwd)
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME to the Android SDK directory}}
platform="$sdk/platforms/android-35/android.jar"
tools="$sdk/build-tools/35.0.0"
output=${1:-"$repo/android/build/Bellasprak.apk"}
: "${BELLASPRAK_KEYSTORE:?Set BELLASPRAK_KEYSTORE to the APK signing keystore}"
: "${BELLASPRAK_KEY_ALIAS:?Set BELLASPRAK_KEY_ALIAS to the signing key alias}"
: "${BELLASPRAK_STORE_PASSWORD:?Set BELLASPRAK_STORE_PASSWORD to the keystore password}"

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/assets" "$work/classes" "$work/dex" "$(dirname "$output")"
cp "$repo/lingodeck.html" "$work/assets/"
cp -R "$repo/assets" "$work/assets/"

manifest="$repo/android/AndroidManifest.xml"
if [[ ${BELLASPRAK_DEBUGGABLE:-0} == 1 ]]; then
    manifest="$work/AndroidManifest.xml"
    sed 's/<application /<application android:debuggable="true" /' "$repo/android/AndroidManifest.xml" > "$manifest"
fi

"$tools/aapt2" compile --dir "$repo/android/res" -o "$work/resources.zip"
"$tools/aapt2" link -I "$platform" --manifest "$manifest" -A "$work/assets" \
    -o "$work/unsigned.apk" "$work/resources.zip"
javac --release 8 -classpath "$platform" -d "$work/classes" "$repo"/android/src/org/bellasprak/app/*.java
jar --create --file "$work/classes.jar" -C "$work/classes" .
"$tools/d8" --release --min-api 26 --lib "$platform" --output "$work/dex" "$work/classes.jar"
(cd "$work/dex" && zip -q "$work/unsigned.apk" classes.dex)
"$tools/zipalign" -P 16 -f 4 "$work/unsigned.apk" "$work/aligned.apk"
"$tools/apksigner" sign --ks "$BELLASPRAK_KEYSTORE" --ks-key-alias "$BELLASPRAK_KEY_ALIAS" \
    --ks-pass env:BELLASPRAK_STORE_PASSWORD --out "$output" "$work/aligned.apk"
"$tools/apksigner" verify "$output"
