# GitHub Pre-Push Security Audit

Audit date: 2026-11-30 (Asia/Kolkata)

## Result: NOT READY

This directory is not a Git working tree: no `.git` directory was present. Therefore the Git index, tracked-file list, branches/remotes, and commit history could not be inspected. Do not push from this copy until it is placed in or re-cloned from the intended repository and the history checks below are completed.

## Filesystem and source review

- No API keys, tokens, passwords, private-key blocks, signing-password settings, or credential-pattern matches were found in authored source, Gradle files, resources, scripts, or configuration files. Values were not printed during the audit.
- `local.properties` exists and contains a machine-specific Android SDK path. It was already ignored and must remain local.
- Generated Gradle state, IDE state, build output, test/lint reports, and a local debug APK exist. They are ignored by the existing build/IDE rules; APKs are now explicitly ignored as defense in depth.
- No keystore, service-account JSON, certificate, database, backup, or log file was found outside generated build output.
- `secret_logo_white.png` is a branding asset despite its filename; it is not treated as a credential. Confirm it is licensed for public distribution before pushing.

## Android security review

- Manifest declares no permissions and no network-security override or cleartext setting.
- The sole exported component is `MainActivity`, correctly exported because it is the launcher activity. No other exported components were declared.
- App data uses `MODE_PRIVATE` SharedPreferences. `android:allowBackup="true"` remains enabled; Android backup/transfer can include app data subject to platform backup rules. This is a privacy consideration for expense data, not a credential exposure. Make a product decision before release; it was not changed to preserve behavior.
- No release signing configuration was found. This prevents a private signing key from being embedded in the project. Configure signing only from local/CI secrets when a release build is introduced.
- Dependencies use trusted repositories only (`google()`, `mavenCentral()`, Gradle Plugin Portal). Dependency vulnerability status requires a current dependency scanner or Git-hosting alert service after the repository is available.
- **Supply-chain risk:** `gradlew.bat` is a custom bootstrapper rather than the standard generated Gradle wrapper. It downloads and extracts Gradle via PowerShell with execution-policy bypass, even though it checks a hard-coded SHA-256. Treat this as a review item before public distribution. Regenerate and review the official Gradle wrapper from a trusted development environment, or document and independently review this bootstrapper. It was not modified in this maintenance audit.
- The app produces local PDFs/expense exports. Do not add generated exports, device backups, or user data to the repository.

## `.gitignore` changes

Added exclusions for signing keys/certificates, signing and credential property files, environment files (while retaining `.env.example` and `.env.sample`), Firebase/service-account configuration, local databases, logs/backups, APK/AAB artifacts, and captures/exports. No credentials or application behavior were modified.

## Git history and index

Not inspected: this folder has no Git metadata. An ignore rule does not remove an existing tracked secret or a historical secret. In the intended clone, run the commands below before pushing. If a real secret is found in current or historical commits, revoke/rotate it immediately and use an approved history-rewrite process only after explicit authorization.

## Verification

- Secret-pattern scan: completed across authored source, Gradle/configuration files, resources, and local files (with generated build and binary content handled as artifacts); no credential-pattern match was found. Secret values were never printed.
- Ignore rules: reviewed against `local.properties`, `**/build/`, generated APKs, signing-file names, credential property names, environment files, service-account names, databases, and exports. `git check-ignore` cannot run because Git refuses to operate outside a repository; verify it again in the intended clone.
- Gradle tests and debug build: **not run**. `gradlew.bat testDebugUnitTest assembleDebug --no-daemon` exited before Gradle launched with a missing-path/batch parsing error. The custom bootstrap Gradle launcher was absent, and neither `JAVA_HOME` nor a `java`, `jar`, or `gradle` command was available in this environment.
- No files were staged, committed, pushed, deleted, or moved.

## Safe-to-push scope after Git verification

Project source under `app/src/`, Gradle wrapper and build scripts, documentation, `.gitignore`, and this audit report are intended to be safe to review for push. Keep local: `local.properties`, `.gradle/`, `.idea/`, all `**/build/` contents (including debug APK), signing material, environment/secret config, service accounts, databases, logs, backups, captures, and exports.

## Required next actions

1. Use the intended Git clone (or initialize this directory only if that is your deliberate workflow), then inspect index and history.
2. Install/configure a supported JDK (Java 17 for this project), regenerate/review the Gradle wrapper from a trusted source, then run `./gradlew testDebugUnitTest assembleDebug` (or the Windows equivalent).
3. Review `git status`, `git diff --check`, and `git ls-files` before staging. Do not use `git add .` blindly.
4. If history contains a credential, rotate it first; then decide whether an authorized history rewrite is necessary.

Suggested review commands (do not run them from this non-repository copy):

```powershell
git status --short
git ls-files
git log --all --oneline
git log --all -S "<redacted-secret-identifier>" -- .
git check-ignore -v -- local.properties app/build/outputs/apk/debug/secret.apk keystore.properties
git diff --check
```
