# Puts the repo back to the demo starting point (legacy code + docs).
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
git checkout -q -f main
git reset -q --hard demo-start
git clean -q -fdx -e .idea/
# Drop leftover upgrade branches from a previous run. Skip any that are
# checked out in another worktree (the Copilot app often leaves those open).
git for-each-ref --format='%(refname:short)' refs/heads/ |
  Where-Object { $_ -like 'appmod/*' -or $_ -like 'upgrade/*' } |
  ForEach-Object {
    git branch -q -D $_ 2>$null
    if ($LASTEXITCODE -eq 0) {
      Write-Host "Deleted local branch $_"
    } else {
      Write-Host "Skipped $_ (in use in another worktree)"
    }
  }
git worktree prune
Write-Host "Reset to demo-start: $(git log -1 --format='%h %s')"
