#!/usr/bin/env bash
# Runs a command and shows its errors on the pull request page.
set -o pipefail
log=$(mktemp)
"$@" 2>&1 | tee "$log" && exit 0
{
  grep -A8 'What went wrong' "$log"
  grep -E '^e: |error:|FAILED|Could not|Exception|Assertion' "$log" | sort -u | head -40
} |
  while IFS= read -r line; do echo "::error::${line//%/%25}"; done
exit 1
