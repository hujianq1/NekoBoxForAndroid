#!/bin/bash
# Fetch brook v20270101 static binaries and install them as libbrook.so
# (internal brook-plugin) for all 4 Android ABIs. Verify sha256 before install.
set -e

V=v20270101
BASE="https://github.com/txthinking/brook/releases/download/$V"
DIR="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/jniLibs"

for abi in armeabi-v7a arm64-v8a x86 x86_64; do
    case "$abi" in
        armeabi-v7a) f=brook_linux_arm7
            sha=3c2bb657e28e0b3504a08c66e4b481929ab709b45d3715b5b98bc2bc5a5b6472 ;;
        arm64-v8a)   f=brook_linux_arm64
            sha=5c631bcae7a0fbb52e084df508561f3f38f8c5c476506737eb12d4d435e4c15e ;;
        x86)         f=brook_linux_386
            sha=8fad26a2286bf821ddb60239adb865f7eb97f1229d6e63ee771c64c4b87620e3 ;;
        x86_64)      f=brook_linux_amd64
            sha=f8fbef10e740334a21d7b0c020594210d9b0c47b2bf13c3056793107e0de1344 ;;
    esac
    echo ">> downloading $f"
    curl -fsSL -o "/tmp/$f" "$BASE/$f"
    got=$(sha256sum "/tmp/$f" | cut -d' ' -f1)
    if [ "$got" != "$sha" ]; then
        echo "ERROR: sha256 mismatch for $f: $got != $sha"; exit 1
    fi
    mkdir -p "$DIR/$abi"
    cp "/tmp/$f" "$DIR/$abi/libbrook.so"
    echo ">> installed $DIR/$abi/libbrook.so"
done
echo ">> all libbrook.so installed"
