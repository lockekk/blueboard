<div align="center">

<img src="fastlane/metadata/android/en-US/images/icon.png" width="112" alt="Blueboard icon">

# Blueboard

**Use your Android phone as a Bluetooth keyboard and trackpad for an iPad or Mac.**

Nothing to install on the other device: the phone shows up as an ordinary Bluetooth keyboard and mouse. Made for tablets and computers that have no keyboard of their own.

[How to use](#how-to-use) · [Install](#install) · [Support](#support) · [Thanks](#thanks)

<a href="LICENSE"><img src="https://img.shields.io/badge/license-GPLv3-blue?style=flat-square" alt="License"></a>
<img src="https://img.shields.io/badge/Android-9%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 9+">
<img src="https://img.shields.io/badge/iPadOS-000000?style=flat-square&logo=apple&logoColor=white" alt="iPadOS">
<a href="https://ko-fi.com/lockekk"><img src="https://img.shields.io/badge/Ko--fi-Buy%20me%20a%20coffee-FF5E5B?style=flat-square&logo=kofi&logoColor=white" alt="Buy me a coffee on Ko-fi"></a>

<br><br>

<img src="docs/screenshots/remote.png" width="230" alt="The remote screen: media and volume keys, brightness, Home and app switcher, and a large trackpad">
&nbsp;
<img src="docs/screenshots/typing.png" width="230" alt="The typing sheet above the phone's own keyboard">
&nbsp;
<img src="docs/screenshots/keys.png" width="230" alt="The arrow and edit-shortcut keys opened under the typing box">

</div>

## What it is for

An iPad on a stand, a Mac on the other side of the room, a laptop you are presenting from: sometimes the device in front of you has no keyboard, or you are not near it. Blueboard turns the phone in your hand into one.

- **Trackpad:** a full-size pad with a scroll rail and left, middle and right buttons.
- **Typing:** type with the phone's own keyboard, either **in a batch** (write it, check it, send it) or **directly**, where every key goes straight to the other device. A history keeps what you sent so you can send it again.
- **Keys the other device understands:** arrows, copy, cut, paste, select all, undo, redo, start and end of line. They use **Cmd** or **Ctrl** to match the other device's system, which you set per device.
- **Remote keys:** previous, play and pause, next, volume, mute, brightness, **Home screen** (Cmd+H) and **app switcher** (Cmd+Tab).
- **iPad keyboard toggle:** shows or hides the iPad's own on-screen keyboard, which iPadOS hides while a hardware keyboard is connected.
- **Pin a device:** choose "Automatic Connection" for a device and Blueboard connects to it as soon as you open the app.

## Install

Blueboard is not on an app store yet. Until a release APK is published here, build it yourself (see [Building](#building)).

You need:

- an Android phone with **Android 9 or later** and the Bluetooth **HID Device** profile. Most Pixel phones have it; some other makers disable it.
- the other device: an iPad or Mac, Windows or Linux computer, a Chromebook, or another Android device, anything that accepts a generic Bluetooth keyboard and mouse.

## How to use

1. Open Blueboard and allow the Bluetooth permission it asks for.
2. Tap the Bluetooth button at the top of **Devices**, pick the other device from the scan and pair. On an iPad or Mac, keep its Bluetooth settings screen open so it can be found.
3. Tap the device in the list to connect. The remote screen opens.
4. Drag on the pad to move the pointer. Tap to click, use the right-hand rail to scroll.
5. Tap the keyboard icon at the top to open the typing sheet. The arrow at its right edge opens the arrow and shortcut keys.
6. Tap the tablet icon at the top to show or hide the iPad's on-screen keyboard.
7. In the three-dot menu, set the device's system (iPadOS, macOS, Windows, Linux or Android) so shortcuts use the right keys.

## If something goes wrong

If the app says it could not register, another app is probably holding the phone's Bluetooth HID slot. Android allows only one at a time, so close the other app and tap Retry. If keys or the pointer misbehave on a device you paired a while ago, remove the phone from that device's Bluetooth list, remove the device from Blueboard's list and pair again.

## Support

Blueboard is free and has no ads. If it saves you a trip to a keyboard and you want to say thanks, you can buy me a coffee. It is entirely optional and changes nothing about the app.

<a href="https://ko-fi.com/lockekk"><img src="https://ko-fi.com/img/githubbutton_sm.svg" alt="Support on Ko-fi" height="30"></a>

## Building

The app is in [`src`](src). You need JDK 21 and the Android SDK. Releases are signed with your own key, so first create a keystore and tell Gradle about it in `src/local.properties` (keep that file and the keystore out of git):

```properties
storeFile=/path/to/your.keystore
storePassword=...
keyAlias=...
keyPassword=...
```

Then build the release APK:

```shell
cd src
./gradlew assembleDefaultRelease
```

The signed APK ends up in `src/app/build/outputs/apk/default/release/`. Copy it to your phone and open it, or install it with `adb install`.

## Thanks

Blueboard would not exist without [**BtRemote**](https://gitlab.com/Atharok/BtRemote) by **Atharok** and its contributors and translators. It began as a fork of that project: the Bluetooth HID connection and much of the early code come from their work, released as free software. Blueboard is now developed separately, with its own name, design and goals, and is **not affiliated with or endorsed by** the BtRemote project. Thank you for the foundation.

## Licence

GNU General Public License v3.0. See [LICENSE](LICENSE).
