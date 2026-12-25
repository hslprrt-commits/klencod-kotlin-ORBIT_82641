# ORBIT CORE — Project Status

- [x] Android project structure
- [x] Dark electric-blue Compose UI
- [x] Local account registration and login
- [x] Salted PBKDF2 password hashing
- [x] Local SQLite persistence
- [x] Profile bio editing
- [x] Local post creation and feed
- [x] Seed community discovery list
- [ ] Shared cloud authentication and database
- [ ] Real community membership and moderation
- [ ] Direct and group messaging
- [ ] Push notifications
- [ ] Web client

Build verification: not run in this environment (Android SDK / Gradle installation unavailable). Do not treat this source package as a verified APK.

## ORBIT CORE 0.1.1 — Profile privacy and settings
- Removed the account email from the visible profile screen.
- Removed the internal `Local Preview` build label from the user-facing profile.
- Added a settings screen with locally persisted privacy, messaging preference, and notification switches.
- Added a logout confirmation dialog.
- Important: privacy switches are saved locally as preferences only. They do not enforce server-side visibility or messaging rules until ORBIT has a shared backend and authorization checks.
- Build verification: not run; this environment does not contain Gradle or an Android SDK.

## ORBIT 0.1.1 — Visual identity update
- Added a custom ORBIT orbital mark as an Android Vector Drawable (no raster logo asset).
- Added adaptive launcher icons for Android 8.0+ and a legacy vector launcher icon.
- Registered launcher and round launcher icons in AndroidManifest.xml.
- Reused the vector mark in the sign-in screen and removed the user-facing local-preview build label.
- Updated Android versionCode/versionName to 2 / 0.1.1.
- Build status: not verified; Android SDK/Gradle build environment is unavailable in this workspace.
