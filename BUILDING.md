# Beginner workflow: from Kotlin project to APK

Think of this just like a website project in VS Code: the project is a folder containing code, configuration and assets. Android Studio is the Android equivalent of the build environment that turns this source folder into an installable package.

## 1. Edit code

You can open the extracted `OpenrootTravelExpenseManager` folder in VS Code and edit the `.kt` files. The main files are:

- `ui/TravelExpenseApp.kt` — screen layout, forms, tabs and user interactions.
- `ui/AppStrings.kt` — English/Hindi/Bengali labels and messages.
- `model/Models.kt` — expense data structures, equal split and settlement calculations.
- `data/ExpenseRepository.kt` — offline save/load logic.
- `util/PdfExporter.kt` — PDF report generation.
- `MainActivity.kt` — Android app entry point and theme.

## 2. Build the APK

Use Android Studio's **Build → Build Bundle(s) / APK(s) → Build APK(s)** command, or use the VS Code terminal:

```powershell
.\gradlew.bat assembleDebug
```

## 3. Find the APK

Open this file after a successful build:

```text
app/build/outputs/apk/debug/app-debug.apk
```

That `.apk` file is what you can copy to an Android phone and install for testing.

## 4. Test the real app

Test these flows on a phone before sharing it:

1. Create and save a trip name.
2. Add two or more members.
3. Save a single-payer expense with automatic distribution.
4. Save a multiple-payer expense and verify payer totals.
5. Try a manual distribution and ensure it rejects totals that do not match.
6. Check the net balances and settlement instructions.
7. Close/reopen the app and confirm the data remains.
8. Delete an expense, try Undo, then export a PDF.
9. Change the language to Hindi and Bengali.
10. Test once with Airplane mode enabled to confirm core offline use.

## 5. When ready to share

Use **Build → Generate Signed Bundle / APK → APK** in Android Studio. A signed release APK is the file to distribute. Keep the signing keystore safe.
