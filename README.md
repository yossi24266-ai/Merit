<div align="center">
  <img src="assets/merit/merit-icon.png" alt="Merit icon" width="200" height="200" />
  <h1>Merit</h1>
  <h3>A violet-and-cyan YouTube Music client for Android, built on Metrolist</h3>
</div>

Merit is a fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist) (GPL-3.0). It keeps every
Metrolist feature and adds its own look:

- **Merit theme by default.** A violet primary, cyan accent and aqua highlight across the whole app,
  with white text in dark mode and near-white surfaces in light mode. Widgets and the splash screen follow it too.
- **Custom theme builder.** Settings > Appearance > Color theme > Custom theme. Start from nine presets
  (Merit, Aurora, Sunset, Ocean, Sakura, Ember, Midnight, Neon, Graphite) or mix your own primary, accent
  and highlight colors with hue, saturation and brightness sliders or a hex code, set how strongly
  backgrounds are tinted, see a live preview, then tap Apply. If a mix would make text hard to read, the
  builder warns you and the app falls back to the Merit theme instead of becoming unreadable.
- **Dynamic colors are still there.** Choose Color theme > Dynamic to get Metrolist's Material You,
  seed color and song-artwork colors back.
- **Merit branding.** A clean white "M" with a play triangle on Merit violet as the launcher icon, with a
  matching themed (monochrome) icon, notification icon, in-app logo and Android TV banner. The full glowing
  logo artwork is kept at `assets/merit/merit-logo.png`.
- **Installs next to Metrolist.** Merit uses its own package name (`com.merit.music`), so you can keep both.

Everything else is Metrolist: YouTube Music playback with or without an account, downloads, lyrics
with translation, Listen Together, casting, music recognition, Discord presence, Last.fm and ListenBrainz
scrobbling, backups and playlist imports, video playback, players and widgets.

> [!WARNING]
> Using a third-party client to access YouTube Music may violate YouTube's Terms of Service. Use Merit at your own risk.

## Get the APK (no computer setup needed)

GitHub builds the APK for you on its free servers:

1. Create a GitHub repository (public repos get the most build minutes and memory) and upload this project to it.
   With [Git](https://git-scm.com/downloads) installed, run this inside the project folder:
   ```sh
   git init -b main
   git add .
   git commit -m "Merit"
   git remote add origin https://github.com/YOUR-NAME/merit.git
   git push -u origin main
   ```
   The browser's "upload files" page is limited to 100 files, so use Git or GitHub Desktop for this project.
2. Pushing to `main` starts the **Build Merit APK** workflow. You can also start it from
   **Actions > Build Merit APK > Run workflow**. The first build takes roughly 30 to 60 minutes; later builds reuse caches.
3. When it finishes, open the repository's **Releases** page on your phone and tap `Merit-<version>.apk`.
   Android will ask you to allow installs from your browser the first time.

Every build is signed with `androidApp/merit.keystore`, so new APKs install over old ones and keep your data.
Anyone with this keystore can sign an APK that installs over yours, so keep the repository private if that matters to you.

Optional: add `LASTFM_API_KEY` and `LASTFM_SECRET` as repository secrets (Settings > Secrets and variables > Actions)
to turn on Last.fm scrobbling. Without them, everything else works.

## Build locally

You need Temurin Java 25 (25.0.5.1 or newer) and the Android SDK. Then:

```sh
./gradlew :androidApp:assembleIzzy
```

The APK lands in `androidApp/build/outputs/apk/izzy/`. The `izzy` variant is the release build without
Metrolist's self-updater or crash uploads, which is what Merit ships.

## Notes

- Merit has no update server, so the in-app updater is turned off. Build a new APK to update.
- Discord Rich Presence still uses Metrolist's Discord application, so Discord shows the activity under Metrolist's name.
- Metrolist's private Lyprio lyrics server is not available to forks; the other lyrics providers work normally.

## Credits and license

Merit is based on [Metrolist](https://github.com/MetrolistGroup/Metrolist) by Mo Agamy and the
Metrolist contributors, and is licensed under the [GNU General Public License v3.0](LICENSE), like Metrolist.
The original Metrolist README is kept at [docs/METROLIST_README.md](docs/METROLIST_README.md).
