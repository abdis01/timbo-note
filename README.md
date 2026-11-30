# Timbo Note

A calm, local-first notebook for Android. Write notes in blocks, organise them by
day, set reminders, and talk to Timbo AI when you want a hand.

- **Local-first** — no account, no login, no cloud sync. Your notes stay on your phone.
- **Blocks** — text, checklists, photos, voice notes, images, and reminders.
- **Timbo AI** — a friendly assistant that can also create and edit pages for you.
- **Light and dark** — warm paper by day, deep green by night.
- **Open source** — MIT licensed.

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
**Build APK** run, and download the `app-debug` artifact.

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
