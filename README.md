# Paisa Bolyo 🇳🇵 — Android MVP

Features: Android notification listener, basic NPR amount parsing, Nepali text-to-speech, local SQLite history, daily/weekly/monthly totals, demo payments and a GitHub Actions APK build.

## Build APK
1. Upload this project folder to a GitHub repository.
2. Open **Actions** → **Build Paisa Bolyo APK** → **Run workflow** (or push to `main`).
3. Download the `PaisaBolyo-debug-apk` artifact from the completed workflow.
4. Install the APK on your Android phone.

## First run
1. Open Paisa Bolyo.
2. Tap **Enable notification access** and enable Paisa Bolyo in Android Settings.
3. Tap **Test Nepali voice**.
4. Tap **Add demo payment** to test totals and transaction history.

## Important limitations
- This is an MVP, not a verified banking integration. Provider notification wording/layouts vary and must be tested with redacted sample notifications.
- It only sees notifications actually displayed on the phone. It cannot access hidden transaction records or bypass provider security.
- It does not prove a payment is genuine. Verify payments in the official bank/provider app before handing over goods.
- Nepali TTS depends on a Nepali voice being installed on the phone.
- This MVP reads app notifications only; bank SMS parsing is not implemented. SMS requires a separate permission and policy review.
- Notification access is sensitive. Enable it only on your own phone. Transaction records stay on-device in this MVP.
- No Render backend is connected yet. Render deployment requires a GitHub/GitLab/Bitbucket repository; a cloud sync API can be added after the repository is available.
