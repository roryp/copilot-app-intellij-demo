# Puts the repo back to the Better Together demo starting point.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$tag = 'better-together-v16'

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

# Clean up after a rehearsal: remove the demo's GitHub Copilot app worktrees and the local
# session branches, so a second run does not collide with the first one. Only worktrees under
# %USERPROFILE%\.copilot\repos\copilot-worktrees\copilot-app-intellij-demo\ are considered:
# - a demo session's worktree (its branch name contains -restock-summary or -item-search) is
#   removed even if it has uncommitted changes;
# - any other worktree there is removed only if it holds nothing: no uncommitted changes and no
#   commits that main doesn't have, like the ones the app creates ahead of time;
# - the rest, such as an unrelated session with work in it, are kept.
# Remote branches and open pull requests are not touched.
function ConvertTo-GitPath([string]$p) { return ($p -replace '\\', '/').TrimEnd('/') }
function Test-DemoBranch([string]$name) { return ($name -like '*-restock-summary*') -or ($name -like '*-item-search*') }
function Test-EmptyWorktree([string]$path) {
    $changes = @(git -C $path status --porcelain)
    if ($LASTEXITCODE -ne 0 -or $changes.Count -gt 0) { return $false }
    $ahead = ((git -C $path rev-list --count main..HEAD) | Out-String).Trim()
    return ($LASTEXITCODE -eq 0 -and $ahead -eq '0')
}

if ($env:USERPROFILE) {
    $wtRoot = ConvertTo-GitPath (Join-Path $env:USERPROFILE '.copilot\repos\copilot-worktrees\copilot-app-intellij-demo')
    $top = ConvertTo-GitPath ((git rev-parse --show-toplevel) | Out-String).Trim()
    $worktrees = @()
    $entry = $null
    foreach ($line in @(git worktree list --porcelain) + '') {
        if ($line.StartsWith('worktree ')) {
            $entry = @{ Path = ConvertTo-GitPath $line.Substring(9); Branch = '' }
        } elseif ($entry -and $line.StartsWith('branch refs/heads/')) {
            $entry.Branch = $line.Substring(18)
        } elseif ($entry -and $line -eq '') {
            $worktrees += $entry
            $entry = $null
        }
    }
    foreach ($w in $worktrees) {
        $wt = $w.Path
        if ($wt -ieq $top) { continue }
        if ($wt -match '(^|/)\.\.?(/|$)') { continue }
        if (-not $wt.StartsWith($wtRoot + '/', [System.StringComparison]::OrdinalIgnoreCase)) { continue }
        if (Test-DemoBranch $w.Branch) {
            git worktree remove --force $wt
        } elseif (Test-EmptyWorktree $wt) {
            git worktree remove $wt
        } else {
            Write-Host "Kept Copilot app worktree (not part of the demo, and it has changes or commits that main doesn't have): $wt"
            continue
        }
        if ($LASTEXITCODE -eq 0) {
            Write-Host "Removed Copilot app worktree: $wt"
        } else {
            Write-Host "Could not remove Copilot app worktree (locked or in use?): $wt"
        }
    }
    Invoke-Git worktree prune
}

$current = ((git symbolic-ref -q --short HEAD) | Out-String).Trim()
$branches = @(git for-each-ref --format='%(refname:short)' 'refs/heads/*-restock-summary*' 'refs/heads/*-item-search*')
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
