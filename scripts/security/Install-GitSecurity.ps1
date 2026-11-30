[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
Set-Location $repoRoot

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw 'Git is required but was not found on PATH.'
}

$version = '8.30.1'
$toolsDirectory = Join-Path $repoRoot '.tools'
$gitleaksDirectory = Join-Path $toolsDirectory 'gitleaks'
$gitleaksExe = Join-Path $gitleaksDirectory 'gitleaks.exe'

if (-not (Test-Path -LiteralPath $gitleaksExe)) {
    New-Item -ItemType Directory -Force -Path $gitleaksDirectory | Out-Null
    $asset = "gitleaks_${version}_windows_x64.zip"
    $releaseBase = "https://github.com/gitleaks/gitleaks/releases/download/v$version"
    $zipPath = Join-Path $env:TEMP $asset
    $checksumsPath = Join-Path $env:TEMP "gitleaks_${version}_checksums.txt"
    Invoke-WebRequest -Uri "$releaseBase/$asset" -OutFile $zipPath
    Invoke-WebRequest -Uri "$releaseBase/gitleaks_${version}_checksums.txt" -OutFile $checksumsPath
    $checksumLine = (Get-Content -LiteralPath $checksumsPath) | Where-Object { $_ -match [regex]::Escape($asset) } | Select-Object -First 1
    $expected = ($checksumLine -split '\s+')[0]
    if ([string]::IsNullOrWhiteSpace($expected)) { throw 'Could not find the release checksum for Gitleaks.' }
    $actual = (Get-FileHash -Algorithm SHA256 -LiteralPath $zipPath).Hash.ToLowerInvariant()
    if ($actual -ne $expected.ToLowerInvariant()) { throw 'Gitleaks checksum verification failed.' }
    Expand-Archive -LiteralPath $zipPath -DestinationPath $gitleaksDirectory -Force
}

git config --local core.hooksPath .githooks
& $gitleaksExe version
Write-Host 'Git security hooks are active. Run scripts/security/Test-GitSecurity.ps1 to validate.'
