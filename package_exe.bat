@echo off
REM ============================================================
REM  Build HuffmanCoding into a Windows EXE with jpackage
REM  Requires: JDK 21 (jpackage on PATH), WiX 3.x for the installer
REM ============================================================
setlocal

set APP_NAME=HuffmanCoding
set APP_VERSION=1.0.0
set MAIN_CLASS=com.huffman.gui.HuffmanGUI
set MAIN_JAR=HuffmanCoding.jar

REM --- WiX toolset (only needed for the .exe installer, not app-image) ---
if exist "F:\WiX3.11\wix311-binaries\candle.exe" set "PATH=F:\WiX3.11\wix311-binaries;%PATH%"

cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build\classes build\input

echo [1/5] Compiling sources ...
dir /s /b src\main\java\*.java > build\sources.txt
javac -encoding UTF-8 -d build\classes @build\sources.txt || goto :fail

echo [2/5] Building executable jar ...
> build\manifest.txt echo Manifest-Version: 1.0
>> build\manifest.txt echo Main-Class: %MAIN_CLASS%
>> build\manifest.txt echo.
jar --create --file build\input\%MAIN_JAR% --manifest build\manifest.txt -C build\classes . || goto :fail

echo [3/5] Building portable app-image ...
jpackage --type app-image --name %APP_NAME% --app-version %APP_VERSION% --vendor "org.example" ^
    --input build\input --main-jar %MAIN_JAR% --main-class %MAIN_CLASS% ^
    --add-modules java.base,java.desktop --java-options "-Xmx512m" ^
    --dest build\dist --description "Huffman compressor" || goto :fail

echo [4/5] Building exe installer ...
jpackage --type exe --name %APP_NAME% --app-version %APP_VERSION% --vendor "org.example" ^
    --input build\input --main-jar %MAIN_JAR% --main-class %MAIN_CLASS% ^
    --add-modules java.base,java.desktop --java-options "-Xmx512m" ^
    --dest build\installer --description "Huffman compressor" ^
    --win-menu --win-shortcut --win-dir-chooser ^
    --win-upgrade-uuid 7f3c9a52-4d1e-4b8a-9c6f-2b5e8d1a04c7 || goto :fail

echo [5/5] Done.

echo.
echo BUILD OK
echo   Portable : build\dist\%APP_NAME%\%APP_NAME%.exe
echo   Installer: build\installer\%APP_NAME%-%APP_VERSION%.exe
exit /b 0

:fail
echo.
echo BUILD FAILED
exit /b 1
