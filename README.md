<div align="center">
  <img src="assets/merit/merit-icon.png" alt="Merit icon" width="200" height="200" />
  <h1>Merit</h1>
  <h3>A glowing violet-and-cyan YouTube Music client for Android</h3>
  <p>Made by Yossi</p>
</div>

Merit plays YouTube Music with a look of its own: violet and cyan light, gradient highlights and a
layout built around your music.

## Features

- **Merit look everywhere.** Violet, cyan and white across the app, a soft aurora glow behind Home,
  Library and Search, glowing outlines and the DM Sans typeface.
- **Home made for you.** A time-of-day greeting, a Merit Mix card that shuffles everything on Home,
  clean section titles and glass filter chips.
- **One floating nav pill.** Home, Search and Library in a single glowing bar, with a gradient
  highlight on the open tab.
- **Glowing player.** An animated gradient background from the album art, glowing artwork and play
  button, and a wavy progress bar.
- **Custom themes.** Settings > Appearance > Color theme > Custom theme: start from nine presets
  (Merit, Aurora, Sunset, Ocean, Sakura, Ember, Midnight, Neon, Graphite) or mix your own colors with
  sliders or a hex code, with a live preview. Merit warns you if a mix would be hard to read.
  Prefer wallpaper or album-art colors? Choose Color theme > Dynamic.
- **Save songs and clips.** Save any song, or just part of it, as M4A, MP4, WAV or the original file.
- **Your own songs.** Upload your own music files from Library › Uploaded and play them on every device.
- **27 equalizer presets**, including Merit signature, Deep bass, Hip-hop, R&B, Party, Lo-fi, Late
  night, Podcasts and voice, Headphones, Phone speaker and Car, plus fully custom profiles.
- **Everything a music app needs.** Play with or without an account, downloads, synced lyrics with
  translation, Listen Together, casting, music recognition, widgets, Discord presence, Last.fm and
  ListenBrainz scrobbling, backups, playlist imports and video playback.

> [!WARNING]
> Using a third-party client to access YouTube Music may violate YouTube's Terms of Service. Use Merit at your own risk.

## Download

Visit the Merit website at **[meritmusic.netlify.app](https://meritmusic.netlify.app)** or the [Releases](../../releases) page:

- **Android:** download the APK and open it on your phone.
- **iPhone:** download the IPA and install it with Sideloadly, AltStore or SideStore.
- **Windows:** download the Windows ZIP, extract it and run `Merit.exe`.

New versions install over old ones and keep your data.

## Building

Every push to `main` builds a signed APK with GitHub Actions (**Actions > Build Merit APK**) and
publishes it to Releases. To build locally you need Temurin Java 25 and the Android SDK:

```sh
./gradlew :androidApp:assembleIzzy
```

The APK lands in `androidApp/build/outputs/apk/izzy/`. Optional repository secrets `LASTFM_API_KEY`
and `LASTFM_SECRET` turn on Last.fm scrobbling.

## License

Merit is free software under the [GNU General Public License v3.0](LICENSE). It includes open-source
code from the [Metrolist](https://github.com/MetrolistGroup/Metrolist) project, also GPL-3.0, whose
copyright notices are kept in the source files. DM Sans is used under the SIL Open Font License
(`assets/merit/fonts/DMSans-OFL.txt`).
