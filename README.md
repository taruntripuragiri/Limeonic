<p align="center">
  <img src="shared/src/commonMain/composeResources/drawable/logo.png" width="120" alt="Limeonic logo" />
</p>

<h1 align="center">Limeonic</h1>

<p align="center">A lime YouTube Music client for Android</p>

<p align="center">
  <a href="https://github.com/taruntripuragiri/Limeonic/releases"><img src="https://img.shields.io/github/v/release/taruntripuragiri/Limeonic?style=for-the-badge&labelColor=0d1117" alt="Latest release" /></a>
  <a href="https://github.com/taruntripuragiri/Limeonic/blob/main/LICENSE"><img src="https://img.shields.io/github/license/taruntripuragiri/Limeonic?style=for-the-badge&labelColor=0d1117" alt="License" /></a>
</p>

<p align="center">
  <a href="https://github.com/taruntripuragiri/Limeonic/releases/latest/download/Limeonic.apk"><img src="https://img.shields.io/badge/Download_for_Android-Limeonic-65a30d?style=for-the-badge&labelColor=0d1117" alt="Download Limeonic for Android" /></a>
</p>

Limeonic is a separate Android YouTube Music client with its own package (`com.tarun.limeonic`), lime/Poppins identity, and signing key, built on the Metrolist engine. It is a personal fork for friends and public testing — not affiliated with YouTube or Google.

Version 0.1.0 is based on Metrolist v14.2.1. Non-UI fixes from newer Metrolist releases are synced into Limeonic releases by hand; see [UPSTREAM_SYNC.md](UPSTREAM_SYNC.md) for how syncs work.

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="docs/screenshots/home.jpg" width="220" alt="Home" /><br /><b>Home</b></td>
    <td align="center"><img src="docs/screenshots/search.jpg" width="220" alt="Search" /><br /><b>Search</b></td>
    <td align="center"><img src="docs/screenshots/library.jpg" width="220" alt="Library" /><br /><b>Library</b></td>
    <td align="center"><img src="docs/screenshots/now-playing.jpg" width="220" alt="Now Playing" /><br /><b>Now Playing</b></td>
  </tr>
</table>

## Features

- **Home, Search and Library** for songs, albums, artists, playlists and podcasts, with Speed Dial shortcuts to your recent favourites
- **Background playback** with a mini-player, queue and shuffle/repeat controls
- **Downloads** for offline listening, plus liked, cached and uploaded songs in your library
- **Synced lyrics** view while a track plays
- **Android Auto** support and **Listen Together** sessions for shared playback
- **Backup and restore** of settings and library data

The custom Limeonic interface is being built screen by screen; v0.1.0 ships the current interface with the Limeonic theme applied.

## Download

Grab the signed APK directly from [the latest-release download link](https://github.com/taruntripuragiri/Limeonic/releases/latest/download/Limeonic.apk) (or browse [GitHub Releases](https://github.com/taruntripuragiri/Limeonic/releases)) and sideload it (allow installs from unknown sources when prompted). Updates appear as new releases; Obtainium can track this repository if you prefer automatic update checks.

## Building

Standard Android/Gradle toolchain (see [docs/development.md](docs/development.md) for environment setup). Release signing reads `KEYSTORE_PATH`, `KEY_ALIAS`, `KEYSTORE_PASSWORD`, and `KEY_PASSWORD` from the environment:

```powershell
.\gradlew.bat :androidApp:assembleStandardRelease
```

## Credits and license

Limeonic is licensed under GPL-3.0 (see [LICENSE](LICENSE)). Based on [Metrolist](https://github.com/MetrolistGroup/Metrolist) by MetrolistGroup. Using a third-party client to access YouTube Music may violate YouTube's Terms of Service; use at your own risk.
