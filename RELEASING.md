# Argabor Hacker’s Keyboard – release guide

This fork uses the application ID `io.github.argabor.hackerskeyboard`. The [original Hacker’s Keyboard](https://github.com/klausw/hackerskeyboard) uses `org.pocketworkstation.pckeyboard`. The two apps can be installed side by side, and this fork does not update the original. Debug and release builds of the fork share one application ID, so if their signatures differ, the debug build must be uninstalled first.

**Current release: `v1.42.0-beta.1`, for testing only.** Official repository: [argabor/hackerskeyboard](https://github.com/argabor/hackerskeyboard).

## Moving from a debug build

1. In Android settings, switch to your phone's stock keyboard and check that you can type with it.
2. Uninstall the debug build. **This deletes its settings.**
3. Install the beta, enable it and set it up again.

This version has no quick switch to another keyboard. Use Android's own settings to change keyboards.

## 1. Pre-release checks

- Increase `versionCode` and update `versionName` in `app/build.gradle`.
- Test installation, enabling the keyboard, the Hungarian layout and updating from the previous release.
- As required by [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0), include the license and keep the original copyright notices and any applicable `NOTICE` text. Mark every modified file prominently.
- Check that VoiceIME is built from Java source and that the old `app/libs/voiceimeutils.jar` is not in the project. The source comes from [google-voice-typing-integration](https://github.com/ahmadkhan1/google-voice-typing-integration/tree/5763e36eab3167fdd15f9ff4cb86a7777cc74226), pinned to commit `5763e36eab3167fdd15f9ff4cb86a7777cc74226`, which F-Droid also uses. Keep the Apache 2.0 headers and mark local changes.
- Check that voice input is off on a fresh install and that the intent fallback, which opened a separate speech recognition window, is disabled. Test the microphone key both with and without a compatible voice keyboard enabled. On Android 11 and later, this requires the `android.view.InputMethod` action in the `<queries>` section of `AndroidManifest.xml`.
- Check the permissions of the finished APK: `INTERNET` and `RECORD_AUDIO` must not be among them.
- Review the open lint findings. The release build does not run lint automatically, so a successful build does not mean there are no open errors.

## 2. Building a signed APK

Use PowerShell 7 in the project root, with JDK 17 and the Android SDK Build Tools on your `PATH`:

```powershell
$ks = Read-Host "Full path to the keystore, outside the project"
```

For the first release only, to create a new keystore:

```powershell
keytool -genkeypair -keystore $ks -alias release -keyalg RSA -keysize 3072 -validity 10000
```

For every release:

```powershell
$dir = "app\build\outputs\apk\release"
$apk = "$dir\argabor-release.apk"

.\gradlew.bat :app:testDebugUnitTest :app:assembleRelease &&
zipalign -P 16 -f -v 4 "$dir\app-release-unsigned.apk" "$dir\aligned.apk" &&
apksigner sign --ks $ks --ks-key-alias release --out $apk "$dir\aligned.apk" &&
apksigner verify --verbose --print-certs $apk &&
Get-FileHash $apk -Algorithm SHA256
```

Enter passwords only when the tools prompt for them. Never publish the keystore or its passwords, and back them up securely and separately. Keep the same signing key, because updates need it. See the [Android signing documentation](https://developer.android.com/tools/apksigner).

## 3. Distribution options

**GitHub Releases – free:** tag the tested commit after pushing it to the public repository, then create a [new release](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository). The beta's tag is `v1.42.0-beta.1`; mark it as a pre-release. Attach the verified, signed APK, its SHA-256 checksum, the license and the release notes. Include the known limits below in the description. Do not publish debug APKs.

**F-Droid – free:** requires a separate application ID, a distinguishable name and icon, localized texts, meaningful improvements, active maintenance and free source code that anyone can build. VoiceIME is now built from source without a prebuilt JAR, but that alone does not mean the app will be accepted. Check the [inclusion policy](https://f-droid.org/en/docs/Inclusion_Policy/), then [submit the app](https://f-droid.org/en/docs/Submitting_to_F-Droid/). If the signatures differ, users cannot update directly from one release channel to another.

**Google Play:** requires a one-time USD 25 registration fee and identity verification, and may also require device verification and mandatory testing. See the [official requirements](https://support.google.com/googleplay/android-developer/answer/6112435).

**Android limited distribution:** the [free developer account](https://developer.android.com/developer-verification/guides/limited-distribution) supports up to 50 individually approved devices and does not require an identity document. It does not allow unlimited public distribution.

Android developer verification started in four countries in 2026 and expands gradually in 2027. Check the [current schedule](https://developer.android.com/developer-verification) before each release.

## 4. Known limits and data handling

Include these in the release description too:

- **MobilKincstár:** the app rejects this keyboard on a Samsung device with Android 16. This was confirmed with both an earlier debug build and the signed v1.42.0-beta.1 release. Signing the APK did not change this. If an app rejects the keyboard, use your phone's stock keyboard.
- **Testing:** covers only a limited number of devices and situations, and some lint findings are still open.
- **Permissions:** the app does not request `INTERNET` or `RECORD_AUDIO`.
- **Learning on the device:** the keyboard can store words on the device to improve suggestions, and can add words to Android's personal dictionary. It does not learn in fields marked as passwords or as excluded from personalized learning, but this relies on each app marking its fields correctly.
- **Backups:** Android backup can include the keyboard's settings (shared preferences). Where backups are stored depends on the device and the backup account.
- **Voice input:** off by default. When turned on, the microphone key attempts to switch to a compatible Google voice typing keyboard. That keyboard must already be installed and offer the older `voice` input mode, and both the keyboard and that mode must be enabled in Android's settings. Ordinary speech recognition apps are not supported and there is no fallback, so the key may do nothing. The voice keyboard has its own permissions and privacy terms, and may send audio over the internet.

These measures reduce some risks, but they do not provide complete security. Do not claim otherwise in the release description.
