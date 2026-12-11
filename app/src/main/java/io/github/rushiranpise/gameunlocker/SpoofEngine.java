package io.github.rushiranpise.gameunlocker;

import android.annotation.SuppressLint;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

/**
 * Defensive, pure-Java spoofing engine.
 *
 * Anti-ban & stealth guarantees:
 * - Zero binary/memory tampering (never opens /proc/self/mem or patches .so libraries).
 * - Zero anti-cheat library hooks.
 * - Zero identifying debug output in release builds (all logging gated behind BuildConfig.DEBUG).
 * - Internally consistent device identity across Build and SystemProperties.
 * - Every hook is idempotent per process and wrapped in Throwable guards so failures never crash games.
 */
@SuppressLint("DiscouragedPrivateApi")
public final class SpoofEngine {

    private static final String DEBUG_TAG = "GU-Debug";

    private static final AtomicBoolean SYS_PROP_HOOKED = new AtomicBoolean(false);
    private static final AtomicBoolean GLES_HOOKED = new AtomicBoolean(false);
    private static volatile DeviceProfile activeProfile = null;

    private SpoofEngine() {
    }

    public static void apply(DeviceProfile profile, SpoofConfig.SpoofTier tier, ClassLoader classLoader) {
        if (profile == null || tier == null || tier == SpoofConfig.SpoofTier.DISABLED) {
            return;
        }
        activeProfile = profile;

        // Tier 1 (Stealth & Extended): consistent Build fields + SystemProperties
        applyBuildFields(profile);
        hookSystemProperties(classLoader);

        // Tier 2 (Extended only): Java-layer OpenGL ES GL_RENDERER / GL_VENDOR matching
        if (tier == SpoofConfig.SpoofTier.EXTENDED) {
            hookOpenGlStrings(classLoader);
        }
    }

