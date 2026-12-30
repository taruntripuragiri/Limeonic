# Limeonic

Limeonic is a separate Android YouTube Music client with its own package (`com.tarun.limeonic`), lime/Poppins identity, and signing key, built on the Metrolist engine. It is a personal fork for friends and public testing — not affiliated with YouTube or Google.

Version 0.1.0 is based on Metrolist v14.2.1. Non-UI fixes from newer Metrolist releases are synced into Limeonic releases by hand; see [UPSTREAM_SYNC.md](UPSTREAM_SYNC.md) for how syncs work.

## Download

Grab the signed APK from [GitHub Releases](https://github.com/taruntripuragiri/Limeonic/releases) and sideload it (allow installs from unknown sources when prompted). Updates appear as new releases; Obtainium can track this repository if you prefer automatic update checks.

## Building

Standard Android/Gradle toolchain (see [docs/development.md](docs/development.md) for environment setup). Release signing reads `KEYSTORE_PATH`, `KEY_ALIAS`, `KEYSTORE_PASSWORD`, and `KEY_PASSWORD` from the environment:

```powershell
.\gradlew.bat :androidApp:assembleStandardRelease
```

## Credits and license

Limeonic is licensed under GPL-3.0 (see [LICENSE](LICENSE)). Based on [Metrolist](https://github.com/MetrolistGroup/Metrolist) by MetrolistGroup. Using a third-party client to access YouTube Music may violate YouTube's Terms of Service; use at your own risk.
