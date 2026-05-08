@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
echo Compiling SlotSync...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$files = Get-ChildItem -Path 'src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }; javac -d 'out' -cp 'lib/*' $files"
if errorlevel 1 (
  echo.
  echo Build failed.
  exit /b 1
)
echo.
echo Done. Compiled classes are in .\out
echo Run with: java -cp "out;lib/*" com.slotsync.Main
