# Fidelio — Upstream Attribution & Architecture Notes

**Fidelio** is a GPL-3.0 fork of [NepTune / Opentune](https://github.com/justshivv/Opentune), keeping the full multi-platform architecture, features, and original `LICENSE` / `THIRD_PARTY_NOTICES.md` intact.

## Rebranded Identity

The user-facing identity has been rebranded to **Fidelio** (while keeping the internal `com.opentune` Kotlin namespace and upstream protocol identifiers so every shared module and shim continues to compile cleanly):

- `settings.gradle.kts` — `rootProject.name = "Fidelio"`
- `app/build.gradle.kts` — `applicationId = "com.fidelio.app"` (installs side-by-side with NepTune)
- `app/src/main/res/values/strings.xml` — `app_name` and widget text updated to `Fidelio`
- `desktop/build.gradle.kts` — package/installer name `Fidelio Classic`, bundle ID `com.fidelio.desktop`, Windows `menuGroup = "Fidelio"`, new `upgradeUuid`
- `web/desktop/package.json` — `@fidelio/desktop`, `productName = "Fidelio"`, `appId = "com.fidelio.desktop"`, `artifactName = "Fidelio-..."`
- `web/desktop/src/main/index.ts` — `app.setName('Fidelio')`
- `web/app/index.html` — page `<title>` and meta description updated to `Fidelio`

## Platform Commands

### Android (`:app` + `:core`)
```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

### Windows Classic — Compose Desktop (`:desktop`)
```powershell
.\gradlew.bat :desktop:run
.\gradlew.bat :desktop:createDistributable
```
> Note: Building the native `otaudio.dll` (`miniaudio`/WASAPI) and `otmedia.dll` (SMTC) requires a 64-bit MinGW-w64 `gcc` toolchain on `PATH`. Without it, Gradle logs a warning and falls back to Java Sound.

### Windows Electron Desktop (`web/desktop`)
```powershell
corepack enable
cd web
pnpm install
pnpm --filter @fidelio/desktop start
pnpm --filter @fidelio/desktop dist
```

## License

Licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE). Any redistributed builds must preserve this license and provide corresponding source code.
