#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
if [ ! -d out ]; then
  echo "No compiled classes found. Running build first..."
  bash build.sh
fi
java -cp "out:lib/*" com.slotsync.Main
