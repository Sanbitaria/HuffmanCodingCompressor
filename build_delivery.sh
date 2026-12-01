#!/usr/bin/env bash
# 同步源码 -> 编译 -> 生成 jar / 便携版 / exe 安装包 -> 部署到课程提交目录
# 用法: bash build_delivery.sh
set -uo pipefail

WS=/f/Code_Learn/HuffmanCoding
SRC=$WS/src/main/java
DST="/f/AAA/DSAA/课程实践/Project2/code"
TMP=/f/AAA/DSAA/_pkg_tmp
WIX=/f/WiX3.11/wix311-binaries

APP=HuffmanCoding
VER=1.0.0
MAIN_CLASS=com.huffman.gui.HuffmanGUI
UPGRADE_UUID=7f3c9a52-4d1e-4b8a-9c6f-2b5e8d1a04c7

export PATH="$WIX:$PATH"

echo "[1/6] 同步源码 -> $DST/main/java"
mkdir -p "$DST/main/java"
cp -r "$SRC"/. "$DST/main/java"/
if ! diff -rq "$SRC" "$DST/main/java" >/dev/null; then echo "同步后仍有差异，中止"; exit 1; fi

echo "[2/6] 编译"
rm -rf "$TMP/classes" "$TMP/input" "$TMP/dist"
mkdir -p "$TMP/classes" "$TMP/input"
javac -encoding UTF-8 -d "$TMP/classes" $(find "$DST/main/java" -name "*.java") || exit 1

echo "[3/6] 打 jar -> $DST/$APP.jar"
jar --create --file "$DST/$APP.jar" \
    --manifest "$DST/main/resources/META-INF/MANIFEST.MF" \
    -C "$TMP/classes" . || exit 1
cp -f "$DST/$APP.jar" "$TMP/input/"

JPKG=(--name "$APP" --app-version "$VER" --vendor org.example
      --input "$TMP/input" --main-jar "$APP.jar" --main-class "$MAIN_CLASS"
      --add-modules java.base,java.desktop --java-options -Xmx512m
      --description "Huffman compressor")

echo "[4/6] 便携版 -> $DST/直接可执行"
mkdir -p "$TMP/dist"
jpackage --type app-image "${JPKG[@]}" --dest "$TMP/dist" || exit 1
rm -rf "$DST/直接可执行/app" "$DST/直接可执行/runtime" "$DST/直接可执行/$APP.exe"
mkdir -p "$DST/直接可执行"
cp -r "$TMP/dist/$APP"/. "$DST/直接可执行"/

echo "[5/6] exe 安装包"
mkdir -p "$TMP/installer"
rm -f "$TMP/installer/$APP-$VER.exe"
# 先走标准 jpackage；本机 ICE 校验常因环境受限失败，失败则回退到 -sval 手工链接
if ! jpackage --type exe "${JPKG[@]}" --dest "$TMP/installer" \
        --win-menu --win-shortcut --win-dir-chooser \
        --win-upgrade-uuid "$UPGRADE_UUID" 2>"$TMP/jpackage.err"; then
    echo "      jpackage 失败，改用 WiX 手工流程（跳过 ICE 校验）"
    rm -rf "$TMP/wix"; mkdir -p "$TMP/wix"
    jpackage --type exe "${JPKG[@]}" --dest "$TMP/installer" --temp "$TMP/wix" \
        --win-menu --win-shortcut --win-dir-chooser \
        --win-upgrade-uuid "$UPGRADE_UUID" >/dev/null 2>&1

    mkdir -p "$TMP/wix/images/win-exe.image"
    light.exe -nologo -sval -ext WixUtilExtension -ext WixUIExtension \
        -out "$TMP/wix/images/win-exe.image/$APP-$VER.msi" \
        -b "$TMP/wix/config" -sice:ICE27 \
        -loc "$TMP/wix/config/MsiInstallerStrings_zh_CN.wxl" -cultures:zh-cn \
        "$TMP/wix/wixobj/main.wixobj" "$TMP/wix/wixobj/bundle.wixobj" \
        "$TMP/wix/wixobj/ui.wixobj" "$TMP/wix/wixobj/InstallDirNotEmptyDlg.wixobj" || exit 1

    cat > "$TMP/wix/license.rtf" <<'RTF'
{\rtf1\ansi\deff0{\fonttbl{\f0\fswiss Segoe UI;}}\f0\fs20 Huffman File Compressor / Decompressor\par\par This software is a course project for Data Structures and Algorithms.\par It is provided "as is", without warranty of any kind.\par\par You may install and use it freely for learning purposes.\par}
RTF
    cat > "$TMP/wix/bundle-setup.wxs" <<WXS
<?xml version="1.0" encoding="utf-8"?>
<Wix xmlns="http://schemas.microsoft.com/wix/2006/wi"
     xmlns:bal="http://schemas.microsoft.com/wix/BalExtension">
  <Bundle Name="$APP" Version="$VER" Manufacturer="org.example"
          UpgradeCode="{$UPGRADE_UUID}"
          IconSourceFile="icons\\$APP.ico">
    <BootstrapperApplicationRef Id="WixStandardBootstrapperApplication.RtfLicense">
      <bal:WixStandardBootstrapperApplication LicenseFile="license.rtf" SuppressOptionsUI="yes" />
    </BootstrapperApplicationRef>
    <Chain>
      <MsiPackage SourceFile="images\\win-exe.image\\$APP-$VER.msi"
                  Vital="yes" Compressed="yes" ForcePerMachine="yes" />
    </Chain>
  </Bundle>
</Wix>
WXS
    ( cd "$TMP/wix" && candle.exe -nologo -ext WixBalExtension -ext WixUtilExtension \
        -out setup.wixobj bundle-setup.wxs && \
      light.exe -nologo -sval -ext WixBalExtension -ext WixUtilExtension \
        -out "$TMP/installer/$APP-$VER.exe" setup.wixobj ) || exit 1
fi

echo "[6/6] 部署"
cp -f "$TMP/installer/$APP-$VER.exe" "$DST/$APP-$VER.exe" || exit 1
rm -rf "$TMP/classes" "$TMP/input" "$TMP/dist" "$TMP/wix" "$TMP/jpackage.err"
md5sum "$DST/$APP.jar" "$DST/直接可执行/app/$APP.jar"
ls -lh "$DST/$APP.jar" "$DST/$APP-$VER.exe"
echo "DONE"
