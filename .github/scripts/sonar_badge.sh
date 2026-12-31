#!/usr/bin/env bash
# Quality gate badge of develop, shown in the README. Taken from haven-io.
# SonarQube is behind Cloudflare Access: GitHub cannot fetch its own badge. The build job reads the
# quality gate through the tunnel; this script draws the badge and pushes it to the "badges"
# branch. That branch holds this file only, without the history of the code.
# Needs STATUS (OK or ERROR), GITHUB_TOKEN (contents: write) and GITHUB_REPOSITORY.
set -euo pipefail
case "${STATUS:-}" in
  OK) text=passed; color="#2e7d32" ;;
  ERROR) text=failed; color="#c62828" ;;
  *) echo "::warning::Quality gate status not available (${STATUS:-none}): README badge not updated"; exit 0 ;;
esac
svg="$RUNNER_TEMP/quality-gate.svg"
cat > "$svg" <<SVG
<svg xmlns="http://www.w3.org/2000/svg" width="140" height="20" role="img" aria-label="quality gate: ${text}">
  <title>quality gate: ${text}</title>
  <rect width="86" height="20" rx="3" fill="#555"/>
  <rect x="83" width="57" height="20" rx="3" fill="${color}"/>
  <rect x="83" width="6" height="20" fill="${color}"/>
  <g fill="#fff" font-family="Verdana,DejaVu Sans,sans-serif" font-size="11" text-anchor="middle">
    <text x="43" y="14">quality gate</text>
    <text x="111" y="14">${text}</text>
  </g>
</svg>
SVG
dir="$RUNNER_TEMP/badges"
git init -q "$dir"
cd "$dir"
git remote add origin "https://x-access-token:${GITHUB_TOKEN}@github.com/${GITHUB_REPOSITORY}.git"
# Created on the first run, as a branch without parent
if git fetch -q --depth 1 origin badges 2>/dev/null; then
  git checkout -q -b badges FETCH_HEAD
else
  git checkout -q --orphan badges
fi
cp "$svg" quality-gate.svg
git add quality-gate.svg
if git diff --cached --quiet; then
  echo "Badge unchanged (${text})"
  exit 0
fi
git -c user.name="github-actions[bot]" -c user.email="41898282+github-actions[bot]@users.noreply.github.com" \
  commit -q -m "Update the quality gate badge: ${text}"
git push -q origin badges
echo "Badge updated (${text})"