    private static void applyBuildFields(DeviceProfile profile) {
        setBuildField("MANUFACTURER", profile.manufacturer);
        setBuildField("BRAND", profile.brand);
        setBuildField("MODEL", profile.model);
        setBuildField("DEVICE", profile.device);
        setBuildField("PRODUCT", profile.product);
        setBuildField("BOARD", profile.board);
        setBuildField("HARDWARE", profile.hardware);
        setBuildField("FINGERPRINT", profile.fingerprint);
        setBuildField("ID", profile.buildId);
        setBuildField("DISPLAY", profile.displayId);
        setBuildField("TAGS", "release-keys");
        setBuildField("TYPE", "user");

        // Android 12+ (API 31) hardware/SoC fields queried by modern engines
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setBuildField("SOC_MODEL", profile.socModel);
            setBuildField("SOC_MANUFACTURER", profile.socManufacturer);
            setBuildField("SKU", profile.model);
            setBuildField("ODM_SKU", profile.model);
        }
    }

    private static void setBuildField(String fieldName, Object value) {
        if (value == null) {
            return;
        }
        try {
            Field field = Build.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(null, value);
            field.setAccessible(false);
        } catch (Throwable t) {
            debugLog("Build field skipped: " + fieldName, t);
        }
    }

    /**
     * Pure resolution logic for read-only Android hardware/device properties.
     * Kept package-accessible and side-effect-free for unit testing.
     */
    static String resolveSystemProperty(DeviceProfile profile, String key) {
        if (profile == null || key == null || key.isEmpty()) {
            return null;
        }

        // Product partition properties: ro.product.<field> and ro.product.<partition>.<field>
        if (key.startsWith("ro.product.")) {
            if (key.equals("ro.product.model") || key.endsWith(".model")) {
                return profile.model;
            }
            if (key.equals("ro.product.manufacturer") || key.endsWith(".manufacturer")) {
                return profile.manufacturer;
            }
            if (key.equals("ro.product.brand") || key.endsWith(".brand")) {
                return profile.brand;
            }
            if (key.equals("ro.product.device") || key.endsWith(".device")) {
                return profile.device;
            }
            if (key.equals("ro.product.name") || key.endsWith(".name")) {
                return profile.product;
            }
            if (key.equals("ro.product.marketname") || key.endsWith(".marketname")) {
                return profile.marketName;
            }
            if (key.equals("ro.product.board")) {
                return profile.board;
            }
            return null;
        }

        // SoC properties (Android 12+ / Qualcomm / Unreal Engine / GPM)
        if (key.equals("ro.soc.model")) {
            return profile.socModel;
        }
        if (key.equals("ro.soc.manufacturer")) {
            return profile.socManufacturer;
        }

        // Board & hardware properties
        if (key.equals("ro.board.platform")) {
            return profile.board;
        }
        if (key.equals("ro.hardware") || key.equals("ro.boot.hardware")) {
            return profile.hardware;
        }
        if (key.equals("ro.hardware.chipname")) {
            return profile.socModel;
        }

        // Build identity properties across partitions
        if (key.equals("ro.build.fingerprint")
                || key.equals("ro.system.build.fingerprint")
                || key.equals("ro.vendor.build.fingerprint")
                || key.equals("ro.odm.build.fingerprint")
                || key.equals("ro.product.build.fingerprint")
                || key.equals("ro.system_ext.build.fingerprint")
                || key.equals("ro.bootimage.build.fingerprint")) {
            return profile.fingerprint;
        }
        if (key.equals("ro.build.product")) {
            return profile.device;
        }
        if (key.equals("ro.build.id")
                || key.equals("ro.system.build.id")
                || key.equals("ro.vendor.build.id")) {
            return profile.buildId;
        }
        if (key.equals("ro.build.display.id")) {
            return profile.displayId;
        }
        if (key.equals("ro.build.tags") || key.equals("ro.system.build.tags")) {
            return "release-keys";
        }
        if (key.equals("ro.build.type") || key.equals("ro.system.build.type")) {
            return "user";
        }

        return null;
    }

    private static void hookSystemProperties(ClassLoader classLoader) {
        if (!SYS_PROP_HOOKED.compareAndSet(false, true)) {
            return;
        }
        try {
            XC_MethodHook propHook = new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        if (param.args == null || param.args.length == 0 || !(param.args[0] instanceof String)) {
                            return;
                        }
                        String key = (String) param.args[0];
                        String spoofed = resolveSystemProperty(activeProfile, key);
                        if (spoofed != null) {
                            param.setResult(spoofed);
                        }
                    } catch (Throwable t) {
                        debugLog("SystemProperties hook error", t);
                    }
                }
            };

            XposedHelpers.findAndHookMethod(
                    "android.os.SystemProperties",
                    classLoader,
                    "get",
                    String.class,
                    propHook
            );
            XposedHelpers.findAndHookMethod(
                    "android.os.SystemProperties",
                    classLoader,
                    "get",
                    String.class,
                    String.class,
                    propHook
            );
        } catch (Throwable t) {
            SYS_PROP_HOOKED.set(false);
            debugLog("Failed to hook SystemProperties", t);
        }
    }

    /**
     * Pure resolution logic for Java-layer OpenGL ES string queries.
     * ONLY overrides GL_RENDERER (0x1F01) and GL_VENDOR (0x1F00).
     * Never modifies GL_VERSION or GL_EXTENSIONS so rendering remains 100% stable.
     */
    static String resolveGlString(DeviceProfile profile, int glEnum, String original) {
        if (profile == null || original == null) {
            return original;
        }
        if (glEnum == GLES20.GL_RENDERER) {
            return profile.gpuRenderer;
        }
        if (glEnum == GLES20.GL_VENDOR) {
            return profile.gpuVendor;
        }
        return original;
    }

    private static void hookOpenGlStrings(ClassLoader classLoader) {
        if (!GLES_HOOKED.compareAndSet(false, true)) {
            return;
        }
        XC_MethodHook glHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    if (param.args == null || param.args.length == 0 || !(param.args[0] instanceof Integer)) {
                        return;
                    }
                    int glEnum = (Integer) param.args[0];
                    Object result = param.getResult();
                    if (result instanceof String) {
                        String updated = resolveGlString(activeProfile, glEnum, (String) result);
                        if (updated != null && !updated.equals(result)) {
                            param.setResult(updated);
                        }
                    }
                } catch (Throwable t) {
                    debugLog("GL hook error", t);
                }
            }
        };

        try {
            XposedHelpers.findAndHookMethod(GLES20.class, "glGetString", int.class, glHook);
        } catch (Throwable t) {
            debugLog("Failed to hook GLES20.glGetString", t);
        }

        try {
            XposedHelpers.findAndHookMethod(GLES10.class, "glGetString", int.class, glHook);
        } catch (Throwable t) {
            debugLog("Failed to hook GLES10.glGetString", t);
        }

        try {
            Class<?> glImplClass = XposedHelpers.findClassIfExists(
                    "com.google.android.gles_jni.GLImpl",
                    classLoader
            );
            if (glImplClass != null) {
                XposedHelpers.findAndHookMethod(glImplClass, "glGetString", int.class, glHook);
            }
        } catch (Throwable t) {
            debugLog("Failed to hook GLImpl.glGetString", t);
        }
    }

    private static void debugLog(String message, Throwable t) {
        if (BuildConfig.DEBUG) {
            Log.d(DEBUG_TAG, message, t);
        }
    }
}
