#!/usr/bin/env bash
set -euo pipefail
id=$(xcrun simctl list devices available | grep -m1 -E '^ +iPhone' | grep -oE '[0-9A-F-]{36}')
xcrun simctl bootstatus "$id" -b
xcrun simctl install "$id" iosApp/build/Build/Products/Debug-iphonesimulator/Boks.app
pid=$(xcrun simctl launch "$id" com.hossamelrifaei.boks | awk '{print $NF}')
sleep 15
kill -0 "$pid" || { echo "error: the app closed by itself"; exit 1; }
echo "The app is still open"
