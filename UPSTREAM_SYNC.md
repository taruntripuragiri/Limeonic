# Upstream sync playbook

Limeonic tracks stable Metrolist releases. Last synced upstream version: **v14.2.1** (Limeonic 0.1.0).

## When

Run manually on this PC after MetrolistGroup/Metrolist publishes a new stable tag (`v14.x.y`). There is no background scheduler.

## Steps

1. Fetch upstream: `git fetch upstream --tags`. Find the newest stable tag newer than the last synced version above.
2. Branch from current Limeonic main: `git checkout -b sync/upstream-vX.Y.Z`.
3. AI review of `git log <last-synced>..vX.Y.Z`: port every **non-UI** change — bug fixes, playback/audio, API and YouTube changes, database migrations, dependencies, settings logic, and backend features. Ignore upstream visual, layout, icon, and app-name changes.
4. Keep Limeonic identity intact: `appVersion` in `gradle.properties` (own SemVer), `applicationId = "com.tarun.limeonic"` and own `versionCode` sequence in `androidApp/build.gradle.kts`, crash reporting disabled (no Limeonic Sentry project), updater URLs pointing at `taruntripuragiri/Limeonic`, `app_name` = Limeonic, the waveform launcher icon, and the lime theme with Poppins.
5. Resolve conflicts by taking upstream logic and Limeonic identity/UI. If a new upstream feature needs screens, port its backend and leave the feature hidden until a custom screen exists.
6. Format changed Kotlin with `ktlintFormat`, run `:androidApp:lintStandardDebug`, then build `:androidApp:assembleStandardRelease` with the signing env vars loaded from `%USERPROFILE%\.android\limeonic-release.credentials.txt`. Never commit the keystore or credentials.
7. Bump Limeonic version: `versionCode` +1, `appVersion` per SemVer for the change size.
8. The first 1–2 real syncs go through a PR for human approval. After that, tag `vX.Y.Z` and publish a GitHub Release with the signed APK attached; release notes name the synced Metrolist version. Conflicts or failed builds stop the sync — never release a broken build.
