# Somatrix — F-Droid Submission Checklist (Post-Export)

Somatrix's application code uses **100% FLOSS libraries** (AndroidX, Jetpack Compose, Room, DataStore, Biometric, OkHttp/Moshi, Kotlin Coroutines), zero ads, zero trackers, and zero proprietary runtime calls. `dependenciesInfo { includeInApk = false }` is already configured.

Before submitting a release tag to F-Droid:

1. **Add a FOSS License**: Commit a `LICENSE` file at the repository root (e.g., `GPL-3.0-or-later` or `MIT`).
2. **Remove Unused Starter-Template Proprietary Plugins & Dependencies**:
   - In `build.gradle.kts` (root) and `app/build.gradle.kts`, remove `google-services`, `secrets`, `firebase-bom`, `firebase-ai`, `firebase-appcheck-*`.
   - Remove `app/google-services.json` if present.
3. **Add Fastlane Metadata**: Create `fastlane/metadata/android/en-US/` with `title.txt` (`Somatrix`), `short_description.txt`, `full_description.txt`, and screenshots.
4. **Permissions Transparency**:
   - `INTERNET` & `ACCESS_COARSE_LOCATION` are used *only* for the opt-in One-Shot Open-Meteo barometric pressure lookup (coordinates discarded immediately). Strictly off by default and documented in-app with plain-language informed consent.
   - Mention this in the F-Droid Anti-Features review notes if desired (Open-Meteo is open-source, no tracking).
5. **Reproducible Builds**: Keep all versions pinned in `gradle/libs.versions.toml` and avoid dynamic `+` ranges.
