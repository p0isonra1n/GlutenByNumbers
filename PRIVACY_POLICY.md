# Privacy Policy — Gluten By Numbers

**Effective Date:** December 22, 2026  
**App Package:** `com.glutenbynumbers.app`

Gluten By Numbers ("the App") is an offline-first food additive reference and ingredient label scanner designed to help users identify food additive numbers (INS and E-numbers) that may contain gluten.

## 1. Data Collection & Sharing

**We do not collect, store, transmit, sell, or share any personal data.**

- No user accounts, sign-in, analytics SDKs, crash telemetry, or advertising trackers are included in the App.
- All food additive lookups, risk classifications, and bookmark lists remain strictly on your device.

## 2. Camera & Photo Library Access

The App requests optional access to:

- **Camera (`android.permission.CAMERA`)**: Used exclusively for live on-device Optical Character Recognition (OCR) to read printed food additive numbers and gluten grain keywords from physical product labels.
- **Photo Picker**: Used only when you explicitly choose a photo from your device to scan an ingredient list.

All text recognition is powered by **Google ML Kit's bundled on-device Latin OCR model**. Camera frames and selected photos are processed entirely in memory on your device, are **never uploaded to any server**, and are discarded immediately after text extraction.

## 3. Local Storage

Bookmarked/saved additive numbers are stored locally on your device using Android `SharedPreferences`. You can clear this data at any time by clearing the App's storage or uninstalling the App.

## 4. Medical Disclaimer

Gluten By Numbers is an educational reference tool only and does not provide medical advice. Food formulations and allergen labelling laws vary by manufacturer and country. Always verify the full ingredient list and `Contains:` allergen statement on the product packaging.

## 5. Contact

If you have questions about this Privacy Policy, please open an issue on the project repository or contact the developer via the support email listed on the Google Play Store page.
