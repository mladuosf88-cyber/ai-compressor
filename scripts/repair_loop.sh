#!/usr/bin/env bash
set -euo pipefail
for i in 1 2 3 4; do
  echo "===== محاولة ${i} / 4 ====="
  gh workflow run android-visual-qa.yml -f attempt="$i" -f run_visual_qa=true
  sleep 15
  run_id=$(gh run list --workflow=android-visual-qa.yml --limit=1 --json databaseId --jq '.[0].databaseId')
  gh run watch "$run_id" --exit-status || true
  status=$(gh run view "$run_id" --json conclusion --jq '.conclusion')
  if [ "$status" = success ]; then gh run download "$run_id" -n app-release-signed -D ./release_output/; exit 0; fi
  gh run download "$run_id" -n visual-qa-api34 -D ./qa_report/ 2>/dev/null || true
  [ "$i" -lt 4 ] && echo "راجع التقرير ثم ادفع الإصلاح قبل المحاولة التالية."
done
exit 1
