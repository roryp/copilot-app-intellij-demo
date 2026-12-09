# Puts the repo back to the Better Together demo starting point.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$tag = 'better-together-v18'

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
# - a demo session's worktree (its branch name contains -restock or -search, such as
#   roryp-restock-summary-endpoint or roryp-items-search-endpoint) is removed even if it has
#   uncommitted changes;
# - any other worktree there is removed only if it holds nothing: no uncommitted changes and no
#   commits that main doesn't have, like the ones the app creates ahead of time;
# - the rest, such as an unrelated session with work in it, are kept.
# Remote branches and open pull requests are not touched.
function ConvertTo-GitPath([string]$p) { return ($p -replace '\\', '/').TrimEnd('/') }
function Test-DemoBranch([string]$name) { return ($name -like '*-restock*') -or ($name -like '*-search*') }
function Test-EmptyWorktree([string]$path) {
    $changes = @(git -C $path status --porcelain)
    if ($LASTEXITCODE -ne 0 -or $changes.Count -gt 0) { return $false }
    $ahead = ((git -C $path rev-list --count main..HEAD) | Out-String).Trim()
    return ($LASTEXITCODE -eq 0 -and $ahead -eq '0')
}
# Windows can't rename a folder while a program has it, or a file in it, open. Removing such a
# folder fails halfway and leaves it empty, which breaks the program using it.
function Test-InUse([string]$path) {
    $name = Split-Path $path -Leaf
    try { Rename-Item -LiteralPath $path -NewName "$name.reset-check" -ErrorAction Stop } catch { return $true }
    Rename-Item -LiteralPath "$path.reset-check" -NewName $name -ErrorAction Stop
    return $false
}
function Get-Worktrees {
    $list = @()
    $entry = $null
    foreach ($line in @(git worktree list --porcelain) + '') {
        if ($line.StartsWith('worktree ')) {
            $entry = @{ Path = ConvertTo-GitPath $line.Substring(9); Branch = '' }
        } elseif ($entry -and $line.StartsWith('branch refs/heads/')) {
            $entry.Branch = $line.Substring(18)
        } elseif ($entry -and $line -eq '') {
            $list += $entry
            $entry = $null
        }
    }
    return $list
}

if ($env:USERPROFILE) {
    $wtRoot = ConvertTo-GitPath (Join-Path $env:USERPROFILE '.copilot\repos\copilot-worktrees\copilot-app-intellij-demo')
    $top = ConvertTo-GitPath ((git rev-parse --show-toplevel) | Out-String).Trim()
    foreach ($w in @(Get-Worktrees)) {
        $wt = $w.Path
        if ($wt -ieq $top) { continue }
        if ($wt -match '(^|/)\.\.?(/|$)') { continue }
        if (-not $wt.StartsWith($wtRoot + '/', [System.StringComparison]::OrdinalIgnoreCase)) { continue }
        $isDemo = Test-DemoBranch $w.Branch
        if (-not $isDemo -and -not (Test-EmptyWorktree $wt)) {
            Write-Host "Kept Copilot app worktree (not part of the demo, and it has changes or commits that main doesn't have): $wt"
            continue
        }
        if (Test-InUse $wt) {
            if ($isDemo) {
                Write-Host "Kept Copilot app worktree, because a program has it open. Close it, such as its IntelliJ IDEA window, and run the reset again: $wt"
            } else {
                Write-Host "Kept Copilot app worktree, because a program has it open, such as the GitHub Copilot app, which keeps one ready for its next session: $wt"
            }
            continue
        }
        if ($isDemo) {
            git worktree remove --force $wt
        } else {
            git worktree remove $wt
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
$checkedOut = New-Object 'System.Collections.Generic.Dictionary[string,string]' ([StringComparer]::Ordinal)
foreach ($w in @(Get-Worktrees)) { if ($w.Branch) { $checkedOut[$w.Branch] = $w.Path } }
$branches = @(git for-each-ref --format='%(refname:short)' 'refs/heads/*-restock*' 'refs/heads/*-search*')
foreach ($branch in $branches) {
    if (-not $branch -or $branch -eq $current) { continue }
    if ($checkedOut.ContainsKey($branch)) {
        Write-Host "Kept local branch $branch, because it's checked out in another worktree: $($checkedOut[$branch])"
        continue
    }
    git branch -D $branch | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Deleted local branch: $branch"
    } else {
        Write-Host "Could not delete local branch: $branch"
    }
}
Write-Host 'Remote branches and open pull requests are not touched. Close them in GitHub.'

Write-Host "Reset to ${tag}: $(git log -1 --format='%h %s')"
