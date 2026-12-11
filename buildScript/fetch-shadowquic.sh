#!/bin/bash
# Fetch shadowquic v0.4.15 static musl binaries and install them as libshadowquic.so
# (internal shadowquic-plugin). arm64/armv7/x86_64, fully static (no bionic deps).
set -e

V=v0.4.15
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

fetch arm64-v8a aarch64-linux-musl 1a877cb248cf033fc5076a08e814b675a267f24cb0a82fc5598332a6a1588f55
fetch armeabi-v7a armv7-linux-muslhf d38210a0977aa90e299e9c91a20205bb0522a4ef6dfa37a6ca33b803e9c800d5
fetch x86_64 x86_64-linux-musl 394decdc83e8f681ad2a30d158383381a34341cfa58d6b165f760a1385eb3630
echo ">> all libshadowquic.so installed"
