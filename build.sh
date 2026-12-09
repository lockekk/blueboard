#!/usr/bin/env bash

VERSION_CODE="7"
VERSION_NAME="0.0.7"

set -euo pipefail

# Portable in-place sed (GNU and BSD/macOS): -i.bak works on both.
sed_i() { sed -i.bak "$@"; }

# Start from the pinned upstream commit so the script can be re-run.
rm -rf .git/modules/src/rebase-apply
git submodule update --init --force src
git -C src clean -fdq

cd src
git -c user.name=build -c user.email=build@localhost am --whitespace=nowarn --keep-non-patch ../patches/*.patch

cp -R ../res/. app/src/main/res/
sed_i 's|applicationId = "[^"]*"|applicationId = "io.github.jqssun.btremote"|' app/build.gradle.kts
sed_i "s|versionCode = [0-9][0-9]*|versionCode = $VERSION_CODE|" app/build.gradle.kts
sed_i 's|versionName = "[^"]*"|versionName = "'"$VERSION_NAME"'"|' app/build.gradle.kts
sed_i 's|Android TV|macOS/iOS/iPadOS/tvOS/Windows/Linux|' app/src/main/res/values*/strings.xml
sed_i 's|<string name="app_name">[^<]*</string>|<string name="app_name">Bluetooth Remote</string>|' app/src/main/res/values*/strings.xml
sed_i 's|const val SOURCE_CODE_LINK = "[^"]*"|const val SOURCE_CODE_LINK = "https://github.com/jqssun/android-bt-remote"|' app/src/main/java/com/atharok/btremote/common/utils/Constants.kt
sed_i 's|const val WEB_SITE_LINK = "[^"]*"|const val WEB_SITE_LINK = "https://github.com/jqssun/android-bt-remote"|' app/src/main/java/com/atharok/btremote/common/utils/Constants.kt

find app -name "*.bak" -delete

# git reset --hard origin/HEAD && git clean -fdx