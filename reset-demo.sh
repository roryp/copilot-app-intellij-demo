#!/usr/bin/env bash
# Puts the repo back to the untouched legacy app, so the demo can run again.
set -euo pipefail
cd "$(dirname "$0")"
git checkout -q -f main
git reset -q --hard legacy-start
git clean -q -fdx -e .idea/
for b in $(git for-each-ref --format='%(refname:short)' refs/heads/ | grep -v '^main$'); do
  git branch -q -D "$b"
done
git worktree prune
echo "Reset to legacy-start: $(git log -1 --format='%h %s')"
