#!/usr/bin/env bash
# Puts the repo back to the Better Together demo starting point.
set -euo pipefail
cd "$(dirname "$0")"
TAG=better-together-v15

git checkout -q -f main
git reset -q --hard "$TAG"
git clean -q -fdx -e .idea/ -e scripts/
git worktree prune

# Clean up after a rehearsal: remove this repo's GitHub Copilot app worktrees and the
# local session branches, so a second run does not collide with the first one.
# Only worktrees under ~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/ are
# ever removed. Remote branches and open pull requests are not touched.
WT_ROOT="${HOME:-}/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo"
if [ -n "${HOME:-}" ]; then
  roots=("$WT_ROOT")
  if [ -d "$WT_ROOT" ]; then roots+=("$(cd "$WT_ROOT" && pwd -P)"); fi
  top="$(pwd -P)"
  while IFS= read -r line; do
    case "$line" in
      "worktree "*) wt="${line#worktree }" ;;
      *) continue ;;
    esac
    [ "$wt" = "$top" ] && continue
    case "/$wt/" in */../*|*/./*) continue ;; esac
    for root in "${roots[@]}"; do
      case "$wt" in
        "$root"/?*)
          if git worktree remove --force "$wt"; then
            echo "Removed Copilot app worktree: $wt"
          else
            echo "Could not remove Copilot app worktree (locked or in use?): $wt"
          fi
          break
          ;;
      esac
    done
  done < <(git worktree list --porcelain)
  git worktree prune
fi

current="$(git symbolic-ref -q --short HEAD || true)"
while IFS= read -r branch; do
  [ -n "$branch" ] || continue
  [ "$branch" = "$current" ] && continue
  if git branch -D "$branch" >/dev/null 2>&1; then
    echo "Deleted local branch: $branch"
  else
    echo "Could not delete local branch (checked out in another worktree?): $branch"
  fi
done < <(git for-each-ref --format='%(refname:short)' 'refs/heads/roryp-restock-summary*' 'refs/heads/roryp-item-search*')
echo "Remote branches and open pull requests are not touched. Close them in GitHub."

echo "Reset to $TAG: $(git log -1 --format='%h %s')"
