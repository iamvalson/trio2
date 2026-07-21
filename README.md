# AccessLauncher

A native Android home-screen launcher built around three accessibility needs — low
vision, hearing loss, and speech impairment — rather than as an accessibility layer
bolted onto a conventional launcher afterward. Kotlin + Jetpack Compose, on-device
Android APIs only, no third-party services.

## Personas this app is designed around

| Persona | Need | Primary features |
|---|---|---|
| **Ade**, 68, low vision | Larger, higher-contrast, simpler UI; confirmation before acting | Module A — Vision |
| **Chidinma**, 34, hard of hearing | Notifications she can *see* and *feel*, not just hear | Module B — Hearing |
| **Tunde**, 25, speech impairment | A way to communicate without relying on his own voice | Module C — Speech |

Every feature below is mapped back to one of these three.

## Setup

**Requirements:** Android Studio (Ladybird+ recommended) or a JDK 17 command-line
Gradle setup, an emulator or device running **API 26+**.

1. Clone/open the project in Android Studio and let Gradle sync, or from the CLI:
   ```
   ./gradlew assembleDebug
   ```
2. Install on a device/emulator:
   ```
   ./gradlew installDebug
   ```
3. **Set AccessLauncher as the default launcher**: press the device's Home button:
   Android will prompt to choose a launcher (or use device Settings → Apps → Default
   apps → Home app) since this app declares the `HOME`/`DEFAULT` intent filter.
4. On first launch you'll see the onboarding screen — multi-select the categories
   that apply and sensible defaults are applied automatically. Everything is also
   individually adjustable afterward from the in-app Settings screen (gear icon on
   the home screen).

### Permissions that require a manual step

Two permissions in this app can't be granted through a normal system dialog — flagging
these up front so they aren't mistaken for a bug during a demo or review:

- **`RECORD_AUDIO`** (voice command app launch, Module A) — this *is* a normal runtime
  permission, but the app shows its own rationale dialog before the system prompt
  appears. If denied, voice command explains this and points to
  Settings → Apps → AccessLauncher → Permissions.
- **`BIND_NOTIFICATION_LISTENER_SERVICE`** (visual alerts / vibration patterns /
  notification digest, Module B) — Android has **no runtime dialog** for this; it can
  only be granted from the system's "Notification access" screen. The in-app
  "Notification access" row in Settings explains why, then launches
  `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS` directly, and the app re-checks the
  grant state automatically when you return to it.

## Architecture

- **Single `:app` Gradle module**, Kotlin + Jetpack Compose (Material 3), minSdk 26 /
  compileSdk 36.
- **MVVM**, manual dependency injection (constructor-based; no Hilt) — chosen once at
  the start of the project and kept consistent throughout, appropriate for the size of
  this app.
- **State**: `ViewModel` + `StateFlow`, combined via `combine()`; UI collects with
  `collectAsState()`. `viewModelFactory { initializer { ... } }` +
  `ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY` is used everywhere
  instead of a DI framework.
- **Persistence**: Jetpack DataStore (Preferences) for everything — accessibility
  settings, favorites, and the AAC quick-phrase list. No Room: nothing in this app is
  relational/structured enough to justify it (see "Known limitations" for the one
  explicit exception/tradeoff, the notification digest).
- **App enumeration**: `LauncherApps` (not raw `PackageManager`) for listing,
  launching, and live-updating installed apps — the API Android intends launchers to
  use.

### Package layout

```
data/         Repositories + persisted models (Settings, Favorites, AppInfo, QuickPhrase, NotificationDigest)
service/      Android service/API wrappers (TTS, SpeechRecognizer, Vibrator, CameraManager torch, NotificationListenerService)
viewmodel/    One ViewModel per screen/concern, StateFlow-based
ui/           Compose screens, grouped by feature (home, drawer, settings, onboarding, speech, digest, alert)
ui/theme/     Color schemes, the AccessibilityProfile CompositionLocal, shared scale/touch-target modifiers
ui/components/ Shared, reusable composables (tiles, rows, dialogs, action sheets)
```

### Screen navigation

