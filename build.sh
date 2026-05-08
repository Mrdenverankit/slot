#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
echo "Compiling SlotSync..."
javac -d out -cp "lib/*" $(find src -name "*.java")
echo "Done. Compiled classes are in ./out"
echo "Run with: java -cp \"out:lib/*\" com.slotsync.Main"
