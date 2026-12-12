# Bluetooth HID for Android

[![license](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

**Bluetooth HID** turns an Android phone into a Bluetooth (Classic) HID keyboard, mouse and trackpad. It is built for an iPad or Mac with no keyboard of its own, and works with any host that accepts generic Bluetooth input.

Unlike network remote-control tools, it needs no companion app on the target. The phone presents itself as a Bluetooth Human Interface Device and sends HID reports directly over Bluetooth.

## What it does

- **Touchpad:** a full-size trackpad with a scroll rail and left, middle and right buttons.
- **Control row:** previous, play/pause, next, volume down, volume up, mute, brightness down and up, Home screen (Cmd+H), app switcher (Cmd+Tab), and a button that shows or hides the iPad's on-screen keyboard.
- **Typing:** type on the phone's keyboard and send it in a batch, or type directly so each key goes straight to the target. A history keeps what you sent, and shortcut chips cover copy, paste, select all, undo and more, using Cmd or Ctrl to match the target's OS.
- **Per-device settings:** the OS of each paired device and its typing mode are remembered.

## Compatibility

- HID device (controller): Android 9.0+ with Bluetooth
- HID host (target):
    - iOS and iPadOS 13 and later
    - Mac OS X 10.3 and later
    - Windows XP Service Pack 2 and later
    - Linux kernel 2.6 and later, SteamOS
    - ChromeOS
    - Android 4 and later

## Building

The app source is in [`src`](src). It began as BtRemote 1.12.1 and is now maintained in this repository, separately from the original project.

```shell
cd src
./gradlew assembleDefaultDebug
```

See the [CI workflow](.github/workflows/apk.yml) for an example build.

## Thanks

This app would not exist without [BtRemote](https://gitlab.com/Atharok/BtRemote) by Atharok and its contributors and translators. It started as a fork of that project and has since gone its own way. Thank you for the original work, and for releasing it as free software.

## License

GNU General Public License v3.0. See [LICENSE](LICENSE).
