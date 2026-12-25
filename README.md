# BlueCall

Low-latency voice calls between two Android phones over Bluetooth or direct Wi-Fi. No internet, SIM, router or pairing needed. Open BlueCall on both phones, and each one shows the other in its *Nearby phones* list. Tap the Bluetooth or Wi-Fi button to call.

Built for Samsung Galaxy phones on Android 12 or newer, including the Galaxy Z Fold 8 and Z Fold 8 Ultra, and works on any Android 12+ phone with Bluetooth LE. Wi-Fi calls need Wi-Fi Aware on both phones.

## Features

- **Discovery**: phones with BlueCall open find each other over Bluetooth LE and, where both have it, Wi-Fi Aware. Only BlueCall phones appear, once each, and there are no pairing or "make discoverable" prompts.
- **Bluetooth or Wi-Fi, your choice**: each nearby phone shows a Bluetooth button, a Wi-Fi button, or both. Tap the one to use for that call. The call screen and notification show which one is in use.
  - **Wi-Fi** is direct phone-to-phone Wi-Fi (Wi-Fi Aware). It needs no router or network, has more range and bandwidth (Opus at 32 kbps), and leaves Bluetooth free for earphones.
  - **Bluetooth** works on every phone, and is the one that still gets through to a phone in deep sleep.
  - With Bluetooth off, BlueCall stays online over Wi-Fi alone.
- **Earphones, car kits and watches**: calls are registered with Android's calling system (Jetpack Telecom), so:
  - Bluetooth earphones that connect **during a call** take it straight away, even from speaker or earpiece. When they disconnect, the call goes back to where it was: speaker stays speaker.
  - Earphone, car and watch buttons answer and hang up.
  - With several devices connected, the call screen lists each one by name.
  - A SIM call puts the BlueCall call on hold, with a **Resume** button afterwards.
  - On phones without the calling system, or with "Use system calling" off in Settings, BlueCall does the same routing itself.
- **Real-time audio**:
  - Opus codec (24 kbps, 48 kHz, DTX).
  - Adaptive jitter buffer.
  - The Bluetooth link is switched to its fast connection interval and the 2M PHY during calls only.
  - Designed for about 70–120 ms mouth-to-ear delay (a target, not yet measured on hardware). The call screen shows a live estimate.
