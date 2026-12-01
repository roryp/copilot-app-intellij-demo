#!/usr/bin/env bash
# Puts the repo back to the Better Together demo starting point.
set -euo pipefail
cd "$(dirname "$0")"
git checkout -q -f main
git reset -q --hard better-together-start
git clean -q -fdx -e .idea/
git worktree prune
echo "Reset to better-together-start: $(git log -1 --format='%h %s')"
