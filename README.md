<div align="center">

<img src="shared/src/commonMain/composeResources/drawable/logo.png" width="110" alt="Limeonic logo">

# Limeonic

**Your YouTube Music, in lime.**<br>
A separate Android client built on the Metrolist engine — its own package, icon, signing key and theme. Not affiliated with YouTube or Google.

<img src="docs/screenshots/home.jpg" width="31%" alt="Home">
<img src="docs/screenshots/search.jpg" width="31%" alt="Search results">
<img src="docs/screenshots/now-playing.jpg" width="31%" alt="Now Playing">

<br><br>

<a href="https://github.com/taruntripuragiri/Limeonic/releases/latest/download/Limeonic.apk"><img src="docs/download.svg" width="300" alt="Download"></a>

Android 7.0 or newer

<table>
<tr><td width="56" align="center"><b>1.</b></td><td><b>Install the app</b><br>Tap Download, then open the <code>Limeonic.apk</code> file. If your phone asks, let your browser install apps.</td></tr>
<tr><td width="56" align="center"><b>2.</b></td><td><b>Open Limeonic</b><br>It starts fresh — no account needed just to listen. Sign in with your Google account later if you want your own playlists and likes.</td></tr>
<tr><td width="56" align="center"><b>3.</b></td><td><b>Press play</b><br>Search any song, artist or podcast, and keep listening in the background while you use other apps.</td></tr>
</table>

<br>

## Your songs, offline too

Liked songs, downloaded tracks, cached and uploaded songs — your whole library in one place.

<img src="docs/screenshots/library.jpg" width="31%" alt="Library">

<br>

## Made to keep playing

Background playback with a mini-player and queue, synced lyrics while a track plays, downloads for offline listening, Android Auto on the road, Listen Together for shared sessions, and backup and restore when you change phones.

The custom Limeonic interface is being built screen by screen; v0.1.0 ships the current interface with the Limeonic theme applied. Non-UI fixes from newer Metrolist releases are synced in by hand — see [UPSTREAM_SYNC.md](UPSTREAM_SYNC.md).

</div>

## Download

The button above always points to the newest release. You can also browse [all releases](https://github.com/taruntripuragiri/Limeonic/releases), or track this repository in Obtainium if you prefer automatic update checks.

## Building

Standard Android/Gradle toolchain (see [docs/development.md](docs/development.md) for environment setup). Release signing reads `KEYSTORE_PATH`, `KEY_ALIAS`, `KEYSTORE_PASSWORD`, and `KEY_PASSWORD` from the environment:

```powershell
.\gradlew.bat :androidApp:assembleStandardRelease
```

## Thanks

- [Metrolist](https://github.com/MetrolistGroup/Metrolist) by MetrolistGroup — the engine Limeonic is built on

## License

Limeonic is free software under the [GNU General Public License, version 3](LICENSE). You may use, study, change and share it; if you share a changed version, share its source under the same license. It comes with no warranty. Using a third-party client to access YouTube Music may violate YouTube's Terms of Service; use at your own risk.
