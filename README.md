# Argabor Hacker’s Keyboard #

> **Modified version.** This is an independent fork of [Hacker's Keyboard](https://github.com/klausw/hackerskeyboard) by Klaus Weidner and contributors. This README and other files have been changed from the original. The original project does not maintain or support this fork.

> **Test release: v1.42.0-beta.1.** This beta is for testing only and has been tried on a limited number of setups. Keep another keyboard installed and enabled, and please read [Known limits](#known-limits) before you install it.

## Overview ##

Are you missing the key layout you're used to from your computer when using an Android device? This software keyboard has separate number keys, punctuation in the usual places, and arrow keys. It is based on the AOSP Gingerbread soft keyboard, so it supports multitouch for the modifier keys.

This keyboard is especially useful if you use ConnectBot for SSH access. It provides working Tab/Ctrl/Esc keys, and the arrow keys are essential for devices that don't have a trackball or D-Pad.

![Five-row keyboard layout with number, modifier and arrow keys](hk-5row-en-s.png)

The supported keyboard layouts include Armenian (Հայերեն), Arabic (العربية),
British (en\_GB), Bulgarian (български език), Czech (Čeština), Danish (dansk),
Carpalx English (language "en-CX"), Dvorak English (language "en-DV"), English
(QWERTY), Finnish (Suomi), French (Français, AZERTY), German (Deutsch, QWERTZ),
German Neo2 (Deutsch, language "de-NE"),
Greek (ελληνικά), Hebrew (עברית), Hungarian (Magyar), Italian (Italiano), Lao
(ພາສາລາວ), Norwegian (Norsk bokmål), Persian (فارسی), Portuguese (Português),
Romanian (Română), Russian (Русский), Russian phonetic (Русский, ru-rPH),
Serbian (Српски), Slovak (Slovenčina), Slovenian
(Slovenščina)/Bosnian/Croatian/Latin Serbian, Spanish (Español, Español
Latinoamérica), Swedish (Svenska), Tamil (தமிழ்), Thai (ไทย), Turkish (Türkçe),
and Ukrainian (українська мова).

## Install ##

Get test builds only from this project's **[Releases page](https://github.com/argabor/hackerskeyboard/releases)**. If v1.42.0-beta.1 is not listed there, it has not been published yet. The Play Store listing for Hacker's Keyboard is the original app, not this fork.

1. Download the APK and compare its SHA-256 checksum with the one in the release notes.
2. Install the APK, then enable **Argabor Hacker’s Keyboard** in Android's keyboard settings.
3. Select it as your current keyboard.

This fork has its own app ID, `io.github.argabor.hackerskeyboard`. It installs alongside the original app (`org.pocketworkstation.pckeyboard`) and does not update it or take over its settings.

### If you have an earlier debug build of this fork ###

The debug build uses the same app ID but a different signing key, so the beta cannot update it. You need to remove the debug build first:

1. In Android settings, switch to your phone's stock keyboard and check that you can type with it.
2. Uninstall the debug build. **This deletes its settings.**
3. Install the beta and set it up again.

This version has no quick switch to another keyboard. Use Android's own settings to change keyboards.

## Privacy ##

- **No direct internet or microphone access.** The app does not request the `INTERNET` or `RECORD_AUDIO` permission.
- **Learning on your device.** The keyboard can store words you type to improve suggestions, and can add words to Android's personal dictionary. It does not learn in fields that apps mark as passwords or as "no personalized learning". This relies on each app marking its fields correctly.
- **Backups.** Android backup can include the keyboard's shared preferences, which hold its settings. Where backups go depends on your device and backup account.
- **Voice input is off by default.** If you turn it on, the microphone key attempts to switch to a compatible Google voice typing keyboard. That keyboard must already be installed and offer the older "voice" input mode this app looks for, and both the keyboard and that mode must be enabled in Android's settings. Ordinary speech recognition apps are not supported, and there is no fallback, so the key may do nothing on your device. The voice keyboard has its own permissions and privacy terms, and may send audio over the internet.

Any keyboard handles sensitive text. These choices reduce some risks, but they are not a guarantee of security.

## Known limits ##

- **MobilKincstár:** the app rejects this keyboard on a Samsung device with Android 16. This was confirmed with both an earlier debug build and the signed v1.42.0-beta.1 release. Use your phone's stock keyboard for apps that reject this one.
- **Testing:** coverage across devices, Android versions, languages and apps is limited.
- **Code checks:** some Android lint findings are still open.
- **Dictionary packs:** packs made for the original app have not been confirmed to work with this beta.

## Help and feedback ##

Report problems with this fork in **[its issue tracker](https://github.com/argabor/hackerskeyboard/issues)**, not in the original project's. Leave out passwords, account details and private text, including in screenshots.

These pages from the original project are still useful background, but may not match this version:

- [User's Guide](https://github.com/klausw/hackerskeyboard/wiki/UsersGuide)
- [FAQ](https://github.com/klausw/hackerskeyboard/wiki/FrequentlyAskedQuestions)
- [Keyboard support in applications](https://github.com/klausw/hackerskeyboard/wiki/KeyboardSupportInApplications), for app developers who want to support the additional keys. The same method works for hardware USB or Bluetooth keyboards.

## Source and license ##

The source is at [argabor/hackerskeyboard](https://github.com/argabor/hackerskeyboard) and is available under the [Apache License 2.0](LICENSE). See the [release guide](RELEASING.md) for how releases are built and signed.

Voice input uses Java source from [google-voice-typing-integration](https://github.com/ahmadkhan1/google-voice-typing-integration/tree/5763e36eab3167fdd15f9ff4cb86a7777cc74226), also under Apache 2.0, in place of the old prebuilt JAR.
