#!/usr/bin/env bash
# Puts the repo back to the demo starting point (legacy code + docs).
set -euo pipefail
cd "$(dirname "$0")"
git checkout -q -f main
git reset -q --hard demo-start
git clean -q -fdx -e .idea/
# Drop leftover upgrade branches from a previous run. Skip any that are
# checked out in another worktree (the Copilot app often leaves those open).
for b in $(git for-each-ref --format='%(refname:short)' refs/heads/ | grep -E '^(appmod/|upgrade/)' || true); do
  if git branch -q -D "$b" 2>/dev/null; then
    echo "Deleted local branch $b"
  else
    echo "Skipped $b (in use in another worktree)"
  fi
done
git worktree prune
echo "Reset to demo-start: $(git log -1 --format='%h %s')"
