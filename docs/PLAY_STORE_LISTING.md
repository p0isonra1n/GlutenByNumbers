# Google Play Store Listing & Release Guide

Everything you need to publish **Gluten By Numbers** (`com.glutenbynumbers.app`) to Google Play.

---

## 1. Store Listing Copy

- **App Name** (≤ 30 chars): `Gluten By Numbers`
- **Short Description** (≤ 80 chars):  
  `Check which food additive numbers (INS & E-numbers) contain gluten via OCR.`
- **Category**: `Health & Fitness` (or `Food & Drink`)
- **Full Description**:
  > Shopping gluten-free or managing coeliac disease? Ingredient labels are packed with chemical numbers (INS numbers & E-numbers from 100 to 1521), and it's hard to remember which ones can be derived from wheat or barley.
  >
  > **Gluten By Numbers** gives you instant, 100% offline answers right in the supermarket aisle:
  >
  > - **Live Camera & Photo OCR Scanner**: Point your camera at any ingredient list (or pick a photo from your gallery) to automatically detect food additive numbers and gluten grains (wheat, barley, rye, oats, malt) with an instant colour-coded verdict. Runs 100% on-device with zero internet required.
  > - **Instant Number & Name Lookup**: Search 160+ food additives by number (`1422`, `234`, `621`), E-number (`E150d`), chemical name (`dextrin`), or alias (`MSG`). Filter by **High Risk**, **Check Label**, **Gluten-Free**, **Myths Busted**, or your personal **Saved** watchlist.
  > - **Supermarket Label Guide**: Clear reference aligned with Coeliac Australia / FSANZ Plain English Allergen Labelling (PEAL) and international E-number rules—including which numbers to watch closely (`234` Nisin, `1400–1452` Modified Starches, `1100–1101` Enzymes) and common gluten myths that are actually safe (`621` MSG, `965` Maltitol, `420` Sorbitol, `150` Caramel).
  > - **Private & Offline**: No accounts, no tracking, no ads, and no images ever leave your phone.
  >
  > *Disclaimer: For educational reference only. Always verify the product's full ingredient list and `Contains:` allergen statement.*

---

## 2. Store Graphics Included in This Repo

- **App Icon (512×512 PNG)**: `play-store-assets/app-icon-512x512.png`
- **Feature Graphic (1024×500 PNG)**: `play-store-assets/feature-graphic-1024x500.png`
- **Phone Screenshots**: Capture 2–4 screenshots from an Android emulator or device (Numbers tab, Scan tab, Additive detail sheet, Guide tab).

---

## 3. Data Safety & Permissions Form Answers

- **Does your app collect or share any of the required user data types?** → **No**
- **Camera permission (`android.permission.CAMERA`)**: Used solely for on-device ML Kit OCR to read printed ingredient lists; frames are processed locally in memory and never stored or transmitted.
- **Privacy Policy URL**:
  1. In GitHub repo **Settings → Pages**, set Source to `Deploy from a branch`, branch `main`, folder `/docs`.
  2. Your Privacy Policy URL will be: `https://p0isonra1n.github.io/GlutenByNumbers/privacy-policy.html` (note: GitHub Pages requires a public repo or GitHub Pro/Team for private repos; alternatively host `docs/privacy-policy.html` on any static host).

---

## 4. First-Time Publishing Checklist

### Step A: Generate Your Upload Keystore (Run Locally Once)
Keep this `.jks` file and passwords backed up safely — Google Play requires the same upload key for all future updates.

```bash
keytool -genkey -v \
  -keystore gluten-by-numbers-upload.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

### Step B: Build & Upload the First Release `.aab` Manually
Google Play requires the very first `.aab` for a new app to be uploaded through the web console:

1. Copy `keystore.properties.example` to `keystore.properties` and fill in your keystore path, alias, and passwords.
2. Run:
   ```bash
   ./gradlew bundleRelease
   ```
3. In [Google Play Console](https://play.google.com/console), click **Create app**, fill in the store listing / Privacy Policy / Data Safety / Content Rating, and upload `app/build/outputs/bundle/release/app-release.aab` to the **Internal testing** track.

### Step C: Enable One-Click Automated Releases via GitHub Actions
Once the first `.aab` is uploaded in Play Console:

1. In Play Console (**Setup → API access** or Google Cloud IAM), create a service account with **Release Manager** access to `com.glutenbynumbers.app` and download its JSON key.
2. Base64-encode your keystore:
   ```bash
   base64 -w0 gluten-by-numbers-upload.jks
   ```
3. Add these **5 Repository Secrets** in GitHub (**Settings → Secrets and variables → Actions**):
   - `SIGNING_KEYSTORE_BASE64` — base64 string from step 2
   - `SIGNING_KEYSTORE_PASSWORD` — your keystore password
   - `SIGNING_KEY_ALIAS` — `upload`
   - `SIGNING_KEY_PASSWORD` — your key password
   - `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` — raw contents of the Play Console service account JSON file
4. Trigger **Actions → Release to Google Play → Run workflow** (or push a tag like `v1.0.1`) to automatically test, build a signed `.aab`, and upload to Google Play.
