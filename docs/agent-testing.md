# Automated testing on real devices (for agents)

How an agent tests Blueboard end to end: the app on an Android phone, driven over `adb`, sending keys to an iPad, whose screen is read back through an iPad-control tool. Unit tests cover almost nothing here (the one JVM test is the Android template), so this is the real check for any change to typing, keys, buttons or the HID path.

This file is public. Do not add device names, Bluetooth addresses, serial numbers, hostnames, usernames or local paths to it. Machine-specific setup belongs in your own private notes.

## What you need

- The phone on `adb` (USB or wireless debugging). Check with `adb devices`.
- The iPad paired with the phone and listed in Blueboard's device list.
- A way to see the iPad's screen and launch apps on it, such as an MCP server that drives the iPad. Without one you can still drive the phone, but you cannot check what arrived.
- Write every capture to a scratch folder and read the file. Never ask the owner to paste output or screenshots.

## Build and install

- Only one Blueboard app may be installed at a time. Android lets a single app hold the Bluetooth HID registration, and a second copy makes the other fail with "Failure to register the application". Check with `adb shell pm list packages | grep blueboard`.
- Install the release build only, always. Never install the debug build (`assembleDefaultDebug`, app id `…blueboard.debug`) on the phone: it is a second app, which the owner does not want. The only exception is a test that truly needs the debug build, and only after the owner has agreed to it; uninstall it when that test is done. Otherwise use debug builds only to check that the code compiles.
- Build the release with `cd src && ./gradlew assembleDefaultRelease` (needs the owner's `src/local.properties` and keystore on this machine). Check the signer with `apksigner verify --print-certs`: its SHA-256 must match the fingerprint in the README. Then install it over the copy on the phone with `adb install -r src/app/build/outputs/apk/default/release/app-default-release.apk`, so settings, favourites and the auto-connect pin are kept.
- Before launching, wake and unlock the phone: `adb shell input keyevent KEYCODE_WAKEUP`, then `adb shell wm dismiss-keyguard`, and check `adb shell dumpsys window | grep isKeyguardShowing` says `false`. A launch while the screen is off or locked crashes with `ForegroundServiceStartNotAllowedException`, because Android does not let an app that is not visible start its Bluetooth service. A person cannot launch it that way, so this is not an app bug.
- After installing, launch with `adb shell monkey -p io.github.lockekk.blueboard -c android.intent.category.LAUNCHER 1`, wait about 5 s, and check `adb logcat -d | grep "FATAL EXCEPTION"` is empty.

## Set up the iPad

1. Launch Notes on the iPad and create a **new, empty note** (the compose button). Type only into that note.
2. Never open, read aloud, quote or type into the owner's existing notes or other apps' content. They can hold private data.
3. Leave the test note when you finish and tell the owner it is there. Deleting it needs the owner's say-so.

## Drive the phone

- Look before every tap: `adb exec-out screencap -p > shot.png`, then read the image and take coordinates from it. Positions change with the phone, the font size and the app's state.
- `adb shell input tap X Y` is one quick finger tap; `adb shell input swipe X Y X Y 1500` holds for 1.5 s (use it for hold-to-repeat keys).
- `adb shell input text "AB"` types plain ASCII into the focused field. It cannot type emoji or other non-ASCII characters.
- To get an emoji into the typing box with Gboard: long-press the comma key (about 900 ms) to open the emoji panel, then tap an emoji **in the same command**, about a second later. Done in separate steps, the panel can close in between and the tap lands on a letter.
- `adb shell input keyevent KEYCODE_BACK` hides the phone keyboard first; a second Back closes the typing sheet.

## Read the iPad

- Zoom a screenshot onto the start of the note to read the text and see where the cursor is. Compare before and after each action.
- The iPad's foreground app tells you whether app-switching shortcuts worked.
- Check one thing per step. The result of a key goes out over Bluetooth, so allow about a second before reading.

## Things that will trip you

- **Direct input is remembered per device.** When it is on, every character typed in the box goes to the iPad at once, and the box empties after a short idle time. Check the mode before a batch test; the second icon in the typing sheet's toolbar (after the tablet icon, which shows or hides the iPad's own keyboard) switches it.
- **adb taps bypass TalkBack.** With TalkBack on, an injected tap still acts as a real finger touch, not as TalkBack's select and double-tap. You cannot test the accessibility click path from `adb`; ask the owner to do the double-tap by hand. If you turn TalkBack on to look, save the two settings first and restore them exactly:
  `adb shell settings get secure enabled_accessibility_services` and `adb shell settings get secure accessibility_enabled`. Afterwards, `adb shell settings delete secure enabled_accessibility_services` if it was `null` (otherwise `settings put` the saved value), put back the saved `accessibility_enabled`, and confirm `adb shell dumpsys accessibility` shows `Enabled services:{}` or the original list. Turning TalkBack on opens its tutorial; tap Finish.
- **Quick taps are the hard case.** A real quick tap and an `adb` tap can deliver the click before the press reaches the button's interaction collector. Any change to button input must be checked with single taps for exactly one keypress, as well as holds.
- **Changing the remote OS** is in the ⋮ menu → Remote device OS. Restore the original choice (normally iOS / iPadOS) when done.

## A standard pass

Run these after any change to typing, keys or buttons. Each takes under a minute.

| Check | How | Pass |
|---|---|---|
| Batch with an unsupported character | Direct input off, type `A`, an emoji, `B`, tap Send | Nothing reaches the iPad, the draft stays, a toast explains |
| Batch, plain text | Remove the emoji, tap Send | `AB` appears on the iPad |
| Direct input with an emoji | Direct input on, add an emoji | The emoji is skipped and a toast shows; the other characters arrive |
| Single tap is one keypress | Open the key panel (chevron), tap Left once, then Right once | The cursor moves exactly one place each time |
| Hold repeats | Hold Left for 1.5 s | The cursor keeps moving |
| OS change takes effect at once | Set Windows, tap the app-switcher pill; set iOS / iPadOS, tap it again | Windows: the iPad stays in its app. iPadOS: the iPad switches app |
| Main-screen pill is one keypress | Tap the app-switcher pill once | The iPad switches app once, not back again |
| Accessibility click | Owner only: TalkBack on, select a key, double-tap | One keypress reaches the iPad |

Report each row as passed, failed (with what you saw) or not run, and say which build was installed.
