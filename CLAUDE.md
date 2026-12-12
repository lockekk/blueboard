# CLAUDE.md

Guidance for AI coding agents working in this repository. This file is public: never add keys, tokens, passwords, personal emails, hostnames, usernames or machine details to it, to commits, or to code.

## What this repo is

A fork of the Bluetooth HID remote app for Android (BtRemote). The full app source lives in `src/` as ordinary files in this repo. It started from upstream release 1.12.1 and is now maintained here.

- `src/`: the app. Edit it directly. The application id, app name, links and version are already set in `src/app/build.gradle.kts`, `strings.xml` and `Constants.kt`. Bump `versionCode` and `versionName` in `src/app/build.gradle.kts` for a release.
- `fastlane/metadata/`: store listing text and images.
- `.github/workflows/apk.yml`: CI build.

## Working rules

- Build: `cd src && ./gradlew assembleDefaultDebug`.
- Keep commits small and focused, one concern per commit.
- Signing keys, keystores and `*.jks`, `local.properties` and `.env` files must never be committed. CI secrets are set in the repo settings, not in files.
- Keep commit messages short and in the imperative, matching the existing history.
- Push only to this fork's `origin`. Do not open pull requests, issues or releases unless asked.
