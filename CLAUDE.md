# CLAUDE.md

Guidance for AI coding agents working in this repository. This file is public: never add keys, tokens, passwords, personal emails, hostnames, usernames or machine details to it, to commits, or to code.

## What this repo is

A patch-set fork of the Bluetooth HID remote app for Android. The upstream app (BtRemote) lives in the `src` git submodule; this repo only holds changes on top of it:

- `patches/*.patch`: `git format-patch` output applied to `src` in order.
- `res/`: resources copied over `src/app/src/main/res/`.
- `build.sh`: applies the patches, copies `res`, and rewrites the application id, version, app name and links with `sed`. Bump `VERSION_CODE` and `VERSION_NAME` there for a release.
- `generate.sh`: regenerates `patches/` from the commits made in `src` since upstream `origin/main`.
- `fastlane/metadata/`: store listing text and images.
- `.github/workflows/apk.yml`: CI build.

## Working rules

- Do not edit files under `src` directly in this repo's commits. Make the change as a commit inside `src`, run `./generate.sh`, and commit the updated `patches/`.
- `build.sh` modifies `src` in place (it runs `git am`). Reset `src` to a clean state before running it again.
- Build: `git submodule update --init --recursive && ./build.sh && cd src && ./gradlew assembleDefaultDebug`.
- Keep patches small and focused, one concern per patch.
- Signing keys, keystores and `*.jks`, `local.properties` and `.env` files must never be committed. CI secrets are set in the repo settings, not in files.
- Keep commit messages short and in the imperative, matching the existing history.
- Push only to this fork's `origin`. Do not open pull requests, issues or releases unless asked.
