# HyperCore

Device info, security audit, benchmark, safe performance tools, storage cleaner,
app manager, battery health, speed test, live charts, widget, alerts and report export.

## Build APK with GitHub Actions
1. Create a GitHub repo and push this whole folder (the `.github/workflows/build-apk.yml` file must be included).
2. Open the repo → **Actions** → **Build APK** → **Run workflow** (it also runs on every push).
3. When it finishes, open the run and download **HyperCore-debug-apk** (or **HyperCore-release-apk**) from *Artifacts*.
4. Unzip it and install the `.apk` on your phone (allow "Install unknown apps").

Release on tags: `git tag v1.0 && git push origin v1.0` creates a GitHub Release with the APKs.

### Optional: properly signed release APK
Add these repository **Secrets** (Settings → Secrets and variables → Actions):
`KEYSTORE_BASE64` (your .jks encoded with `base64 -w0 my-upload-key.jks`), `STORE_PASSWORD`, `KEY_PASSWORD`, `KEY_ALIAS`.
Without them the release APK is signed with the debug key (fine for personal use).

## Local build
Android Studio → open folder → Sync → Run (minSdk 24).
No API keys are required.
