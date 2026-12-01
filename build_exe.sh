#!/usr/bin/env bash
# Build HuffmanCoding into a Windows EXE with jpackage (Git Bash / WSL-friendly).
# Requires: JDK 21 (jpackage on PATH). WiX 3.x is required only for the .exe installer.
set -euo pipefail
cd "$(dirname "$0")"

APP=HuffmanCoding
VER=1.0.0
MAIN_CLASS=com.huffman.gui.HuffmanGUI
MAIN_JAR=HuffmanCoding.jar

# WiX toolset lookup (only needed for --type exe)
for d in "/f/WiX3.11/wix311-binaries" "/c/Program Files (x86)/WiX Toolset v3.11/bin"; do
  [ -d "$d" ] && export PATH="$d:$PATH"
done

echo "[1/5] Compiling sources..."
rm -rf build
mkdir -p build/classes build/input
javac -encoding UTF-8 -d build/classes $(find src/main/java -name "*.java")

echo "[2/5] Building executable jar..."
printf 'Manifest-Version: 1.0\nMain-Class: %s\n' "$MAIN_CLASS" > build/manifest.txt
jar --create --file "build/input/$MAIN_JAR" --manifest build/manifest.txt -C build/classes .

OPT=(--name "$APP" --app-version "$VER" --vendor org.example
     --input build/input --main-jar "$MAIN_JAR" --main-class "$MAIN_CLASS"
     --add-modules java.base,java.desktop --java-options -Xmx512m
     --description "Huffman compressor")

echo "[3/5] Building portable app-image..."
mkdir -p build/dist
jpackage --type app-image "${OPT[@]}" --dest build/dist

echo "[4/5] Building exe installer..."
mkdir -p build/installer
jpackage --type exe "${OPT[@]}" --dest build/installer \
  --win-menu --win-shortcut --win-dir-chooser \
  --win-upgrade-uuid 7f3c9a52-4d1e-4b8a-9c6f-2b5e8d1a04c7

echo "[5/5] Done."
echo "  Portable : build/dist/$APP/$APP.exe"
echo "  Installer: build/installer/$APP-$VER.exe"
