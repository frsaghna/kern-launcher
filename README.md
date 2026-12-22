# Kern Launcher

A raw, keyboard-driven, ultra-minimalist Android launcher. Built with Jetpack Compose & Kotlin.

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-GPL%20v3.0-blue.svg)](LICENSE)

---

## Overview

Kern replaces app grids with a command bar. Type to launch apps, run calculations, deep-search inside other apps, open system settings pages, or fire custom URI deep links — from the home screen, without distraction.

Kern 5.0 is a deliberate slim-down: notes, reminders, TUI mode, the download dialog, preset themes and other accumulated scope were removed so the launcher is a launcher again. Search is instant after a reboot thanks to a persisted app index.

## Setting Kern as Default Launcher

1. Open Android **Settings**.
2. Navigate to **Apps** → **Default Apps** → **Home app**.
3. Select **Kern**.
4. Alternatively, press Home and choose **Kern** → **Always**.

## Features

- **Fast app launching**: Type-to-search across installed apps with usage/recency ranking and optional auto-launch on a single match. The app index persists across reboots, so search works immediately after unlock while a background rescan diffs for changes. Icons load lazily for visible rows only.
- **Deep-search shortcuts**: `g` Google, `yt` YouTube, `spot` Spotify, `ps` Play Store, `gh` GitHub, `wiki` Wikipedia, `r` Reddit, `x` X/Twitter, `map` Google Maps, `ai` ChatGPT.
- **System settings index**: `set <query>` searches Android settings pages (e.g. `set wifi`, `set battery`, `set dns`).
- **Inline calculator**: Type `24 * 7`, `(12 + 8) / 4` or `2^8`; Enter copies the result.
- **Downloader hand-off**: copy a link (or any text), type `dl`, hit Enter — it downloads immediately via YTDLnis or NewPipe if installed, otherwise Cobalt web. `dl <link>` still works; a popup only appears when the clipboard is empty.
- **Deep links**: Type any `<scheme>://...` URI to execute it.
- **Utilities**: `timer 25m`, `info <app>`, `hide <app>`, `unhide <app>`, `hidden`, command history on Up/Down.
- **Two themes**: OLED black, or a custom theme (background/accent/text) edited in a visual picker with a live mini-Kern preview, saturation/value plane, hue rail, hex entry and a contrast hint. Upgrading from a deleted preset theme lands on OLED black; saved custom colors are kept.
- **Wallpaper passthrough**: Optional transparent background over your system wallpaper.
- **Typography & layout**: Font family, clock/app-list sizes and alignments, sharp or rounded corners, optional outlines and app icons.
- **Two swipe gestures**: Assign any app to swipe left and swipe right.
- **Clock & date**: Tap time for the system clock, tap date for the calendar.

## Command Reference

| Command | Description | Example |
| :--- | :--- | :--- |
| `<app_name>` | Launch an installed app | `whatsapp` |
| `<math_expr>` | Inline calculator, Enter copies result | `(120 * 4) + 15` |
| `pref`, `conf` | Open Kern settings | `pref` |
| `help`, `?` | Open the command manual | `help` |
| `set <query>` | Search Android system settings | `set wifi` |
| `info <app>` | Open system App Info page | `info instagram` |
| `hide <app>` / `unhide <app>` / `hidden` | Hide, restore, list hidden apps | `hide games` |
| `ai <prompt>` | Ask ChatGPT | `ai explain p vs np` |
| `dl [link]` | Download link, or bare `dl` downloads the copied link/text | `dl` after copying, or `dl https://youtu.be/...` |
| `map <location>` | Search Google Maps | `map tokyo station` |
| `timer <duration>` | Countdown timer (`h`, `m`, `s`) | `timer 25m` |
| `<scheme>://...` | Execute a custom deep link URI | `obsidian://open?vault=work` |
| `g <query>` | Search Google | `g android compose` |
| `yt <query>` | Search YouTube | `yt lofi beats` |
| `spot <query>` | Search Spotify | `spot daft punk` |
| `ps <query>` | Search Play Store | `ps termux` |
| `gh <query>` | Search GitHub | `gh compose` |
| `wiki <query>` | Search Wikipedia | `wiki quantum electrodynamics` |
| `r <query>` | Search Reddit | `r androiddev` |
| `x <query>` | Search X / Twitter | `x jetpack compose` |

The in-app manual (`help`) is generated from the same command registry the parser uses, so it always matches the app.

### Keyboard & gestures

- **Enter**: Execute the selected result or command.
- **Up / Down**: Cycle command history.
- **Swipe left / right**: Launch your assigned gesture apps.
- **Tap clock / date**: Open system clock / calendar.

## Upgrading to 5.0

- Notes and reminders were removed. Existing notes are **not deleted**: the database migration preserves them, and Settings shows an "Export legacy notes" entry (share or save as text) whenever preserved notes exist.
- Preset themes were removed. If you used one, you land on OLED black; custom theme colors are preserved and editable in the visual picker.
- TUI mode, the AI provider picker and the `log` command were removed. `dl` (clipboard or explicit link) and `ai <prompt>` (ChatGPT) still work.
- Usage ranking, command history, hidden apps and settings carry over.

## Building from Source

### Prerequisites
- JDK 17 or 21
- Android SDK with `compileSdk 35` / `targetSdk 35`

```bash
./gradlew assembleDebug testDebugUnitTest
./gradlew assembleRelease
```

Release APK: `app/build/outputs/apk/release/app-release.apk`. To sign with your own keystore, set `KERN_KEYSTORE_PATH`, `KERN_KEYSTORE_PASSWORD`, `KERN_KEY_ALIAS` and `KERN_KEY_PASSWORD` in the environment.

## Known Limitations

- **No widgets**: Kern is keyboard- and text-driven by design; AppWidget hosting is intentionally absent.
- **Package visibility**: `QUERY_ALL_PACKAGES` is required for a launcher to list installed apps on Android 11+. A Play release would need a Sensitive Permission Declaration.
- **Baseline profile**: A curated profile ships with 5.0; device-generated profile regeneration is still pending.

## Privacy

- No telemetry, analytics or remote tracking.
- No network permission requested by the app itself.
- App index, usage, history, hidden apps, preserved legacy notes and preferences stay on-device.

See [PRIVACY.md](PRIVACY.md) for details.

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE).
