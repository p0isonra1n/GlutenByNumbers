# Gluten By Numbers (Android)

An offline-first Android app built with **Kotlin** and **Jetpack Compose (Material 3)** that helps people with coeliac disease or gluten intolerance check which food additive chemical numbers (FSANZ **INS numbers** & European **E-numbers**, `100`–`1521`) may contain gluten.

## Features

- **Instant Number & Name Lookup (`Numbers`)**: Search by INS number (`1422`), E-number (`E1422`), `INS 234`, chemical name (`dextrin`), or alias (`MSG`). Includes interactive risk summary tiles, quick filters (`High Risk`, `Check Label`, `Gluten-Free`, `Myths Busted`, `Saved`), category ranges (`100–199` through `1500–1599`), and Risk-First / Numerical sorting.
- **Live Camera & Photo OCR Scanner (`Scan`)**: Point your camera at physical supermarket ingredient lists—or pick a photo from your gallery—to extract additive numbers (`100`–`1521`) and gluten grains 100% offline using **CameraX** and **ML Kit Text Recognition** (bundled Latin model). Includes flashlight toggle, pause/resume freeze-frame, and OCR typo repair (`l422` → `1422`, `15Od` → `150d`).
- **Supermarket Label Guide (`Guide`)**: Concise reference aligned with **Coeliac Australia / FSANZ Plain English Allergen Labelling (PEAL)** and international E-number rules, including a "Common Gluten Myths" section (`621 MSG`, `965 Maltitol`, `150 Caramel`, `420 Sorbitol`, `575 GDL`).
- **Offline Watchlist / Bookmarks**: Bookmark frequently checked numbers locally via `SharedPreferences`.
- **Light & Dark Material 3 Theme**: High-contrast, icon-paired risk badges designed for quick scanning in grocery aisles.

## Gluten Risk Classifications

| Status | Meaning | Key Examples |
| --- | --- | --- |
| **Gluten Risk (`HIGH_RISK`)** | Commonly derived from wheat or barley; avoid if listed with wheat/barley or on unlabelled imports | `234` (Nisin), `1400–1452` (Modified Starches & Dextrins), `1100` (Alpha-Amylase), `1101` (Proteases) |
| **Verify Source (`CHECK_LABEL`)** | Usually gluten-free (especially under AU/NZ PEAL), verify on imported or unlabelled foods | `150` / `150a–d` (Caramel Colours), `415` (Xanthan Gum), `627` / `631` / `635` (Ribonucleotides), `1102`, `1104` |
| **Gluten-Free (`GLUTEN_FREE`)** | Does not contain gluten (including highly processed wheat derivatives confirmed safe by Coeliac Australia) | `620–625` (Glutamates / `621` MSG), `965` (Maltitol), `420` (Sorbitol), `575` (GDL), `322` (Lecithin), `330` (Citric Acid), etc. |

## Building & Testing

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

> **Disclaimer:** This app is an informational reference tool and is not medical advice. Always inspect the product's full ingredient list and `Contains:` allergen statement.
