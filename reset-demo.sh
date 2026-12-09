#!/usr/bin/env bash
# Puts the repo back to the Better Together demo starting point.
set -euo pipefail
cd "$(dirname "$0")"
TAG=better-together-v17

git checkout -q -f main
git reset -q --hard "$TAG"
git clean -q -fdx -e .idea/ -e scripts/
git worktree prune

# Clean up after a rehearsal: remove the demo's GitHub Copilot app worktrees and the local
# session branches, so a second run does not collide with the first one. Only worktrees under
# ~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/ are considered:
# - a demo session's worktree (its branch name contains -restock or -search, such as
#   roryp-restock-summary-endpoint or roryp-items-search-endpoint) is removed even if it has
#   uncommitted changes;
# - any other worktree there is removed only if it holds nothing: no uncommitted changes and no
#   commits that main doesn't have, like the ones the app creates ahead of time;
# - the rest, such as an unrelated session with work in it, are kept.
# Remote branches and open pull requests are not touched.
WT_ROOT="${HOME:-}/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo"

is_demo_branch() {
  case "$1" in *-restock*|*-search*) return 0 ;; esac
  return 1
}

is_empty_worktree() {
  local changes ahead
  changes="$(git -C "$1" status --porcelain 2>/dev/null)" || return 1
  [ -z "$changes" ] || return 1
  ahead="$(git -C "$1" rev-list --count main..HEAD 2>/dev/null)" || return 1
  [ "$ahead" = 0 ]
}

remove_worktree() {  # $1 = path, $2 = optional --force
  if git worktree remove ${2:-} "$1"; then
    echo "Removed Copilot app worktree: $1"
  else
    echo "Could not remove Copilot app worktree (locked or in use?): $1"
  fi
}

clean_worktree() {  # $1 = path, $2 = branch (empty when detached)
  local wt="$1" root
  [ -n "$wt" ] || return 0
  [ "$wt" = "$top" ] && return 0
  case "/$wt/" in */../*|*/./*) return 0 ;; esac
  for root in "${roots[@]}"; do
    case "$wt" in
      "$root"/?*)
        if is_demo_branch "$2"; then
          remove_worktree "$wt" --force
        elif is_empty_worktree "$wt"; then
          remove_worktree "$wt"
        else
          echo "Kept Copilot app worktree (not part of the demo, and it has changes or commits that main doesn't have): $wt"
        fi
        return 0
        ;;
    esac
  done
}

if [ -n "${HOME:-}" ]; then
  roots=("$WT_ROOT")
  if [ -d "$WT_ROOT" ]; then roots+=("$(cd "$WT_ROOT" && pwd -P)"); fi
  top="$(pwd -P)"
  wt="" branch=""
  while IFS= read -r line; do
    case "$line" in
      "worktree "*) wt="${line#worktree }"; branch="" ;;
      "branch refs/heads/"*) branch="${line#branch refs/heads/}" ;;
      "") clean_worktree "$wt" "$branch"; wt="" ;;
    esac
  done < <(git worktree list --porcelain; echo)
  git worktree prune
fi

checked_out_in() {  # prints the worktree that has branch $1 checked out, if any
  local line wt=""
  while IFS= read -r line; do
    case "$line" in
      "worktree "*) wt="${line#worktree }" ;;
      "branch refs/heads/$1") printf '%s\n' "$wt"; return 0 ;;
    esac
  done < <(git worktree list --porcelain)
  return 1
}

current="$(git symbolic-ref -q --short HEAD || true)"
while IFS= read -r branch; do
  [ -n "$branch" ] || continue
  [ "$branch" = "$current" ] && continue
  if wt_path="$(checked_out_in "$branch")"; then
    echo "Kept local branch $branch, because it's checked out in another worktree: $wt_path"
  elif git branch -D "$branch" >/dev/null 2>&1; then
    echo "Deleted local branch: $branch"
  else
    echo "Could not delete local branch: $branch"
  fi
done < <(git for-each-ref --format='%(refname:short)' 'refs/heads/*-restock*' 'refs/heads/*-search*')
echo "Remote branches and open pull requests are not touched. Close them in GitHub."

echo "Reset to $TAG: $(git log -1 --format='%h %s')"
