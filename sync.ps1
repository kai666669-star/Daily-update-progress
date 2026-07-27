$ErrorActionPreference = "Stop"

$repoRoot = $PSScriptRoot
$normalGit = Join-Path $repoRoot ".git"
$codexGit = Join-Path $repoRoot ".codex-git"

if (Test-Path (Join-Path $normalGit "config")) {
    $gitArgs = @("-c", "http.sslBackend=openssl", "-C", $repoRoot)
} else {
    $gitArgs = @("-c", "http.sslBackend=openssl", "--git-dir", $codexGit, "--work-tree", $repoRoot)
}

git @gitArgs status
git @gitArgs pull
git @gitArgs add .

$changes = git @gitArgs status --porcelain
if (-not $changes) {
    Write-Host "No changes to commit."
    exit 0
}

$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm"
git @gitArgs commit -m "Daily sync $timestamp"
git @gitArgs push
