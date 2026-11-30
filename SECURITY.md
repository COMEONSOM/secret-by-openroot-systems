# Security policy

## Before committing

Use the normal workflow: `git status`, `git add .`, and `git commit`. The repository-local hooks scan staged changes with Gitleaks and block a commit if a potential secret is found. A pre-push hook scans Git history before publication. Neither hook permits a missing scanner.

After cloning, run `powershell -ExecutionPolicy Bypass -File scripts/security/Install-GitSecurity.ps1`, then `scripts/security/Test-GitSecurity.ps1`. Do not use `--no-verify` or `SKIP=gitleaks`.

## Never commit

Signing keys (`.jks`, `.keystore`, `.p12`, `.pfx`), signing/password property files, `local.properties`, `.env*` files other than a placeholder-only `.env.example`, service-account credentials, APK/AAB outputs, local databases, user exports, backups, or logs must stay local or in an approved secret manager.

Store the Android release keystore and passwords outside this repository and use local/CI secret injection for signing. APKs belong in GitHub Releases, not source control. A value packaged into an APK is not secret.

## If a commit is blocked

Remove the credential from the staged content, rotate it if it is real, and stage the corrected file. Do not add broad allowlists. A narrowly scoped exception needs security review and must never match a real credential.

## If a secret was committed

Revoke or rotate it immediately. Identify affected commits without printing the value. Notify repository administrators and obtain explicit approval before using an audited history-rewrite process; this setup never rewrites history automatically.
