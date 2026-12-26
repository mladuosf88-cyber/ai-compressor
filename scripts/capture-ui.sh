#!/usr/bin/env bash
set -euo pipefail
API="${1:-34}"
PKG="com.app.ai_compressor"
ACT=".MainActivity"
OUT="qa/actual/api-${API}"
mkdir -p "$OUT"

adb shell pm grant "$PKG" android.permission.READ_MEDIA_VIDEO 2>/dev/null || true
adb shell pm grant "$PKG" android.permission.READ_MEDIA_IMAGES 2>/dev/null || true
adb shell pm grant "$PKG" android.permission.READ_MEDIA_AUDIO 2>/dev/null || true
adb shell pm grant "$PKG" android.permission.READ_EXTERNAL_STORAGE 2>/dev/null || true
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS 2>/dev/null || true

adb shell am force-stop "$PKG" || true
adb shell am start -n "${PKG}/${ACT}" || adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1
sleep 5

SIZE="$(adb shell wm size | tr -d '\r' | awk '{print $3}')"
W="${SIZE%x*}"
H="${SIZE#*x}"
Y=$((H - 120))
TAP_RIGHT=$((W * 5 / 6))
TAP_CENTER=$((W / 2))
TAP_LEFT=$((W / 6))
echo "[capture] size=${W}x${H} y=${Y}"

adb exec-out screencap -p > "$OUT/home.png"
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
adb pull /sdcard/ui.xml "$OUT/ui.xml" >/dev/null 2>&1 || true

adb shell input tap "$TAP_CENTER" "$Y"
sleep 2
adb exec-out screencap -p > "$OUT/analysis_tab.png"

adb shell input tap "$TAP_LEFT" "$Y"
sleep 2
adb exec-out screencap -p > "$OUT/compression_tab.png"

ls -l "$OUT"
echo "[capture] done for API ${API}"
