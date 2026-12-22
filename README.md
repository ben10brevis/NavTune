<div align="center">

<img src="Logo.png" alt="NavTune app icon" width="180" />

# NavTune

### Standalone Premium Android Music Player · iOS 27 Liquid Glass

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

</div>

NavTune is a standalone, open-source Android music streaming and local audio player built on the [BitChord](https://github.com/kushagrasinghx/BitChord) foundation, featuring a cohesive **iOS 27-inspired Liquid Glass** design system across the entire application.

---

## Key Features

### iOS 27 Liquid Glass UI
- Water-like translucent glass surfaces with directional specular rim highlights and soft ambient depth.
- Real-time `RenderEffect` blur and AGSL `RuntimeShader` lens refraction on Android 12+/13+ (API 31+/33+), with a custom specular-rim translucent glass fallback on Android 8.0–11 (API 26–30).
- Tactile spring-physics press/release scaling (`glassPressScale`), floating pill navigation bar, and artwork-adaptive mesh gradients.

### Music Discovery, Search & Library
- **Home & Explore**: Personalized recommendations, Quick Picks, Recently Played, Charts, Moods, Genres, New Releases, and customizable Home sections.
- **Search**: Real-time suggestions, Songs/Albums/Artists/Playlists search, and persistent search history.
- **Library & Playlists**: Liked Songs, Saved Albums, Followed Artists, custom Playlists (create, rename, reorder, delete), Local Music scanning & folder browsing, and Offline Downloads with MediaStore/scoped storage and metadata tagging.

### Advanced Playback & Audio Engine
- **Background Playback**: Foreground `MediaLibraryService` with lock-screen, notification, Bluetooth/headset controls, audio focus, and Android Auto support.
- **High-Resolution Audio**: FLAC/ALAC decoding (FFmpeg JNI), per-network quality ceilings, loudness normalization, system equalizer, Stats for Nerds, and USB DAC bit-perfect output (where hardware/OS supported).
- **Automix [Beta]**: On-device beat/downbeat analysis (`onnxruntime`) with tempo matching and smooth crossfade fallback.
- **Lyrics & Canvas**: Multi-provider word-synced and line-synced lyrics, tap-to-seek, Karaoke mode, and animated album canvas.

### Integrations
- Google / YouTube Music authentication
- Spotify account connection & playlist import/matching
- Last.fm & ListenBrainz scrobbling
- Discord Rich Presence
- Listen Together party sessions

---

## Building from Source

### Prerequisites
- JDK 17
- Android SDK (compileSdk 37, targetSdk 36, minSdk 26)
- Android NDK `27.0.12077973` & CMake `3.22.1`

### Build Debug APK
```bash
./gradlew :app:assembleDevDebug -Pbitchord.bundleWear=false
```

### Build Release APK
```bash
./gradlew :app:assembleProdRelease -Pbitchord.bundleWear=false
```

---

## Open-Source & GPLv3 Compliance

NavTune is licensed under the **GNU General Public License v3.0 (GPLv3)**. See [LICENSE](LICENSE) for full terms.

- Built upon [BitChord](https://github.com/kushagrasinghx/BitChord) (GPLv3).
- Liquid Glass visual principles inspired by [bilalgursen/liquid-glass](https://github.com/bilalgursen/liquid-glass) (MIT) and backdrop rendering powered by [Kyant0/backdrop](https://github.com/Kyant0/backdrop) (Apache-2.0).
- NavTune is an independent open-source application and is not affiliated with Apple Inc., Google LLC, YouTube, or Spotify.
