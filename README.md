<div align="center">

# SECRET
### TRAVEL EXPENSE MANAGER

**Shared journeys. Clear expenses. Fair settlements.**

A standalone Android experience by **Openroot Systems** — built with Kotlin and Jetpack Compose.

<br/>

[![Android](https://img.shields.io/badge/PLATFORM-ANDROID-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/BUILT_WITH-KOTLIN-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-JETPACK_COMPOSE-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Version](https://img.shields.io/badge/VERSION-1.0.0-4169E1?style=for-the-badge)](https://github.com/COMEONSOM/secret-by-openroot-systems/releases/tag/v1.0.0)
[![Offline](https://img.shields.io/badge/CORE_FEATURES-OFFLINE-222222?style=for-the-badge&logo=android&logoColor=white)](#offline-first-by-design)

<br/>

[![Download for Android](https://img.shields.io/badge/↓_DOWNLOAD_FOR_ANDROID-24C99A?style=for-the-badge&logo=android&logoColor=071B17)](https://github.com/COMEONSOM/secret-by-openroot-systems/releases/download/v1.0.0/Secret-v1.0.0.apk)
[![View Releases](https://img.shields.io/badge/VIEW_ALL_RELEASES-242938?style=for-the-badge&logo=github&logoColor=white)](https://github.com/COMEONSOM/secret-by-openroot-systems/releases)

</div>

---

## ✦ Overview

**Secret** is a native Android app for organising shared trip expenses without the spreadsheet juggling. Add participants, record who paid, choose how each expense is distributed, and review balances and settlements in one place.

Built as an independent product by **Openroot Systems**, Secret runs locally on the device. It does not depend on the Openroot Systems website at runtime, and its core expense-management features do not require an internet connection.

> **Made for groups that want the trip memories — not the confusion over money.**

## ✦ What you can do

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🧭 Trip setup</h3>
      Create a trip, give it a name, and lock the trip details before recording expenses.
    </td>
    <td width="50%" valign="top">
      <h3>👥 Group management</h3>
      Add and manage up to <strong>75 participants</strong> in a trip.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>💳 Flexible payments</h3>
      Record expenses paid by one person or split a payment across multiple payers.
    </td>
    <td width="50%" valign="top">
      <h3>⚖️ Expense distribution</h3>
      Choose automatic equal splitting or enter a manual distribution for each expense.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>📊 Balances & settlements</h3>
      Review contributions, balances and settlement summaries to understand who owes whom.
    </td>
    <td width="50%" valign="top">
      <h3>📄 PDF reports</h3>
      Export a trip expense report using Android's system Save As document picker.
    </td>
  </tr>
</table>

### More built-in capabilities

- Up to **500 expense entries** per trip.
- Paise-based automatic equal splitting to preserve the smallest currency unit.
- Validation to ensure payer totals and distribution totals match the expense amount.
- Expense history with editing, edit counts, selective deletion and undo.
- Interface language options: **English, Hindi and Bengali**.
- Openroot's restrained black-and-white visual identity with Royal Blue primary actions.

## ✦ Product principles

| Principle | How Secret handles it |
|---|---|
| **Local-first** | Trip details, members and expenses are stored in the app's private local storage. |
| **No website dependency** | The Android app is a separate native project and does not rely on the website at runtime. |
| **Offline core** | Internet access is not required for core expense-management features. |
| **Transparent calculations** | Payer totals and distribution totals are validated against the recorded expense amount. |
| **User-controlled reports** | PDF export opens Android's Save As document picker. |

## ✦ Technology

| Layer | Technology |
|---|---|
| Language | Kotlin `2.2.21` |
| UI | Jetpack Compose |
| Android Gradle Plugin | `8.13.2` |
| Build system | Gradle `8.13` |
| Compile / Target SDK | Android API `36` |
| Minimum Android version | Android `8.0` (API `26`) |
| JDK | `17` or newer |
| Persistence | App-private local preferences storage |

## ✦ Project structure

```text
OpenrootTravelExpenseManager/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/openroot/travelmanager/
│       │   ├── MainActivity.kt
│       │   ├── data/
│       │   │   └── ExpenseRepository.kt
│       │   ├── model/
│       │   │   └── Models.kt
│       │   ├── ui/
│       │   │   ├── AppStrings.kt
│       │   │   └── TravelExpenseApp.kt
│       │   └── util/
│       │       └── PdfExporter.kt
│       └── res/                 # App icons, wordmark and launcher resources
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── gradlew.bat
```

## ✦ Get started

### Requirements

Before building, make sure you have:

- JDK **17 or newer**.
- Android SDK Platform **36**.
- Android SDK Build-Tools and Platform-Tools.
- An internet connection for the initial Gradle and dependency download.

The Gradle wrapper is included in the project. The wrapper uses Gradle `8.13`; it can download the required distribution on first use. Once dependencies are available locally, core app development and use can continue offline.

### Option A — Android Studio

1. Download or clone this repository and open the project folder in Android Studio.
2. Choose **Open** — do not create a new project.
3. Select the folder containing `settings.gradle.kts`.
4. Allow Gradle Sync to complete.
5. If prompted, install Android SDK Platform 36 and the required Build-Tools through **Tools → SDK Manager**.

**Build a debug APK:**

1. Open **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Wait for the build to finish and select **Locate** in the notification.
3. Find the APK at:

   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

### Option B — VS Code or terminal

Open the project root — the folder containing `settings.gradle.kts` — in VS Code. Use its integrated terminal.

**Windows PowerShell:**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux:**

```bash
./gradlew assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

To run the available unit tests:

```powershell
# Windows
.\gradlew.bat test

# macOS / Linux
./gradlew test
```

> **VS Code note:** VS Code can be used as the code editor and Gradle command environment. Android Studio remains useful for SDK and emulator management, Compose previews and Android-specific debugging tools.

## ✦ Install on an Android device

1. Build the debug APK, or download the signed APK from the Releases section.
2. Transfer the APK to your Android device or download it directly on the device.
3. Open the APK and follow Android's installation prompts.
4. Android may ask you to allow installation from the app or browser used to open the file.

For USB installation and debugging, enable **Developer options** and **USB debugging** on the device, connect it to your computer, and use Android Studio or ADB.

## ✦ Create a signed release

For a distributable release APK:

1. In Android Studio, select **Build → Generate Signed Bundle / APK**.
2. Choose **APK**.
3. Create a keystore or select the existing release keystore.
4. Select the `release` build variant and complete the signing wizard.
5. Locate the generated signed APK from the build notification.

**Protect the signing key:** Keep the `.jks` / `.keystore` file and its passwords outside the repository. Back them up securely. Never commit signing credentials to Git or upload them as release assets. Future updates to the same app identity must use the appropriate existing signing key.

### Latest release

The current published version is **v1.0.0**.

<div align="center">

[![Download Secret v1.0.0](https://img.shields.io/badge/GET_SECRET_v1.0.0-DOWNLOAD-24C99A?style=for-the-badge&logo=android&logoColor=071B17)](https://github.com/COMEONSOM/secret-by-openroot-systems/releases/download/v1.0.0/Secret-v1.0.0.apk)

</div>

## ✦ Offline-first by design

Secret stores trip details, participants and expenses in the app's private local storage. This data is **not uploaded** to the Openroot Systems website or a cloud database.

A few things to know:

- Android app data is separate from browser `localStorage`; existing web records are not imported automatically.
- The app does not currently synchronise trips across multiple phones or with the website.
- Clearing app data or uninstalling the app can remove locally stored records.
- Export important trip reports as PDFs and keep your own backups.

## ✦ PDF export notes

- PDF export uses Android's Save As document picker.
- The initial native version produces an English-labelled report.
- Trip, participant and expense names are printed as entered.
- Android system fonts provide script fallback for Hindi and Bengali names.

## ✦ Troubleshooting

<details>
  <summary><strong>Gradle Sync fails</strong></summary>
  <p>Check your internet connection, confirm that JDK 17 or newer is selected in the Gradle settings, and try syncing again.</p>
</details>

<details>
  <summary><strong>Android SDK Platform 36 is missing</strong></summary>
  <p>Open <strong>Tools → SDK Manager → SDK Platforms</strong>, install Android 16 / API 36, and make sure Android SDK Build-Tools and Platform-Tools are installed.</p>
</details>

<details>
  <summary><strong>Previous test data appears in the app</strong></summary>
  <p>Trip data is stored locally. Use the in-app full-delete option to clear it. Uninstalling and reinstalling may also remove local app data.</p>
</details>

<details>
  <summary><strong>PDF Save As opens but no file appears</strong></summary>
  <p>Choose a destination folder in Android's document picker and confirm the Save action.</p>
</details>

## ✦ App identity

| Property | Value |
|---|---|
| Product | **Secret** |
| Product category | Travel Expense Manager |
| Publisher | Openroot Systems |
| Application ID | `com.openroot.travelmanager` |
| Current version | `1.0.0` |
| Minimum Android | API 26 · Android 8.0 |
| Compile / Target SDK | API 36 |

---

<div align="center">

**SECRET**  ·  *by Openroot Systems*

<sub>Smart Travel Expense Management System</sub>

<sub>Built for simpler group travel. Designed for clearer shared spending.</sub>

</div>
