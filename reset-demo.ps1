# Puts the repo back to the Better Together demo starting point.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$tag = 'better-together-v15'

# PowerShell does not stop when a native command fails, so check each git exit code:
# if checking out main fails, the reset and clean must not run on another branch.
function Invoke-Git {
    git @args
    if ($LASTEXITCODE -ne 0) { throw "git $args failed (exit code $LASTEXITCODE). Stopped before the next step." }
}

Invoke-Git checkout -q -f main
Invoke-Git reset -q --hard $tag
Invoke-Git clean -q -fdx -e .idea/ -e scripts/
Invoke-Git worktree prune

# Clean up after a rehearsal: remove this repo's GitHub Copilot app worktrees and the
# local session branches, so a second run does not collide with the first one.
# Only worktrees under %USERPROFILE%\.copilot\repos\copilot-worktrees\copilot-app-intellij-demo\
# are ever removed. Remote branches and open pull requests are not touched.
function ConvertTo-GitPath([string]$p) { return ($p -replace '\\', '/').TrimEnd('/') }

if ($env:USERPROFILE) {
    $wtRoot = ConvertTo-GitPath (Join-Path $env:USERPROFILE '.copilot\repos\copilot-worktrees\copilot-app-intellij-demo')
    $top = ConvertTo-GitPath ((git rev-parse --show-toplevel) | Out-String).Trim()
    $listing = @(git worktree list --porcelain)
    foreach ($line in $listing) {
        if (-not $line.StartsWith('worktree ')) { continue }
        $wt = ConvertTo-GitPath $line.Substring(9)
        if ($wt -ieq $top) { continue }
        if ($wt -match '(^|/)\.\.?(/|$)') { continue }
        if ($wt.StartsWith($wtRoot + '/', [System.StringComparison]::OrdinalIgnoreCase)) {
            git worktree remove --force $wt
            if ($LASTEXITCODE -eq 0) {
                Write-Host "Removed Copilot app worktree: $wt"
            } else {
                Write-Host "Could not remove Copilot app worktree (locked or in use?): $wt"
            }
        }
    }
    Invoke-Git worktree prune
}

$current = ((git symbolic-ref -q --short HEAD) | Out-String).Trim()
$branches = @(git for-each-ref --format='%(refname:short)' 'refs/heads/roryp-restock-summary*' 'refs/heads/roryp-item-search*')
foreach ($branch in $branches) {
    if (-not $branch -or $branch -eq $current) { continue }
    git branch -D $branch | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Deleted local branch: $branch"
    } else {
        Write-Host "Could not delete local branch (checked out in another worktree?): $branch"
    }
}
Write-Host 'Remote branches and open pull requests are not touched. Close them in GitHub.'

Write-Host "Reset to ${tag}: $(git log -1 --format='%h %s')"
