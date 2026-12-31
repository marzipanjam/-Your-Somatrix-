# Your Somatrix

> **Offline-first chronic illness calendar & interoception tracker** designed for pacing, symptom and intervention tracking, 7-day subjective trials, and clinician-ready telemetry. Styled with a retro Nothing OS / telemetry aesthetic.

---

## Direct Phone Download & Installation (Option 1: GitHub Export)

This repository includes an automated GitHub Actions CI/CD pipeline (`.github/workflows/build-apk.yml`) that builds an installable Android APK on every push—completely free and without any Google Play Store connection.

### Step 1: Export to Your GitHub Account
1. In AI Studio, click the **GitHub** button in the top toolbar or chat.
2. Select your personal GitHub account and choose a repository name (e.g. `somatrix`). You can make it **Public** or **Private**.
3. Push the repository.

### Step 2: Automated APK Build
* GitHub Actions will automatically start building your APK.
* You can watch progress under the **Actions** tab in your GitHub repository.
* When finished (~1–2 minutes), download the ready-to-install APK from:
  * **GitHub Releases** (if triggered by a tag like `v1.0.0`), or
  * The latest workflow run in the **Actions** tab under **Artifacts** $\rightarrow$ `Somatrix-APKs`.

### Step 3: Install on Your Android Phone
1. Open your browser on your phone and go to your GitHub repository.
2. Download `Somatrix-v1.0-release.apk` (or `Somatrix-v1.0-debug.apk`).
3. Tap the downloaded file in your browser's download manager.
4. If Android asks *"Allow installation from this source"*, tap **Settings** and toggle it **On**.
5. Tap **Install**. (If Google Play Protect warns that the app is self-signed/unrecognized, tap *More details* $\rightarrow$ *Install anyway*).

---

## Automatic Updates via Obtainium (Optional App Store Alternative)

If you don't want to manually re-download APKs whenever you update your code:

1. Install **[Obtainium](https://github.com/ImranR98/Obtainium)** on your phone (available directly from F-Droid or GitHub).
2. In Obtainium, tap **Add App** and paste your Somatrix GitHub repository URL:
   ```text
   https://github.com/<your-username>/somatrix
   ```
3. Obtainium will automatically monitor your repository and prompt you to update whenever a new APK is built—acting as your own private, self-hosted, Google-free app store!

---

## Local Compilation on Your Computer (Option 2)

If you prefer to compile completely air-gapped on your own machine:

1. Clone your repository:
   ```bash
   git clone https://github.com/<your-username>/somatrix.git
   cd somatrix
   ```
2. Ensure Java 17 is installed (`java -version`).
3. Build the APK:
   ```bash
   ./gradlew assembleDebug
   ```
4. Find your installable APK at:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```
5. Transfer to your phone via USB cable, LocalSend, or Wi-Fi and tap to install.

---

## Core Privacy & Zero-Cloud Principles

* **100% Local SQLite Database**: All symptoms, doses, reviews, notes, and metrics remain exclusively on your device.
* **Zero Accounts / Zero Telemetry**: No user logins, no analytics, no advertising trackers.
* **Zero-Permission Backup & Export**: Spreadsheet (CSV) and full JSON backup exports use Android's native Storage Access Framework (SAF), requiring zero broad storage permissions.
* **Hybrid Barometer Informed Consent**: Barometric pressure is read from your phone's built-in hardware chip when present; opt-in one-shot Open-Meteo lookups discard coordinates immediately and require explicit consent in Settings.
