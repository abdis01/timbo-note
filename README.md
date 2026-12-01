# Timbo Note

A calm, local-first notebook for Android. Write notes in blocks, organise them by
day, set reminders, and talk to Timbo AI when you want a hand.

- **Local-first** — no account, no login, no cloud sync. Your notes stay on your phone.
- **Blocks** — text, headings, checklists, photos, voice notes, images,
  callouts, quotes, code, dividers and reminders.
- **Markdown export** — share a page as Markdown, with headings and lists kept.
- **Timbo AI** — a friendly assistant that can also create and edit pages for you.
- **Light and dark** — warm paper by day, deep green by night.
- **Type choices** — editorial, clean sans or handwritten.
- **Open source** — MIT licensed.

## Download

[**Download the latest APK**](https://github.com/abdis01/timbo-note/releases/latest)
and open it on your phone. Android may ask you to allow installs from your
browser the first time.

## Requirements

- Android 8.0 (API 26) or newer
- [Android Studio](https://developer.android.com/studio) or the Android command-line tools
- JDK 17 or newer

## Build

```bash
git clone https://github.com/abdis01/timbo-note.git
cd timbo-note
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

You can also let GitHub build it: open the **Actions** tab, choose the latest
**Build APK** run, and download the `timbo-note-debug` artifact.

## Install on a phone

1. Open the [latest release](https://github.com/abdis01/timbo-note/releases/latest)
   on your phone and download `timbo-note-debug.apk`.
2. Open the file and allow installs from your browser when Android asks.
3. Launch **Timbo Note**. Tap **Blank page** to write, or **Ask Timbo AI** to chat.

The debug build uses the standard Android debug key, so it installs without any
extra setup. It is meant for personal use and testing, not the Play Store.

## AI proxy

The app never stores an AI provider key. It calls a small Cloudflare Worker that
adds the secret server-side. See [`worker/README.md`](worker/README.md) to deploy
your own Worker, then change `AI_PROXY_URL` in `app/build.gradle.kts`.

Without a Worker the rest of the app still works; only AI chat is unavailable.

## Project layout

```
app/                  Android app (Kotlin + Jetpack Compose)
  src/main/java/      source code
  src/main/res/       icons, strings, themes
worker/               Cloudflare Worker that proxies AI requests
```

## License

MIT © 2026 Timbo contributors. See [LICENSE](LICENSE).
