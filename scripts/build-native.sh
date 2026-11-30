#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CPP_DIR="$ROOT/src/main/cpp"
BUILD_DIR="$ROOT/target/native-build"

OS="$(uname -s | tr '[:upper:]' '[:lower:]')"
ARCH="$(uname -m)"
if [[ "$OS" == darwin* ]]; then
    PLATFORM="darwin-$ARCH"
    LIB_NAME="libsilk_decoder.dylib"
elif [[ "$OS" == linux* ]]; then
    PLATFORM="linux-$ARCH"
    LIB_NAME="libsilk_decoder.so"
else
    echo "当前脚本仅支持 Linux / macOS，Windows 请用 MSVC 手动构建。" >&2
    exit 1
fi

RESOURCE_DIR="$ROOT/src/main/resources/native/$PLATFORM"
mkdir -p "$BUILD_DIR" "$RESOURCE_DIR"

echo "==> configure ($PLATFORM)"
cmake -S "$CPP_DIR" -B "$BUILD_DIR" \
    -DCMAKE_BUILD_TYPE=Release \
    -DNATIVE_RESOURCE_DIR="$RESOURCE_DIR"

echo "==> build"
cmake --build "$BUILD_DIR" --config Release --parallel

echo "==> install"
cp -f "$BUILD_DIR/$LIB_NAME" "$RESOURCE_DIR/$LIB_NAME"
ls -lh "$RESOURCE_DIR/$LIB_NAME"
