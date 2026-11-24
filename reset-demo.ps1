# Puts the repo back to the untouched legacy app, so the demo can run again.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
git checkout -q -f main
git reset -q --hard legacy-start
git clean -q -fdx -e .idea/
git for-each-ref --format='%(refname:short)' refs/heads/ | Where-Object { $_ -ne 'main' } | ForEach-Object { git branch -q -D $_ }
git worktree prune
Write-Host "Reset to legacy-start: $(git log -1 --format='%h %s')"
