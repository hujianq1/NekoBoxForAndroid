#!/bin/bash
# Fetch overtls v0.3.18 static musl binaries and install them as libovertls.so
# (internal overtls-plugin). arm64/armv7/x86_64; no official 32-bit x86 asset.
set -e

V=v0.3.18
BASE="https://github.com/ShadowsocksR-Live/overtls/releases/download/$V"
DIR="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/jniLibs"

fetch() { # $1 abi dir  $2 asset  $3 sha256
    local abi=$1 asset=$2 want=$3
    echo ">> downloading overtls-$asset.zip"
    curl -fsSL -o "/tmp/overtls-$asset.zip" "$BASE/overtls-$asset.zip"
    rm -rf "/tmp/otbin-$abi"
    unzip -qo "/tmp/overtls-$asset.zip" -d "/tmp/otbin-$abi" overtls-bin
    local got=$(sha256sum "/tmp/otbin-$abi/overtls-bin" | cut -d' ' -f1)
    if [ "$got" != "$want" ]; then
        echo "ERROR: sha256 mismatch for $asset: $got != $want"; exit 1
    fi
    mkdir -p "$DIR/$abi"
    cp "/tmp/otbin-$abi/overtls-bin" "$DIR/$abi/libovertls.so"
    echo ">> installed $DIR/$abi/libovertls.so"
}

fetch arm64-v8a aarch64-unknown-linux-musl cd82f47f2fe2a997442b1c2e5826c675d7fc2269612db271d1dcf91f5285dbfe
fetch armeabi-v7a armv7-unknown-linux-musleabihf fa5525a624c936b481f93990a6e35081d7ef56287139a26244000ac1ddfb307a
fetch x86_64 x86_64-unknown-linux-musl 3c8a3756e6a4dde6ca53e2922e6b57d370debaff9a8b2a4d76f2d1abb478eeb1
echo ">> all libovertls.so installed"
