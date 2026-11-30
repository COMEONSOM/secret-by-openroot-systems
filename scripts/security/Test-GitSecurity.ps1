[CmdletBinding()]
param([switch]$SkipScans)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
Set-Location $repoRoot
$failed = $false
function Assert-Condition([bool]$condition, [string]$message) {
    if ($condition) { Write-Host "PASS: $message" } else { Write-Error "FAIL: $message"; $script:failed = $true }
}

foreach ($rule in @('.gradle/', '**/build/', 'app/release/', '*.jks', '*.keystore', 'key.properties', 'local.properties', '.env', '.env.*', '*.apk', '*.aab')) {
    Assert-Condition ((Get-Content .gitignore) -contains $rule) ".gitignore contains $rule"
}
foreach ($path in @('local.properties', 'app/release/output-metadata.json', 'example.jks', 'example.apk')) {
    git check-ignore -q -- $path
    Assert-Condition ($LASTEXITCODE -eq 0) "$path is ignored"
}

$trackedForbidden = git ls-files -- '*.jks' '*.keystore' '*.p12' '*.pfx' 'local.properties' 'key.properties' 'keystore.properties' 'signing.properties' '*.apk' '*.aab' 'app/release/**'
Assert-Condition ([string]::IsNullOrWhiteSpace(($trackedForbidden -join ''))) 'no known sensitive or generated artifacts are tracked'
Assert-Condition ((git config --local --get core.hooksPath) -eq '.githooks') 'repository hooks path is configured'
Assert-Condition ((Test-Path .githooks/pre-commit) -and (Test-Path .githooks/pre-push)) 'required Git hooks exist'

$signingFilesInRepository = Get-ChildItem -Recurse -Force -File -Include '*.jks','*.keystore','*.p12','*.pfx','key.properties','keystore.properties','signing.properties' |
    Where-Object { $_.FullName -notmatch '\\.git\\' }
Assert-Condition ($signingFilesInRepository.Count -eq 0) 'private signing files are outside the repository'

if (Test-Path .env.example) {
    $invalidExampleLines = Get-Content .env.example | Where-Object {
        $_ -notmatch '^\s*(#.*)?$' -and $_ -notmatch '^\s*[A-Za-z_][A-Za-z0-9_]*\s*=\s*(<[^>]+>|CHANGE_ME|REPLACE_ME|YOUR_[A-Z0-9_]+)?\s*$'
    }
    Assert-Condition ($invalidExampleLines.Count -eq 0) '.env.example contains placeholders only'
} else {
    Write-Host 'PASS: no .env.example is required by this project'
}

$gitleaksCommand = Get-Command gitleaks -ErrorAction SilentlyContinue
$gitleaksPath = if ($gitleaksCommand) { $gitleaksCommand.Source } else { $null }
if (-not $gitleaksPath) {
    $candidate = Join-Path $repoRoot '.tools\gitleaks\gitleaks.exe'
    if (Test-Path $candidate) { $gitleaksPath = $candidate }
}
Assert-Condition (-not [string]::IsNullOrWhiteSpace($gitleaksPath)) 'Gitleaks is installed'
if ($gitleaksPath -and -not $SkipScans) {
    & $gitleaksPath dir --redact --exit-code 1 .
    Assert-Condition ($LASTEXITCODE -eq 0) 'working tree has no Gitleaks findings'
    & $gitleaksPath git --redact --exit-code 1 --log-opts='--all' .
    Assert-Condition ($LASTEXITCODE -eq 0) 'Git history has no Gitleaks findings'
    & $gitleaksPath git --staged --redact --exit-code 1 .
    Assert-Condition ($LASTEXITCODE -eq 0) 'staged changes have no Gitleaks findings'
}

if ($failed) { exit 1 }
Write-Host 'Security validation passed.'