- **Noise cancellation**: five separate switches, all **on by default**, and you can change them mid-call:
  - Echo cancellation (phone's built-in)
  - Noise suppression (phone's built-in)
  - Automatic gain control (phone's built-in)
  - AI noise reduction (RNNoise)
  - Wind & rumble low-cut filter (100 Hz)
- **Call notifications**:
  - A quiet "BlueCall is on" notice while idle.
  - A call-style notification during calls: status-bar call chip, timer, Hang up, Mute and Speaker buttons.
  - Full controls on the **lock screen**.
  - On One UI 8 / Android 16+, the call is requested as a Live Update for the Now Bar.
- **Incoming calls**: ring through your normal ringtone (respects silent mode and Do Not Disturb). The full-screen call screen opens over the lock screen.
- **Audio output**: earpiece (screen turns off at your ear), speaker, Bluetooth headset or wired headset.
- **Interruptions**: a regular phone call automatically puts the BlueCall call on hold.
- **Settings › Calls**: "Wi-Fi calling" and "Use system calling" switches, both on by default.
- **Foldables** (Galaxy Z Fold 8 and Z Fold 8 Ultra, and other foldables and tablets):
  - **Layouts for every screen shape:**
    - The cover screens use one column: the Fold 8's 10:16 screen and the Ultra's 21:9 screen.
    - The main screens use two panes: the Fold 8's 4:3 screen and the Ultra's near-square 10:9 screen. Home has status on one side and nearby phones on the other; Settings has two columns of cards; the call screen has the person on one side and the controls on the other.
  - **Book posture** (half open, held like a book): the two panes meet exactly at the fold, so nothing sits across the crease.
  - **Flex Mode** (half open on a table): the call screen shows who you're talking to above the fold, with the controls below it. Home shows its status above the fold and nearby phones below.
  - **Cover to main screen:** opening or closing the phone mid-call keeps everything as it was. BlueCall adapts in place instead of restarting.
  - **Landscape cover screen:** the call screen goes side by side so it fits the short height.
- **Multitasking**:
  - **Split screen, App pairs and pop-up view:** every BlueCall screen resizes to any window. A pop-up window can be as small as 320 × 400 dp.
  - **Its own window for calls:** the call screen can sit next to BlueCall's home screen or another app.
  - **Picture-in-picture:** going Home or pressing Back during a call shrinks it into a floating window, with Mute and Hang up buttons. The window doesn't animate, to save battery.
  - **Taskbar:** layouts leave room for the Fold's taskbar and for camera cutouts.
- **Home**:
  - A calm status header showing whether you're online, the name nearby phones see, and Bluetooth/Wi-Fi status.
  - Anything that could stop calls reaching you folds into one "Needs attention" row: notifications, lock-screen calls, battery, Bluetooth or Wi-Fi.
  - **Favourites**: starred phones appear as avatars at the top. Nearby ones call with one tap.
  - **Nearby phones** get larger cards. The suggested connection is the big labelled button (Wi-Fi when both phones have it, otherwise Bluetooth), and the other is a small round button.
  - **Recent calls**: who you called and who called you, with how long ago, the length and the radio. Missed calls are red. Tap to call back when that phone is nearby; long-press to star or remove.
  - Recent calls are kept only on your phone, and can be cleared or turned off in *Settings › Privacy & data*.
  - The missed-call notification opens Home at Recent calls.
- **Call screen**:
  - A coloured state chip: Connecting (amber), Ringing (blue, pulsing), Connected (green, with link-quality bars), On hold (grey).
  - A red badge on the avatar while you're muted.
  - **Swipe to answer**: drag right to answer, left to decline, so a phone in a pocket can't answer by itself. TalkBack gets Answer and Decline actions.
  - Haptic feedback when you answer, hang up, mute or switch the speaker. It follows your phone's touch-feedback setting.
- **Welcome tour** on first run, with these steps:
  1. What BlueCall does.
  2. Why each permission is needed.
  3. Your name.
  4. Pick a style and palette.
  5. Optional settings so calls reach you while the phone is locked.

  You can replay it from *Settings › About*.
- **Settings** is a list of sections, each opening its own page: Appearance, App icon, Calls, Sound & noise, Battery, Privacy & data, About. On a Fold's main screen the list stays on the left with the open page on the right.
- **Themes: 8 styles × 51 palettes**, each style working with every palette. Choose them in *Settings › Appearance*, which has a live preview, the styles as small live tiles, palettes filtered by mood, and a **Surprise me** button.

  | Style | Look |
  |---|---|
  | Liquid Glass | Frosted glass over flowing liquid colours (the original look) |
  | Aurora | Glass over soft, slowly drifting light |
  | Minimal | Calm, flat cards with soft shadows |
  | Bold | Big shapes and solid colour |
  | Paper | Warm paper with fine grain and soft shadows; "ink" in dark mode |
  | Mono | Greyscale with a single accent colour |
  | Neon | Glowing coloured outlines on near-black (always dark) |
  | AMOLED Black | Pure black, easiest on an OLED battery (always dark) |

  - **Palettes**:
    - 49 named palettes in six moods: Vivid, Pastel, Nature, Neon, Deep and Seasonal.
    - Plus your phone's own colours, and a custom colour from any hue.
    - Every style and palette combination is checked for readable text contrast.
  - **Light, dark or system** mode for the styles that aren't always dark. Clear, Frosted or Solid glass for the two glass styles.
  - **Motion**: only Liquid Glass and Aurora move. Their background animation can be switched off, and also pauses in Battery Saver and when system animations are off. Every other style is a still drawing.
  - Smooth spring animations throughout: presses, page changes, list updates and call controls.
- **App icon**: choose Classic, Midnight, Sunset, Mint, Mono or Neon in *Settings › App icon*. Every icon works with Android's themed (monochrome) icons.

## Battery behaviour

| BlueCall is… | What runs |
|---|---|
| **Exited** (Exit button, swiped from Recents, or auto-offline) | **Nothing.** The process is ended. There's no boot receiver, no scheduled jobs or alarms, no push messages and no sticky service, so nothing can start BlueCall except you opening it. Android's calling system only keeps a record that BlueCall can place calls; it never runs BlueCall's code between calls. |
| **Open, on screen** | A foreground service, Bluetooth LE advertising (balanced), and scanning with a filter the hardware applies. With Wi-Fi calling on: Wi-Fi Aware publishing and passive discovery. The liquid background animates at up to 60 Hz while a BlueCall screen is visible (paused in Battery Saver or if turned off). |
| **Open, locked or in background** | Low-power advertising only (about one packet burst per second, done by the Bluetooth chip). With Wi-Fi calling on, Wi-Fi Aware publishing too: the Wi-Fi chip answers on its own in Wi-Fi Aware's short discovery windows, which Android spaces out when the screen is off. No scanning, no wakelocks, no timers, no app wakeups. Incoming calls still get through. |
| **In a call** | Audio, a partial wakelock, and the proximity screen-off lock on the earpiece. Bluetooth calls add the Bluetooth link at high priority; Wi-Fi calls add a Wi-Fi Aware data link for that call only. All are released when the call ends. |

- **Auto-offline** (Settings, default 30 min): if no call happens for that long while BlueCall is in the background, it shuts down completely. It never wakes the phone for this. It uses a non-wakeup alarm plus a check when the screen turns on, so it acts the next time the phone wakes anyway.
- **Wi-Fi calling** costs a little more battery while BlueCall is open than Bluetooth alone. Turn it off in *Settings › Calls* if you only use Bluetooth. After Exit it makes no difference: nothing runs.
- **Samsung**: One UI can pause background apps. BlueCall offers a one-tap "Unrestricted" battery setting and a shortcut to *Battery › Background usage limits › Never sleeping apps*. These only matter while BlueCall is open; after Exit nothing of it runs.

## Building

Requirements: JDK 17+, Android SDK Platform **37.1**, NDK **29.0.14206865**, CMake **3.31.6**. Android Studio installs these from the SDK Manager.

```bash
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # JVM unit tests (protocol, jitter buffer, state machine, routing, Wi-Fi payloads, layouts, styles, call history, settings)
./gradlew lintDebug
./gradlew connectedDebugAndroidTest   # on a connected phone: native Opus/RNNoise smoke test
./gradlew assembleRelease        # R8-minified, signed: app/build/outputs/apk/release/app-release.apk
```

Install the APK on **two** phones, open BlueCall on both, and grant **Nearby devices**, **Microphone** and **Notifications**. On Android 13+, "Nearby devices" also covers Wi-Fi calls. On Android 12, Wi-Fi calls also need location access and Location turned on (Android's rule for Wi-Fi Aware there); BlueCall asks only if you want Wi-Fi calls, and never uses your location.

The native audio libraries are vendored in `app/src/main/cpp/third_party/`. See [VENDORED.md](app/src/main/cpp/third_party/VENDORED.md) for versions, checksums and what was trimmed.

## Releases

Ready-to-install APKs are on the [Releases page](https://github.com/codemew/BlueCall/releases).

- **Signing**: release builds are signed with a **public test key** (`app/signing/bluecall-test.jks`), so each new build installs over the previous one. It's fine for personal testing, not for wide distribution. To sign with your own private key instead, see [app/signing/README.md](app/signing/README.md).
- **Cutting a release**:
  1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
  2. Add `.github/release-notes/vX.Y.Z.md`.
  3. Push. You can also push a `vX.Y.Z` tag, or start the workflow from the Actions tab.

  If release `vX.Y.Z` doesn't exist yet, the [release workflow](.github/workflows/release.yml) runs the tests, builds and signs the APK, creates the tag and publishes the release with a `SHA256SUMS.txt`. Releases are marked *pre-release* while `PRERELEASE` in that workflow is `"true"`.

## Testing on two phones

The Bluetooth and audio paths need real hardware. Checklist:

1. **Discovery**: open BlueCall on both phones. Each lists the other within about 2 s.
2. **Call**: tap the other phone. It rings. Answer from the call screen or the notification.
   - Speak both ways and check the delay readout and link quality.
   - Toggle each noise switch mid-call.
   - Switch speaker/earpiece. The screen should turn off at your ear on the earpiece.
3. **Wi-Fi call** (both phones with Wi-Fi Aware and Wi-Fi on, no network needed): each phone shows a Wi-Fi button next to the other. Call with it. The call screen reads "BlueCall · Wi-Fi". Turn Bluetooth off on both phones: BlueCall stays online and Wi-Fi calls still work.
4. **Earphones**:
   - Mid-call on **speaker**, turn Bluetooth earphones on: audio moves to them within a couple of seconds. Turn them off: audio returns to the speaker.
   - Repeat from the **earpiece**: it returns to the earpiece.
   - Answer and hang up with the earphones' button.
   - With two Bluetooth devices connected, both are listed under the speaker button.
5. **SIM call**: call the phone's number during a BlueCall call. BlueCall goes on hold; after the SIM call, tap **Resume**.
6. **Locked**: lock both phones and wait 10+ minutes. Call one from the other: it rings and the call screen shows over the lock screen. Answer without unlocking.
7. **Exit leaves nothing behind**: tap **Exit**, then run:

   ```bash
   adb shell pidof com.codemew.bluecall                         # prints nothing
   adb shell dumpsys activity services com.codemew.bluecall     # no ServiceRecord
   adb shell dumpsys power | grep -i bluecall                   # no wake locks
   adb shell dumpsys alarm | grep -i bluecall                   # no alarms
   adb shell dumpsys bluetooth_manager | grep -i -A3 bluecall   # no advertisers/scanners
   adb shell dumpsys wifiaware | grep -i bluecall               # no Wi-Fi Aware client
   adb shell dumpsys telecom | grep -i -A2 com.codemew.bluecall # only the calling account, no calls
   ```

   Overnight check: `adb shell dumpsys batterystats --reset`, exit BlueCall, and the next morning `adb shell dumpsys batterystats com.codemew.bluecall` shows no wakeups or CPU time.
8. **Foldables** (Galaxy Z Fold 8 / Z Fold 8 Ultra):
   - Start a call on the cover screen, then open the phone. The call screen moves to the main screen without restarting: the timer keeps counting and audio carries on.
   - Half fold the phone on a table (Flex Mode): the person is above the fold, the controls below.
   - Hold it half open like a book: the panes meet at the fold.
   - Turn the cover screen sideways during a call: it switches to side by side.
   - Put BlueCall in split screen next to another app, and in a pop-up window. Each screen should stay usable down to a small pop-up.
   - During a call, swipe Home: the call shrinks into picture-in-picture. Mute and Hang up from its buttons, then tap it to go back to the full call screen.
9. **Auto-offline**: set it to 15 min, go to the home screen, lock the phone. Once the phone next wakes after 15 min, BlueCall has shut down and posted a "went offline" note.
10. **Look and feel**:
    - **First run:** on a fresh install, the welcome tour runs; finish it to reach Home.
    - **Styles and palettes:** in *Settings › Appearance*, try every style and a few palettes. Each switch should cross-fade, and text should stay readable.
    - **Recent calls and favourites:** make a call, check it appears under Recent calls, star the other phone, then call it back from Favourites.
    - **Missed calls:** ignore a call. It shows in red, and the missed-call notification opens Recent calls.
    - **Answering:** swipe right to answer and left to decline; check the haptics.
    - **App icon:** change the app icon. The launcher updates within a few seconds; re-add the home-screen shortcut if it disappears.

## How it works

```
 Phone A                                               Phone B
 ───────                                               ───────
 BLE scan (UI visible) ◄──── advertisement: version, L2CAP PSM, session id ──── BLE advertise
                            scan response: display name
 L2CAP connect (PSM) ─────────────────────────────────────────────────────► L2CAP server
 HELLO + CALL_REQUEST ───────────────────────────────────────────────────► rings
                      ◄───────────────────────────────────── HELLO, CALL_ACCEPT
 mic → low-cut → RNNoise → Opus ── AUDIO(seq, opus) frames ──► jitter buffer → Opus/PLC → speaker
                      ◄──────────────── same in reverse ─────────────────
 PING every 2 s ◄─► PONG (latency readout, drop detection)       HANGUP ends it
```

Over Wi-Fi (Wi-Fi Aware), discovery and the data link replace the Bluetooth parts; the call itself is the same:

```
 Caller (subscriber)                                   Callee (publisher)
 passive discovery (UI visible) ◄── service info: version, session id, name ── publish
 CONNECT (nonce, per-call passphrase) ─────────────────────────────► listens on a TCP port,
                      ◄─────────────────────────────── READY        requests the data link (with port)
 requests the data link ◄═══════════ Wi-Fi Aware data link ═══════════► accepts one connection
 TCP to the peer's IPv6 address and port, then HELLO + CALL_REQUEST … as above
```

- `call/`: pure-Kotlin call state machine, and `PeerDirectory`, which merges Bluetooth and Wi-Fi sightings by session id. Every transition, including shutdown from every state, is unit-tested.
- `protocol/`: framing (`[type][len][payload]`), messages, `CallLink` (one connection, whichever radio), and `CallSession` (reader/writer threads, bounded audio queue, ping).
- `bluetooth/`: advertiser, scanner, L2CAP server/connector, and `LinkTuner` (fast link during calls).
- `wifi/`: Wi-Fi Aware publishing and discovery, the CONNECT/READY/BUSY messages, and the data link for each side of a call.
- `telecom/`: `SystemCall`, the bridge to Android's calling system (Jetpack Telecom).
- `ui/adaptive/`: `PaneLayouts` (pure, unit-tested rules for one or two panes, from window size and fold posture) and `TwoPanes`. The fold posture comes from Jetpack WindowManager.
- `ui/theme/`: `Styles` (the 8 styles and how each adjusts colours), `Palettes` (51 palettes) and `SchemeGenerator` (Material schemes from a seed). Contrast of every style × palette is unit-tested.
- `ui/glass/` and `ui/liquid/`: the style-aware surfaces (glass, flat, paper, neon…) and backgrounds (liquid shader, aurora, paper grain, neon grid…).
- `ui/home/`, `ui/settings/`, `ui/onboarding/`: Home's phone cards, favourites and recent calls; the Settings pages and theme gallery; the welcome tour.
- `data/`: settings, the stable phone ID, and recent calls and favourites (`CallHistory`, unit-tested, stored only on the phone).
- `audio/`: `AudioEngine` (capture and playout threads), `JitterBuffer`, `RoutePolicy` (where audio goes as devices come and go, unit-tested), `AudioRouter` (follows the calling system, or sets mode, focus and the output device itself; proximity) and `VoiceEffects`.
- `service/`: `BlueCallService` (owns everything; one `shutdown()` path) and the notifications.
- `power/`: wakelocks, the non-wakeup idle check, and battery-settings shortcuts.
- `cpp/`: JNI bridge to libopus 1.5.2 and RNNoise.

## Limits

- Range is Bluetooth LE range: roughly 10–30 m indoors, more in open space. Direct Wi-Fi usually reaches a little further.
- Both phones must have BlueCall open (it can be in the background or locked).
- **Wi-Fi calls**:
  - Both phones need Wi-Fi Aware. Many Galaxy S, Note and Fold models have it; most A-series phones don't. Phones without it show only the Bluetooth button.
  - Android pauses Wi-Fi Aware while a phone is in deep sleep, or using a hotspot. Wi-Fi calls reach it again once it wakes; Bluetooth calls always get through.
  - Wi-Fi calls are not end-to-end encrypted. Android sets up the Wi-Fi Aware link with a per-call passphrase, but it is exchanged in the clear, so it doesn't protect against someone nearby listening in. Bluetooth calls aren't encrypted either.
- A Bluetooth call and Bluetooth earphones share one radio. If the audio breaks up with earphones on, a Wi-Fi call is more robust.
- **Phone ID**: to recognise each other for recent calls and favourites, phones advertise a random ID next to their name while BlueCall is open. It stays the same between runs. *Settings › Privacy & data › Reset phone ID* makes a new one, and other phones then see yours as a new phone.
- **App icon**: changing it switches the launcher entry. Some launchers take a few seconds, or remove the home-screen shortcut, which can then be added again from the apps list. Updating from 1.2 or earlier can also need the shortcut re-added once.
- One-to-one calls only. Android 12+ only (no iOS).

## Licences

- App code: MIT (see `LICENSE`).
- libopus and RNNoise: BSD-3-Clause.
- Status-bar and launcher glyph: Material icon "phone_bluetooth_speaker", Apache 2.0.
