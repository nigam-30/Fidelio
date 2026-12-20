<p align="center">
  <img src="branding/fidelio-banner.svg" alt="Fidelio" width="100%" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-1.2.0-4f46e5?style=flat-square" alt="Version 1.2.0" />
  <img src="https://img.shields.io/badge/platform-Android%20%7C%20Windows%20%7C%20Web-0ea5e9?style=flat-square" alt="Platforms" />
  <img src="https://img.shields.io/badge/Kotlin-Compose%20%26%20Media3-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin and Compose" />
  <img src="https://img.shields.io/badge/Audio-FFmpeg%20%7C%20FLAC%20%7C%20WASAPI-38bdf8?style=flat-square" alt="Audio stack" />
  <img src="https://img.shields.io/badge/license-GPL--3.0-1f2937?style=flat-square" alt="License GPL-3.0" />
</p>

<p align="center">
  <strong>Fidelio</strong> is a high-fidelity, ad-free music player for Android and Windows — featuring dual YouTube Music stream resolution, lossless FLAC add-ons, bit-perfect audio output, synced lyrics, and a 15-band equalizer.
</p>

---

## Features

| Feature | Details |
|---|---|
| **Ad-Free Streaming** | Dual YouTube Music resolution (InnerTube client walk + InnerTubeX / NewPipeExtractor) with loopback range-chunk relay on Windows |
| **Lossless Add-ons** | BitChord-compatible HTTP add-ons for direct FLAC and HLS/DASH lossless streaming |
| **Bit-Perfect Output** | Android 14+ USB DAC mixer bypass (`MIXER_BEHAVIOR_BIT_PERFECT`) and desktop native `miniaudio` / WASAPI output |
| **15-Band EQ & DSP** | Custom equalizer, AutoEq profiles, loudness levelling, limiter, balance, crossfade, and remix presets |
| **Synced Lyrics** | Word-by-word lyrics from LRCLIB, KuGou, NetEase, BetterLyrics, LyricsPlus, and offline caching |
| **Listen Together** | Encrypted room sync over Nostr relays plus LAN QR pairing for account handoff |
| **Offline & Local** | Download cache, local audio playback, podcasts, live radio, and Subsonic server support |

---

## Architecture

### System Blueprint

<p align="center">
  <img src="branding/fidelio-system-blueprint.svg" alt="Fidelio System Blueprint" width="100%" />
</p>

### Playback Pipeline

<p align="center">
  <img src="branding/fidelio-playback-pipeline.svg" alt="Fidelio Playback Pipeline" width="100%" />
</p>

---

## Directory Structure

```text
Fidelio/
├── branding/                       # Voiceprint icons, banner, and architecture SVGs
│   ├── fidelio-banner.svg
│   ├── fidelio-system-blueprint.svg
│   ├── fidelio-playback-pipeline.svg
│   ├── fidelio-voiceprint-icon.svg
│   ├── fidelio-voiceprint-mark-white.svg
│   ├── fidelio-voiceprint-mark-dark.svg
│   └── fidelio-voiceprint-512.png
├── app/                            # Android application (Jetpack Compose + Material 3)
│   ├── build.gradle.kts            # applicationId: com.fidelio.app, compileSdk: android-37.0
│   └── src/main/
│       ├── java/com/opentune/ui/   # Home, Search, Library, Player, Settings, Welcome
│       └── res/drawable/           # Adaptive Voiceprint icon (gradient bg + fg + mono)
├── core/                           # Shared Android/JVM engine
│   └── src/main/java/com/opentune/
│       ├── data/innertube/         # StreamResolver, InnerTubeXResolver, PoToken WebView
│       ├── data/addons/            # HTTP lossless add-on protocol client
│       ├── data/config/            # RemoteConfig (banners & community prompts disabled)
│       ├── data/lyrics/            # Multi-source synced lyrics providers
│       ├── playback/               # PlaybackService, ExoPlayer, DSP, BitPerfectUsb
│       └── assets/i18n/            # 35+ localized UI translation files
├── shared/                         # Kotlin Multiplatform shared models & crypto
├── desktop/                        # Windows Classic (Compose Multiplatform Desktop)
│   ├── build.gradle.kts            # Fidelio Classic installer (.exe/.msi)
│   ├── native/
│   │   ├── otaudio.c               # miniaudio / WASAPI ring-buffer output (JNA)
│   │   └── otmedia_win.c           # Windows SMTC media controls via WinRT COM
│   ├── packaging/icons/            # AppIcon.ico & AppIcon.png (Voiceprint)
│   └── src/
│       ├── main/kotlin/.../        # Relay, Streams, FfmpegEngine, FlacEngine, UI
│       ├── main/resources/logo/    # In-app Voiceprint app.svg & mark.svg
│       └── shim/                   # Android API stand-ins + GraalJS cipher runner
├── web/                            # Web player (React/Vite) & Electron desktop shell
│   ├── app/public/favicon.svg      # Voiceprint favicon
│   └── desktop/                    # Electron main-process bridge, netRules, DPAPI vault
├── settings.gradle.kts             # Multi-module Gradle config (rootProject: Fidelio)
├── build.gradle.kts                # Root Gradle plugins
├── FORK_NOTICE.md                  # Fork notes & local build flags
├── LICENSE                         # GNU GPL v3.0
└── THIRD_PARTY_NOTICES.md          # Third-party dependency notices
```

---

## Building From Source

### Prerequisites
- **JDK 17+** (Temurin 17/21)
- **Android SDK** (`android-37.0`, `build-tools 35.0.0+`, `NDK 27.2.12479018`, `CMake 3.22.1`)
- **Optional (Windows native audio):** 64-bit MinGW-w64 `gcc` on `PATH` for `otaudio.dll` & `otmedia.dll`
- **Optional (Electron desktop):** Node.js 24+ and `pnpm` (`corepack enable`)

### Android Signed Release APK

```powershell
$env:OPENTUNE_KEYSTORE = "d:\music-app\fidelio-release.jks"
$env:OPENTUNE_KEYSTORE_PASSWORD = "<password>"
$env:OPENTUNE_KEY_ALIAS = "fidelio"
$env:OPENTUNE_KEY_PASSWORD = "<password>"
$env:JAVA_TOOL_OPTIONS = "-Djava.net.preferIPv4Stack=true"

.\gradlew.bat --no-daemon :app:assembleRelease -PskipTdlibCheck=true -PuniversalOnly=true
```

Output: `app/build/outputs/apk/release/app-release.apk`

### Windows Installer (Fidelio Classic)

```powershell
$env:JAVA_TOOL_OPTIONS = "-Djava.net.preferIPv4Stack=true"

# With Java Sound fallback (no MinGW-w64 required)
.\gradlew.bat --no-daemon :desktop:packageExe -PskipNativeAudio=true

# With native WASAPI + SMTC DLLs (requires 64-bit MinGW-w64)
.\gradlew.bat --no-daemon :desktop:packageExe
```

Output: `desktop/build/compose/binaries/main/exe/Fidelio Classic-1.0.48.exe`

### Windows Electron Desktop (Optional)

```powershell
corepack enable
cd web
pnpm install
pnpm --filter @fidelio/desktop start   # run locally
pnpm --filter @fidelio/desktop dist    # build NSIS installer
```

---

## License

**Fidelio** is licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
Based on [justshivv/Opentune](https://github.com/justshivv/Opentune) (GPL-3.0).
