# Openroot Travel Expense Manager — Native Android

A standalone Android application written in **Kotlin + Jetpack Compose**. It is a separate project and does not modify or depend on the Openroot Systems website at runtime.

## What is included

- Native Android UI with Openroot's black/white identity, Royal Blue primary actions and the supplied Openroot icon/wordmark.
- English, Hindi and Bengali interface language options.
- Trip name creation and locking before expenses can be saved.
- Up to 75 trip members and up to 500 expense entries.
- Single-payer and multiple-payer entries.
- Exact paise-based automatic equal split and manual distribution.
- Validation that payer totals and distribution totals match the expense amount.
- Expense history, balance calculations, settlements, edit counts, selective deletion and undo.
- PDF export through Android's Save As document picker.
- Local offline persistence in the app's private preferences storage. Internet is not required for core features.

## Project structure

```text
OpenrootTravelExpenseManager/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/openroot/travelmanager/
│       │   ├── MainActivity.kt
│       │   ├── data/ExpenseRepository.kt
│       │   ├── model/Models.kt
│       │   ├── ui/AppStrings.kt
│       │   ├── ui/TravelExpenseApp.kt
│       │   └── util/PdfExporter.kt
│       └── res/ (Openroot icon, wordmark, launcher resources)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/wrapper/gradle-wrapper.properties
├── gradlew
└── gradlew.bat
```

## Requirements

- Android Studio (a current stable version).
- Android SDK Platform 36 and Android SDK Build-Tools installed from Android Studio's SDK Manager.
- JDK 17 or newer. Android Studio's bundled JDK is suitable.
- Internet for the first Gradle/dependency download. After dependencies are downloaded, core app use is offline.

## Open the project

1. Download and extract this ZIP to a normal folder, for example `C:\Projects\OpenrootTravelExpenseManager`.
2. Start Android Studio.
3. Choose **Open** (not *New Project*).
4. Select the extracted `OpenrootTravelExpenseManager` folder — the folder containing `settings.gradle.kts`.
5. Accept the Gradle sync prompt. The first sync may download Gradle and Android dependencies.
6. If Android Studio says Android SDK 36 is missing, open **Tools → SDK Manager → SDK Platforms**, enable Android 16 / API 36, then apply. Under **SDK Tools**, ensure Android SDK Build-Tools and Platform-Tools are installed.

## Build a debug APK in Android Studio

1. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Wait for the build to finish.
3. In the Build notification, select **Locate**.
4. The APK is normally at:

   `app/build/outputs/apk/debug/app-debug.apk`

The debug APK can be installed on an Android phone for testing. Android may ask you to allow installation from the file manager or browser you used to open it.

## Build from the VS Code terminal (Windows)

Open the extracted project folder in VS Code. Open **Terminal → New Terminal**, then run:

```powershell
.\gradlew.bat assembleDebug
```

The APK will be written to:

```text
app\build\outputs\apk\debug\app-debug.apk
```

On macOS/Linux, run:

```bash
./gradlew assembleDebug
```

The included Gradle bootstrap scripts use a locally installed Gradle if present; otherwise they download and verify Gradle 8.13 on first use.

## Install on a phone

- Copy `app-debug.apk` to the Android phone, open it and follow the installation prompt; or
- Connect the phone with USB debugging enabled, select it in Android Studio and press **Run**.

For USB debugging, enable Developer options on the phone by tapping **Build number** seven times, then enable **USB debugging** under Developer options.

## Create a signed release APK

For a distributable APK:

1. In Android Studio select **Build → Generate Signed Bundle / APK**.
2. Choose **APK**.
3. Create a new keystore (store it safely; do not commit it to source control) or select an existing one.
4. Choose the `release` build variant and finish the wizard.
5. Android Studio will show the signed APK output location.

Keep the keystore and passwords backed up securely. Losing the signing key can prevent you from updating the same installed app identity later.

## App identity

- Display name: `Openroot Travel Expense`
- Application ID: `com.openroot.travelmanager`
- Version: `1.0.0`
- Minimum Android: API 26 (Android 8.0)
- Target/compile SDK: API 36
- Android Gradle Plugin: 8.13.2 · Kotlin: 2.2.21 · Gradle: 8.13

## Offline data and limitations

- Trip details, members and expenses are saved locally in this app's private storage. They are not uploaded to Openroot's website or a cloud database.
- The Android app's local data is separate from browser `localStorage`; existing web records are not automatically imported.
- Clearing app data or uninstalling the app can remove locally stored records. Export important reports as PDFs and keep backups.
- The initial native version exports an English-labelled PDF report. Trip, member and expense names are printed as entered; Android's system fonts provide script fallback for Hindi/Bengali names.
- The app does not currently synchronize records between multiple phones or the website.

## Troubleshooting

**Gradle sync fails:** Check the internet connection, confirm JDK 17+ is selected under **Settings → Build, Execution, Deployment → Build Tools → Gradle**, and retry sync.

**SDK 36 missing:** Install Android SDK Platform 36 and Build-Tools in SDK Manager.

**APK installs but old test data is present:** This is expected if the same application ID is already installed. Use the in-app full-delete option to clear its trip data. Uninstalling/reinstalling may also remove local data.

**PDF save dialog opens but no file is created:** Choose a folder and confirm the Save action in Android's document picker.
