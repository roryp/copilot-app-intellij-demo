# Puts the repo back to the Better Together demo starting point.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$tag = 'better-together-v7'

# PowerShell does not stop when a native command fails, so check each git exit code:
# if checking out main fails, the reset and clean must not run on another branch.
function Invoke-Git {
    git @args
    if ($LASTEXITCODE -ne 0) { throw "git $args failed (exit code $LASTEXITCODE). Stopped before the next step." }
}

Invoke-Git checkout -q -f main
Invoke-Git reset -q --hard $tag
Invoke-Git clean -q -fdx -e .idea/
Invoke-Git worktree prune
Write-Host "Reset to ${tag}: $(git log -1 --format='%h %s')"
