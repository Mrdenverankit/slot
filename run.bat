@echo off
cd /d "%~dp0"
if not exist out (
  echo No compiled classes found. Running build first...
  call build.bat
)
java -cp "out;lib/*" com.slotsync.Main