A single `AppScreen` enum (`HOME`, `SETTINGS`, `DIGEST`, `SPEECH_BOARD`,
`TYPE_TO_SPEAK`) backed by a `NavigationViewModel`, switched over with a plain `when`
in `AppRoot` — not Navigation-Compose. Six flat, non-deep-linked destinations don't
need a nav graph, and it keeps the dependency surface small for a coursework app. The
enum lives in a ViewModel rather than local Compose state specifically so a repeated
Home-button press (`MainActivity.onNewIntent`) can reset it back to `HOME`, the same
way every other launcher on Android behaves.

## Feature map by module

### Module A — Vision (Ade)
- Adjustable UI scale (85%–200%), **never below the 48dp minimum touch target** even
  at the smallest setting.
- High-contrast, true-black (OLED/glare), and colorblind-safe (deuteranopia, Okabe-Ito
  palette) themes — each a full Material3 `ColorScheme`, selectable independently, with
  a fixed precedence when more than one is on: **true-black > high-contrast >
  colorblind-safe > system light/dark**.
- Simplified single-column favorites layout (vs. the default grid).
- Speak-app-name-on-tap: first tap speaks the label and "arms" the tile; a second tap
  on the same tile opens it — a spoken confirmation before anything launches.
- Voice command app launch (`SpeechRecognizer`, one-shot recognition).
- Respects the system's font-scale and TalkBack settings; no code overrides
  `LocalDensity`/`fontScale`.

### Module B — Hearing (Chidinma)
- Full-screen visual alert overlay for calls/notifications (`NotificationListenerService`
  → full-screen-intent notification → dedicated `VisualAlertActivity`).
- Camera flash blink alert (`CameraManager.setTorchMode` — no `CAMERA` permission
  needed, unlike opening a capture session).
- Custom vibration patterns (Short / Double pulse / Long / SOS), independently
  selectable per category (calls / messages / other), each with an immediate "Test"
  button so the difference can be *felt*, not guessed from a name.
- Notification digest screen: a running list of recent notifications AccessLauncher
  has seen, with category icons and timestamps.

### Module C — Speech (Tunde)
- AAC-style quick-phrase board: tap a saved phrase to speak it aloud (TTS); long-press
  for Speak / Send as message / Edit / Delete. Seeded with 8 starter phrases on first
  use.
- Type-to-Speak: free-form text → TTS, with a one-tap "Save" to add it to the board.
- Quick-reply-as-message: "Send as message" opens the default SMS app's compose screen
  prefilled with the phrase text via a plain `smsto:` intent — no `SEND_SMS` or
  contacts permission needed, since the user picks the recipient and sends it
  themselves.
- Optional shortcut icon on the home screen straight to the board (toggle in Settings).

### Module D — Onboarding & Settings
- First-run multi-select wizard (low vision / hard of hearing / speech difficulty /
  none) that applies sensible defaults per category, additively, in one atomic write —
  never required, always overridable afterward.
- One central Settings screen with every toggle from every module, grouped by section.

## Known limitations / future work

- **Real-time call transcription / RTT is explicitly out of scope.** Type-to-Speak and
  the quick-phrase board give Tunde an outgoing voice; this app does not listen to or
  caption incoming audio during a live call.
- **The notification digest is in-memory only**, not persisted via Room/DataStore — a
  deliberate scope decision (it's a "recent activity" view, not a permanent record),
  documented in code. It resets if the app process dies.
- **Full-screen-intent visual alerts degrade to a heads-up notification** when the
  device is already unlocked/in use — this is standard Android behavior for
  full-screen intents, not a bug; it only takes over the whole screen when the device
  is locked. `USE_FULL_SCREEN_INTENT` is also user-revocable from system Settings on
  Android 14+, worth checking if an alert doesn't appear during a demo.
- **Flash blink is a no-op on hardware/emulator profiles without a flash unit** (most
  emulators). The code path is exercised and doesn't crash; visually confirming it
  requires a real device with a flash.
- **Voice command can't be fully verified on an emulator** without routing real audio
  into the virtual microphone; the permission flow, recognizer wiring, and no-match
  fallback are all verified, but end-to-end recognition accuracy needs a physical
  device.
- **`FilterChip` (vibration pattern picker) intentionally has no explicit touch-target
  override** — unlike every other interactive element in the app. During the
  accessibility audit its default size already comfortably exceeded 48dp, and adding
  an explicit floor measurably over-grew it and risked breaking the "four chips + test
  button in one row" layout, so it was left as-is by design, not by oversight.
