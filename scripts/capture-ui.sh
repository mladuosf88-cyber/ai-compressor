#!/usr/bin/env bash
set -euo pipefail
API="${1:-34}"; PKG="com.app.ai_compressor"; OUT="qa/actual/api-${API}"; mkdir -p "$OUT"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null
sleep 4
adb exec-out screencap -p > "$OUT/home.png"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
adb pull /sdcard/ui.xml "$OUT/ui.xml" >/dev/null 2>&1 || true
adb shell input tap 540 2300; sleep 2; adb exec-out screencap -p > "$OUT/analysis_tab.png"
adb shell input tap 900 2300; sleep 2; adb exec-out screencap -p > "$OUT/compression_tab.png"
ls -l "$OUT"
