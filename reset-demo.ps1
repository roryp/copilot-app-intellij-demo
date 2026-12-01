# Puts the repo back to the Better Together demo starting point.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
git checkout -q -f main
git reset -q --hard better-together-v2
git clean -q -fdx -e .idea/
git worktree prune
Write-Host "Reset to better-together-v2: $(git log -1 --format='%h %s')"
