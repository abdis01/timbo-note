# Contributing to Timbo Note

Thanks for taking a look. Timbo Note is a small, local-first Android app, and
contributions of any size are welcome.

## Development setup

1. Install JDK 17 or newer and the Android SDK (Android Studio is easiest).
2. Clone the repo and open it in Android Studio, or build from the terminal:
   ```bash
   ./gradlew assembleDebug
   ```
3. Install `app/build/outputs/apk/debug/app-debug.apk` on a device or emulator.

There are no API keys to configure. AI features call a public proxy; you can
point `AI_PROXY_URL` in `app/build.gradle.kts` at your own Worker if you want.

## Pull requests

- Keep changes focused and explain the reason in the PR description.
- Follow the existing Kotlin/Compose style.
- Test on at least one Android version if your change touches UI or alarms.
- Do not commit keystores, `.env` files, or API keys.

## Code of conduct

Be kind and assume good intent. Harassment or personal attacks are not welcome.

## License

By contributing you agree that your work is released under the MIT License.
