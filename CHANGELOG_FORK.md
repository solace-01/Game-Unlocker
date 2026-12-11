# Fork Architecture & Root-Cause Changelog (`solace-01/Game-Unlocker`)

## v8.0.0 — Clean Spoofing Engine, Consistent Profiles & Stealth Hardening

### 1. Root-Cause Analysis: Why Previous Versions Failed & Carried High Ban Risk

1. **High-Risk Binary Memory Patching (Removed):**
   - Previous commit `5c232ff` (`7.1.3`) added `/proc/self/mem` executable-code patching of `libUnreal.so` at hardcoded offsets (`DEVICE_LEVEL_PATCHES`) via a polling thread named `"GU-MemPatch"`.
   - **Why it was removed:** Modifying executable `.text` memory of `libUnreal.so` violates game binary integrity, creates an immediate detection signature for anti-cheat engines (such as Tencent ACE / `libtersafe.so` / `libanogs.so`), and breaks on every game patch.
   - **Replacement:** Zero game-binary, `.so`, `.pak`, `.ini`, or `/proc/self/mem` tampering. All spoofing stays strictly at the Android Java framework layer.

2. **Incomplete & Mismatched `android.os.Build` Fields:**
   - Earlier versions only overwrote `Build.MANUFACTURER` and `Build.MODEL` (leaving `BRAND`, `DEVICE`, `PRODUCT`, `BOARD`, `HARDWARE`, `FINGERPRINT`, `ID`, `DISPLAY`, and Android 12+ `SOC_MODEL` / `SOC_MANUFACTURER` / `SKU` set to the real phone).
   - Modern Unreal Engine / Unity titles (including *Monster Hunter Outlanders*) check SoC, board, device codename, and fingerprint fields—and mismatched fields (e.g., Samsung model paired with another OEM's fingerprint and mid-range SoC) both fail hardware tier matching and look suspicious to integrity checks.

3. **Incomplete `android.os.SystemProperties` Coverage:**
   - Previous experimental spoofing only hooked `ro.product.*.model` and `ro.product.*.manufacturer` for two hardcoded packages, and logged every read to logcat (`LOG_PROP_READS = true`).
   - Modern games also inspect `ro.product.*.brand`, `ro.product.*.device`, `ro.product.*.name`, `ro.product.*.marketname`, `ro.build.fingerprint` (and partition variants), `ro.soc.model`, `ro.soc.manufacturer`, `ro.board.platform`, `ro.product.board`, `ro.hardware`, `ro.hardware.chipname`, and `ro.boot.hardware`.

4. **GPU Renderer / Vendor String Mismatches:**
   - Unreal Engine and Unity games frequently query OpenGL ES `GL_RENDERER` and `GL_VENDOR` during graphics-tier selection and ignore `Build.MODEL` if the reported GPU string is lower-tier.
   - Added an **opt-in Tier 2 (`Extended`)** mode that safely matches Java-layer `GLES20.glGetString`, `GLES10.glGetString`, and `GLImpl.glGetString` **only** for `GL_RENDERER` and `GL_VENDOR` (never altering `GL_VERSION` or `GL_EXTENSIONS` so rendering stays stable).

5. **Release Logging & Debug Build Leaks:**
   - Previous code unconditionally called `XposedBridge.log("Spoofed ...")` and `Log.d("GAMEUNLOCKER", ...)`, and CI uploaded an unminified `app-debug.apk`.
   - Release builds are now compiled with `assembleRelease` (`minifyEnabled true`, `shrinkResources true`, `debuggable false`), with all debug logging gated behind `BuildConfig.DEBUG` and stripped by R8/ProGuard.

---

### 2. Anti-Ban & Stealth Architecture

| Guardrail | Implementation |
|---|---|
| **100% Consistent Device Profiles** | `DeviceProfile` defines 15 verified flagship profiles (`S25U`, `S26U`, `S24U`, `ROG8P`, `OP12`, `MI14U`, `ROG6`, `IQ11P`, `MI13P`, `F5`, `MI11TP`, `OP9P`, `OP8P`, `XP5`, `BS4`) where every `Build`, `ro.*`, SoC, and GPU field matches the same real device. |
| **Strict Scoping (`ScopeGuard`)** | System processes (`android`, `com.android.*`), Google Play Services/Store (`com.google.android.gms`, `com.android.vending`), WebView, root/Xposed managers, and the module itself are permanently blocked from spoofing. |
| **Zero Binary / Asset Tampering** | No `/proc/self/mem`, no `.so`/`.pak`/`.ini` modifications, no anti-cheat hooks, no background poller threads. |
| **Two Clear Safety Tiers** | **Stealth (Default):** `Build` + `SystemProperties` only. **Extended (Opt-in):** adds Java-layer OpenGL `GL_RENDERER` / `GL_VENDOR` string matching. |
| **Zero Permissions & Clean Release** | `AndroidManifest.xml` requests zero Android permissions; `allowBackup=false`; R8 strips debug logs and source filenames in release builds. |
| **Fail-Safe Hooks** | Every hook is idempotent per process (`AtomicBoolean`) and wrapped in `Throwable` guards so errors fail silently without crashing games. |

---

### 3. Honest Architectural Boundaries

- Because this module deliberately avoids native C++ inline/PLT hooking (to eliminate executable-memory tampering and minimize ban risk), it operates purely at the Android Java/ART framework layer (`Build`, `SystemProperties`, and opt-in Java OpenGL ES `glGetString`).
- If a game reads `ro.*` properties exclusively through direct native C++ `__system_property_get` or Vulkan `vkGetPhysicalDeviceProperties` without checking Android Java APIs, pure Java hooks cannot override those native C calls without introducing higher-risk native Zygisk hooks.
- Running any Xposed/LSPosed module inside an online game with anti-cheat always carries non-zero Terms-of-Service risk. Starting with **Stealth Tier** and avoiding unnecessary hooks keeps your footprint as small as possible.
