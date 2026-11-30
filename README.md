<div align="center">

# SECRET
### TRAVEL EXPENSE MANAGER

**Shared journeys. Clear expenses. Fair settlements.**

A standalone Android application by **Openroot Systems** — built with Kotlin and Jetpack Compose.

<br/>

[![Android](https://img.shields.io/badge/PLATFORM-ANDROID-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/BUILT_WITH-KOTLIN-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-JETPACK_COMPOSE-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Version](https://img.shields.io/badge/VERSION-1.0.0-4169E1?style=for-the-badge)](https://github.com/COMEONSOM/secret-by-openroot-systems/releases/tag/v1.0.0)
[![Offline](https://img.shields.io/badge/CORE_FEATURES-OFFLINE-222222?style=for-the-badge&logo=android&logoColor=white)](#data-storage-and-limitations)

<br/>

[![Download for Android](https://img.shields.io/badge/↓_DOWNLOAD_FOR_ANDROID-24C99A?style=for-the-badge&logo=android&logoColor=071B17)](https://github.com/COMEONSOM/secret-by-openroot-systems/releases/download/v1.0.0/Secret-v1.0.0.apk)
[![View Releases](https://img.shields.io/badge/VIEW_ALL_RELEASES-242938?style=for-the-badge&logo=github&logoColor=white)](https://github.com/COMEONSOM/secret-by-openroot-systems/releases)

</div>

---

## Project Overview

**Secret** is a native Android application engineered for organizing shared group travel expenses. It provides participant management, single and multi-payer expense recording, automatic and manual distribution modes, and deterministic balance and settlement calculations.

Developed as an independent product by **Openroot Systems**, Secret operates locally on the device, ensuring full offline availability and data privacy without cloud backend dependencies.

## Core Features

- **Trip Management**: Trip initialization, naming, and locking mechanism for finalized expense reports.
- **Participant Management**: Add, manage, and track up to 75 participants per trip.
- **Flexible Payer Support**: Record expenses paid by a single member or distributed across multiple payers.
- **Expense Distribution**: Choose between automatic equal splitting (precise to the paisa) or manual distribution entry.
- **Expense History & Editing**: Review recorded expenses, edit entry titles and details, track edit counts, and perform selective deletion with undo support.
- **Settlement Engine**: Calculate net contributions and generate optimized debt settlement instructions (who owes whom).
- **PDF Report Export**: Generate native PDF expense reports utilizing Android system document storage APIs.
- **Multi-Language Support**: Runtime interface localization for English, Hindi, and Bengali.
- **Local Persistence**: Secure app-private local JSON serialization storage via `SharedPreferences`.

## Technology Stack

| Layer | Component & Version |
|---|---|
| Language | Kotlin `2.2.21` |
| UI Toolkit | Jetpack Compose (BOM `2025.12.00`) |
| Android Gradle Plugin | `9.5.3` |
| Kotlin Gradle Plugin | `2.2.21` |
| Build System | Gradle `9.6.0` |
| Compile / Target SDK | API `36` (Android 16+) |
| Minimum SDK | API `26` (Android 8.0) |
| JDK Requirement | Java `17` or newer |
| Persistence | App-private local storage (`SharedPreferences`) |

## Project Architecture

The application follows a clean, modular structure centered around Jetpack Compose and local repository patterns:

- `MainActivity.kt`: Entry point hosting the Compose runtime, window configuration, and theme initialization.
- `TravelExpenseApp.kt`: Main application UI container implementing scaffold layouts, tab routing (Add, Summary, Members), and state management.
- `ExpenseRepository.kt`: Local data access layer handling serialization, deserialization, and persistence of `AppSnapshot` records in `SharedPreferences`.
- `Models.kt`: Domain data models (`ExpenseRecord`, `AppSnapshot`, `NetContribution`, `Settlement`, `TripSummary`) and calculation utilities (`ExpenseCalculator`).
- `AppStrings.kt`: Multi-language dictionary and localization resolution functions for English, Hindi, and Bengali.
- `PdfExporter.kt`: Native PDF document generator rendering structured summaries and history reports.

## Repository Structure

```text
OpenrootTravelExpenseManager/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/openroot/travelmanager/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/
│       │   │   │   └── ExpenseRepository.kt
│       │   │   ├── model/
│       │   │   │   └── Models.kt
│       │   │   ├── ui/
│       │   │   │   ├── AppStrings.kt
│       │   │   │   ├── TravelExpenseApp.kt
│       │   │   │   └── TravelExpensePreviews.kt
│       │   │   └── util/
│       │   │       └── PdfExporter.kt
│       │   └── res/
│       └── test/
│           └── java/com/openroot/travelmanager/model/
│               └── ExpenseCalculatorTest.kt
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── gradlew
└── gradlew.bat
```

## Development Setup

### Prerequisites

- JDK **17** or newer installed and configured in system path.
- Android SDK Platform **36** with corresponding Build-Tools and Platform-Tools.
- Android Studio or any compatible IDE (VS Code with terminal).

### Setup Steps

1. Clone the repository locally.
2. Open the project root folder in your IDE.
3. Ensure JDK 17 is selected for Gradle JDK settings.
4. Synchronize Gradle dependencies using the included Gradle wrapper (`gradlew`).

## Build Instructions

### Build Debug APK

**Windows PowerShell:**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux:**

```bash
./gradlew assembleDebug
```

Output APK path:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Run Unit Tests

**Windows PowerShell:**

```powershell
.\gradlew.bat test
```

**macOS / Linux:**

```bash
./gradlew test
```

## Release and Signing

For production release builds:

1. Configure a release keystore (`.jks`) and signing credentials in `app/build.gradle.kts` using environment variables or local properties.
2. Execute the release build task:

   ```powershell
   .\gradlew.bat assembleRelease
   ```

3. Ensure signing keys and passwords are never committed to version control.

## Data Storage and Limitations

- **Local Storage**: All trip names, participants, and expense records are stored locally within app-private storage.
- **Cloud Synchronization**: There is no cloud backend or automatic cross-device synchronization.
- **Backup Limitations**: Data backup relies on Android system backup policies or manual PDF report generation. Uninstalling the application or clearing app data removes local records.

## Security

- Private application data is sandboxed within the Android runtime environment.
- Signing keystores and release credentials must remain excluded via `.gitignore` configurations.
- Dependencies are managed with explicit version constraints.

## Contribution Guidelines

1. Fork the repository and create a feature branch (`feature/your-feature-name`).
2. Adhere to Kotlin and Jetpack Compose coding standards.
3. Verify all unit tests pass (`.\gradlew.bat test`).
4. Submit a pull request detailing the architectural or feature additions.

## Troubleshooting

- **Gradle Sync Failures**: Verify that JDK 17 is active and internet access is available for initial dependency resolution.
- **Missing SDK API 36**: Open Android Studio SDK Manager and install API 36 platform and build tools.
- **Build Resource Errors**: Ensure all image resources in `res/drawable-nodpi` follow lowercase naming conventions (`[a-z0-9_]+`).

## App Identity

| Property | Value |
|---|---|
| Product Name | **Secret** |
| Product Category | Travel Expense Manager |
| Publisher | Openroot Systems |
| Application ID | `com.openroot.travelmanager` |
| Current Version | `1.0.0` |
| Minimum Android SDK | API 26 (Android 8.0) |
| Compile / Target SDK | API 36 |

---

<div align="center">

**SECRET**  ·  *by Openroot Systems*

<sub>Smart Travel Expense Management System</sub>

</div>
