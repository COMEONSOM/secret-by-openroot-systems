# Git security operations

This project uses official Gitleaks `v8.30.1`, pinned in `.pre-commit-config.yaml`. The primary local enforcement is `.githooks/pre-commit`, which scans the exact staged diff, and `.githooks/pre-push`, which scans all reachable history. Both fail closed when Gitleaks is unavailable.

Run the installer once per clone:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/security/Install-GitSecurity.ps1
scripts/security/Test-GitSecurity.ps1
```

The installer downloads the official Windows x64 release, validates its published SHA-256 checksum, keeps it in ignored `.tools/gitleaks`, and configures `core.hooksPath=.githooks` locally. Hooks do not require an IDE.

For release signing, retain the original keystore and backups outside the repository. Configure passwords only through local ignored configuration or CI secrets. Publish generated APK/AAB files through GitHub Releases.
