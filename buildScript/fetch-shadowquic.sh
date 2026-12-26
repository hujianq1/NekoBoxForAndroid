#!/bin/bash
# Fetch shadowquic v0.4.16 static musl binaries and install them as libshadowquic.so
# (internal shadowquic-plugin). arm64/armv7/x86_64, fully static (no bionic deps).
set -e

V=v0.4.16
BASE="https://github.com/spongebob888/shadowquic/releases/download/$V"
DIR="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/jniLibs"

fetch() { # $1 abi dir  $2 asset  $3 sha256
    local abi=$1 asset=$2 want=$3
    echo ">> downloading shadowquic-$asset"
    curl -fsSL -o "/tmp/shadowquic-$asset" "$BASE/shadowquic-$asset"
    local got=$(sha256sum "/tmp/shadowquic-$asset" | cut -d' ' -f1)
    if [ "$got" != "$want" ]; then
        echo "ERROR: sha256 mismatch for $asset: $got != $want"; exit 1
    fi
    mkdir -p "$DIR/$abi"
    cp "/tmp/shadowquic-$asset" "$DIR/$abi/libshadowquic.so"
    echo ">> installed $DIR/$abi/libshadowquic.so"
}

fetch arm64-v8a aarch64-linux-musl 78a278543641352fd36b4eca7bcf049fca869f5a3127ee695115161762bc5e05
fetch armeabi-v7a armv7-linux-muslhf 078fcf6a42a0ab218e14ab90fdfa31c6308c711b8758b39a2ba7d3f64b32a5ae
fetch x86_64 x86_64-linux-musl 04cac29816ceaab33eaea860acf1564892d35ef759cfc39c34b6a94714ebe558
echo ">> all libshadowquic.so installed"
