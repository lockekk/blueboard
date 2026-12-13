# CLAUDE.md

Guidance for AI coding agents working in this repository. This file is public: never add keys, tokens, passwords, personal emails, hostnames, usernames or machine details to it, to commits, or to code.

## What this repo is

A fork of the Bluetooth HID remote app for Android (BtRemote). The full app source lives in `src/` as ordinary files in this repo. It started from upstream release 1.12.1 and is now maintained here.

- `src/`: the app. Edit it directly. The application id, app name, links and version are already set in `src/app/build.gradle.kts`, `strings.xml` and `Constants.kt`. Bump `versionCode` and `versionName` in `src/app/build.gradle.kts` for a release.
- `fastlane/metadata/`: store listing text and images.
- `.github/workflows/release.yml`: builds the signed release APK from GitHub secrets, by hand or on a `v*` tag.

## Decisions (do not undo without asking the owner)

- `src/` is plain, tracked source code in this repo. It is not a submodule and has no separate upstream checkout. It began as upstream BtRemote 1.12.1 and its full history, upstream commits included, is in this repo's git log.
- Every change is an ordinary commit that edits files in `src/`. Do not create, generate or apply change-set files, do not use `git am` or `format-patch`, and do not add scripts that rewrite `src/` before a build.
- The fork's application id, app name, links and version are set directly in `src/`. Do not add a build step that rewrites them.
- Upstream is not tracked. Taking a newer upstream release means merging it by hand into `src/`, and only when the owner asks.
- This app has its own identity: the name is Blueboard, the app id and Kotlin package are `io.github.lockekk.blueboard`, and the Bluetooth device record names Blueboard. Do not bring the upstream project's name, package, store listing, donation links or branding back into code, identifiers, resources or store text. The only place the upstream is named is the credit in About and in README ("Thanks"), which the GPL and good manners require. This is not legal advice: run a trademark search before publishing under the name.
- Do not rewrite or re-date commits that are already pushed.

## Working rules

- The owner's phone only ever gets the release build. Never install the debug build (`assembleDefaultDebug`, app id `…blueboard.debug`) on the phone, not even for a quick test: it is a second app. The one exception is when a test truly needs the debug build and the owner has agreed to it for that test; then uninstall it afterwards and put the release copy back. Otherwise debug builds are only a compile check on the build machine. To try a change on the phone, build the release with the owner's existing `src/local.properties` and keystore, check its signer, and install it over the copy on the phone (see [docs/agent-testing.md](docs/agent-testing.md)). The README, the store text and any user-facing docs mention the release build only. Do not create signing keys, and do not publish releases or tags on your own.

- Build: `cd src && ./gradlew assembleDefaultRelease` for the signed release that goes on the phone (needs `src/local.properties`); `assembleDefaultDebug` only to check that it compiles, never to install without the owner's agreement.
- Test on the real phone and iPad, not only by compiling: follow [docs/agent-testing.md](docs/agent-testing.md). It covers installing (the release build only, one Blueboard app at a time, or the Bluetooth HID registration fails), driving the phone with `adb`, reading the iPad, the traps (direct input remembered per device, adb taps bypassing TalkBack, quick taps), and the standard pass to run after any change to typing, keys or buttons.
- Keep commits small and focused, one concern per commit.
- Signing keys, keystores and `*.jks`, `local.properties` and `.env` files must never be committed. CI secrets are set in the repo settings, not in files.
- Keep commit messages short and in the imperative, matching the existing history.
- Push only to this fork's `origin`. Do not open pull requests, issues or releases unless asked.
