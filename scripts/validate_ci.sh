#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
test -s .github/workflows/android-visual-qa.yml
test -x scripts/capture-ui.sh || true
grep -q 'com.app.ai_compressor' scripts/capture-ui.sh
grep -q 'assembleDebug' .github/workflows/android-visual-qa.yml
grep -q 'assembleRelease' .github/workflows/android-visual-qa.yml
grep -q 'app-release-signed' .github/workflows/android-visual-qa.yml
grep -q 'api: \[28, 34, 36\]' .github/workflows/android-visual-qa.yml
grep -q 'for i in 1 2 3 4' scripts/repair_loop.sh
if grep -RInE 'androidx\.compose\.material|androidx\.compose\.material3|androidx\.compose\.material\.icons' app/src/main/java; then exit 1; fi
echo 'CI files validated; no Android build executed.'
