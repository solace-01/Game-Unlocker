# Game Unlocker (Enhanced Fork)

An LSPosed / Xposed module that spoofs internally consistent flagship Android device profiles for selected games—designed for **Monster Hunter Outlanders** and other modern Unreal Engine / Unity titles, with a built-in Settings app (no coding needed) and strict anti-ban hygiene.

> **Important Safety Notice:** Using any Xposed/LSPosed module on a rooted device with online games may violate a game's Terms of Service. This fork removes all risky in-memory game binary patching and uses clean, strictly scoped Android framework spoofing with two safety tiers to minimize detection risk, but no mod can guarantee zero ban risk.

---

## What's New in v8.0.0

- **Zero Game-Binary Tampering:** Completely removed experimental `/proc/self/mem` patching of `libUnreal.so` and background polling threads.
- **Complete, Consistent Flagship Profiles:** Spoofs every matching hardware/build field together (`MANUFACTURER`, `BRAND`, `MODEL`, `DEVICE`, `PRODUCT`, `BOARD`, `HARDWARE`, `FINGERPRINT`, `ID`, `DISPLAY`, `SOC_MODEL`, `SOC_MANUFACTURER`, `SKU`, and matching `ro.*` `SystemProperties`) so games and integrity checks never see impossible mixed-brand profiles.
- **15 Built-in Flagship Presets:** Including **Samsung Galaxy S25 Ultra (SD 8 Elite)** (default for *Monster Hunter Outlanders*), **Samsung Galaxy S26 Ultra (SD 8 Elite Gen 5)**, **Samsung Galaxy S24 Ultra (SD 8 Gen 3)**, **ASUS ROG Phone 8 Pro**, **OnePlus 12**, **Xiaomi 14 Ultra**, plus all classic Game Unlocker profiles.
- **Two Safety Tiers:**
  - **Stealth Tier (Default — Recommended):** Consistent `android.os.Build` + `android.os.SystemProperties` spoofing only. Lowest footprint and lowest ban risk.
  - **Extended Tier (Opt-in):** Adds Java-layer OpenGL ES `GL_RENDERER` and `GL_VENDOR` string matching (matching the chosen flagship's real Adreno GPU) without touching `GL_VERSION` or `GL_EXTENSIONS`.
- **Built-in Settings UI (No Coding Required):**
  - Switch *Monster Hunter Outlanders* profiles or safety tiers in one tap.
  - Add **any custom game package ID** (for regional, beta, or future releases) without editing code.
  - Override any of the 50+ built-in games or disable spoofing per game.
- **Strict Stealth Hygiene:**
  - Zero Android permissions in `AndroidManifest.xml`.
  - System apps, Google Play Services, Play Store, WebView, and root/Xposed managers are permanently blocked from spoofing (`ScopeGuard`).
  - Zero logcat / Xposed log spam in release builds.

---

## Requirements

- Rooted Android phone running **Android 9 (API 28) or newer**
- **LSPosed** (v1.8+ / JingMatrix / Vector — Xposed API 93+ with `xposedsharedprefs` support)

---

## Installation & Setup (Step-by-Step)

1. **Download the Release APK:**
   - Go to the [**Actions**](https://github.com/solace-01/Game-Unlocker/actions) tab (or [**Releases**](https://github.com/solace-01/Game-Unlocker/releases)) in this repository and download the latest `game-unlocker-v*-release.apk`.
2. **Install the APK** on your phone.
3. **Enable in LSPosed / Vector Manager:**
   - Open **LSPosed** (or **Vector**) Manager -> **Modules** -> tap **Game Unlocker**.
   - Turn **Enable module** ON.
   - Make sure **only the games you want to unlock** are ticked in the Scope list (never tick System Framework, Google Play Services, or banking apps).
4. **Configure Settings (Optional — Recommended for Monster Hunter Outlanders):**
   - Open the **Game Unlocker** app from your app drawer (or tap the Settings gear inside LSPosed/Vector).
   - Confirm the green **"Active: Settings sync with LSPosed / Vector"** banner appears.
   - Under **Monster Hunter Outlanders**, keep **Stealth (Standard)** first with **Samsung Galaxy S25 Ultra (SD 8 Elite)**.
   - **Force Stop** the game, then launch it and check the in-game Graphics / FPS settings.
   - If higher graphics options are still locked:
     1. Try switching the profile to **Samsung Galaxy S26 Ultra** or **ASUS ROG Phone 8 Pro**, Force Stop, and retest.
     2. If still locked, switch that game's Safety Tier to **Extended (Graphics-Tier)**, Force Stop, and retest.

---

## How to Add a Custom / Regional Game Package ID

If your regional, beta, or global version of *Monster Hunter Outlanders* (or any other game) uses a different package name:

1. Find the game's package ID (for example in LSPosed's app list under the app name, e.g., `com.garena.game.mho` or `com.tencent.mhadv`).
2. Tick that game inside **LSPosed / Vector Manager -> Game Unlocker -> Scope**.
3. Open the **Game Unlocker** app -> tap **+ Add Custom Game**.
4. Enter the exact package ID, select a flagship profile (e.g., **Samsung Galaxy S25 Ultra**), choose **Stealth** (recommended first), and tap **Save**.
5. **Force Stop** the game and relaunch it.

*(Alternatively, you can turn ON **"Auto-spoof other scoped games"** inside Global Safety & Stealth so any game you manually tick in LSPosed automatically receives your chosen fallback flagship profile.)*

---

## Recommended Stealth Settings

- Keep **Global Safety Tier** on **Stealth (Standard)** and only enable **Extended** per-game if Stealth alone does not unlock the graphics tier.
- Keep **Auto-spoof other scoped games** **OFF** unless you want automatic fallback for manually scoped titles.
- Scope **only** the specific games you actually play—untick unused games in LSPosed/Vector.
- Always **Force Stop** a game after changing its profile or tier so the game starts cleanly with the new identity from launch.

---

## Supported Built-in Games

- **Monster Hunter Outlanders:** `com.garena.game.mho` (SEA / Garena), `com.tencent.mhadv` (Global / Level Infinite)
- **Modern UE5 / Unity Opt-in (manually tick in LSPosed/Vector):** `com.hottagames.nte`, `com.kurogame.wutheringwaves.global`, `com.HoYoverse.hkrpgoversea`
- Plus all 50+ classic supported games (Call of Duty Mobile, Warzone Mobile, PUBG Mobile / BGMI, Genshin Impact, Wild Rift, TFT, Fortnite, Mobile Legends, Black Desert Mobile, Free Fire, Arena Breakout, Clash of Clans, Honor of Kings, Aether Gazer, and more) — tap **Built-in Games** in the app to view or customize any of them.

See [CHANGELOG_FORK.md](CHANGELOG_FORK.md) for detailed technical notes on architecture and anti-ban guardrails.

## License

This project is licensed under the MIT License - see [LICENSE](LICENSE) for details.
