package io.github.rushiranpise.gameunlocker;

import android.content.SharedPreferences;
import android.opengl.GLES20;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SpoofEngineTest {

    @Test
    public void allDeviceProfilesAreInternallyConsistent() {
        assertFalse(DeviceProfile.all().isEmpty());
        for (DeviceProfile p : DeviceProfile.all()) {
            assertNotNull("id", p.id);
            assertNotNull("displayName", p.displayName);
            assertNotNull("marketName", p.marketName);
            assertNotNull("manufacturer", p.manufacturer);
            assertNotNull("brand", p.brand);
            assertNotNull("model", p.model);
            assertNotNull("device", p.device);
            assertNotNull("product", p.product);
            assertNotNull("board", p.board);
            assertNotNull("hardware", p.hardware);
            assertNotNull("socModel", p.socModel);
            assertNotNull("socManufacturer", p.socManufacturer);
            assertNotNull("buildId", p.buildId);
            assertNotNull("displayId", p.displayId);
            assertNotNull("fingerprint", p.fingerprint);
            assertNotNull("gpuVendor", p.gpuVendor);
            assertNotNull("gpuRenderer", p.gpuRenderer);

            String expectedPrefix = p.brand + "/" + p.product + "/" + p.device + ":";
            assertTrue(
                    "Fingerprint mismatch for " + p.id + ": " + p.fingerprint + " should start with " + expectedPrefix,
                    p.fingerprint.startsWith(expectedPrefix)
            );
            assertTrue("Fingerprint must end with :user/release-keys for " + p.id,
                    p.fingerprint.endsWith(":user/release-keys"));
            assertTrue("Fingerprint must contain buildId for " + p.id,
                    p.fingerprint.contains("/" + p.buildId + "/"));
            assertEquals(p, DeviceProfile.getById(p.id));
        }
    }

    @Test
    public void systemPropertiesMappingCoversModernHardwareQueries() {
        DeviceProfile s25u = DeviceProfile.S25U;

        assertEquals("SM-S938B", SpoofEngine.resolveSystemProperty(s25u, "ro.product.model"));
        assertEquals("SM-S938B", SpoofEngine.resolveSystemProperty(s25u, "ro.product.vendor.model"));
        assertEquals("SM-S938B", SpoofEngine.resolveSystemProperty(s25u, "ro.product.system.model"));
        assertEquals("samsung", SpoofEngine.resolveSystemProperty(s25u, "ro.product.manufacturer"));
        assertEquals("samsung", SpoofEngine.resolveSystemProperty(s25u, "ro.product.odm.manufacturer"));
        assertEquals("samsung", SpoofEngine.resolveSystemProperty(s25u, "ro.product.brand"));
        assertEquals("pa3q", SpoofEngine.resolveSystemProperty(s25u, "ro.product.device"));
        assertEquals("pa3qxxx", SpoofEngine.resolveSystemProperty(s25u, "ro.product.name"));
        assertEquals("Galaxy S25 Ultra", SpoofEngine.resolveSystemProperty(s25u, "ro.product.marketname"));
        assertEquals("SM8750", SpoofEngine.resolveSystemProperty(s25u, "ro.soc.model"));
        assertEquals("QTI", SpoofEngine.resolveSystemProperty(s25u, "ro.soc.manufacturer"));
        assertEquals("sun", SpoofEngine.resolveSystemProperty(s25u, "ro.board.platform"));
        assertEquals("sun", SpoofEngine.resolveSystemProperty(s25u, "ro.product.board"));
        assertEquals("qcom", SpoofEngine.resolveSystemProperty(s25u, "ro.hardware"));
        assertEquals("qcom", SpoofEngine.resolveSystemProperty(s25u, "ro.boot.hardware"));
        assertEquals("SM8750", SpoofEngine.resolveSystemProperty(s25u, "ro.hardware.chipname"));
        assertEquals(s25u.fingerprint, SpoofEngine.resolveSystemProperty(s25u, "ro.build.fingerprint"));
        assertEquals(s25u.fingerprint, SpoofEngine.resolveSystemProperty(s25u, "ro.vendor.build.fingerprint"));
        assertEquals("release-keys", SpoofEngine.resolveSystemProperty(s25u, "ro.build.tags"));
        assertEquals("user", SpoofEngine.resolveSystemProperty(s25u, "ro.build.type"));

        // Unrelated properties must remain untouched
        assertNull(SpoofEngine.resolveSystemProperty(s25u, "sys.boot_completed"));
        assertNull(SpoofEngine.resolveSystemProperty(s25u, "ro.debuggable"));
        assertNull(SpoofEngine.resolveSystemProperty(s25u, "persist.sys.timezone"));
    }

    @Test
    public void glStringResolutionOnlyOverridesRendererAndVendor() {
        DeviceProfile s25u = DeviceProfile.S25U;
        assertEquals("Adreno (TM) 830",
                SpoofEngine.resolveGlString(s25u, GLES20.GL_RENDERER, "Mali-G615"));
        assertEquals("Qualcomm",
                SpoofEngine.resolveGlString(s25u, GLES20.GL_VENDOR, "ARM"));
        assertEquals("OpenGL ES 3.2 v1.r44p0",
                SpoofEngine.resolveGlString(s25u, GLES20.GL_VERSION, "OpenGL ES 3.2 v1.r44p0"));
        assertEquals("GL_OES_EGL_image",
                SpoofEngine.resolveGlString(s25u, GLES20.GL_EXTENSIONS, "GL_OES_EGL_image"));
    }

    @Test
    public void scopeGuardBlocksSystemAndSensitivePackages() {
        assertTrue(ScopeGuard.isProtectedPackage("android"));
        assertTrue(ScopeGuard.isProtectedPackage("com.android.systemui"));
        assertTrue(ScopeGuard.isProtectedPackage("com.android.vending"));
        assertTrue(ScopeGuard.isProtectedPackage("com.google.android.gms"));
        assertTrue(ScopeGuard.isProtectedPackage("com.google.android.gsf"));
        assertTrue(ScopeGuard.isProtectedPackage(ScopeGuard.MODULE_PACKAGE));
        assertTrue(ScopeGuard.isProtectedPackage("org.lsposed.manager"));

        assertFalse(ScopeGuard.isProtectedPackage("com.garena.game.mho"));
        assertFalse(ScopeGuard.isProtectedPackage("com.tencent.mhadv"));
        assertTrue(ScopeGuard.isValidPackageName("com.garena.game.mho"));
        assertTrue(ScopeGuard.isValidPackageName("com.capcom.mho.beta"));
        assertFalse(ScopeGuard.isValidPackageName("com.google.android.gms"));
        assertFalse(ScopeGuard.isValidPackageName("not a package"));
        assertFalse(ScopeGuard.isValidPackageName("singleword"));
    }

    @Test
    public void spoofConfigResolvesBuiltinsOverridesAndFallbackSafely() {
        // Default resolution with null prefs (zero-config mode)
        SpoofConfig.ResolvedRule mhoSea = SpoofConfig.resolve("com.garena.game.mho", null);
        assertNotNull(mhoSea);
        assertEquals(DeviceProfile.S25U, mhoSea.profile);
        assertEquals(SpoofConfig.SpoofTier.STEALTH, mhoSea.tier);

        SpoofConfig.ResolvedRule mhoGlobal = SpoofConfig.resolve("com.tencent.mhadv", null);
        assertNotNull(mhoGlobal);
        assertEquals(DeviceProfile.S25U, mhoGlobal.profile);

        // Unknown package is NOT spoofed by default
        assertNull(SpoofConfig.resolve("com.example.unknown.game", null));

        // Protected package is NEVER spoofed even with fallback enabled
        InMemoryPrefs prefs = new InMemoryPrefs();
        prefs.edit().putBoolean(SpoofConfig.KEY_FALLBACK_ENABLED, true).apply();
        assertNull(SpoofConfig.resolve("com.google.android.gms", prefs));

        // Unknown game uses fallback when explicitly enabled
        SpoofConfig.ResolvedRule fallbackRule = SpoofConfig.resolve("com.example.unknown.game", prefs);
        assertNotNull(fallbackRule);
        assertEquals(DeviceProfile.S25U, fallbackRule.profile);

        // Custom override changes profile and tier
        SpoofConfig.savePackageOverride(prefs, "com.garena.game.mho", "ROG8P", SpoofConfig.SpoofTier.EXTENDED.name());
        SpoofConfig.ResolvedRule overridden = SpoofConfig.resolve("com.garena.game.mho", prefs);
        assertNotNull(overridden);
        assertEquals(DeviceProfile.ROG8P, overridden.profile);
        assertEquals(SpoofConfig.SpoofTier.EXTENDED, overridden.tier);

        // Disabled tier suppresses spoofing even for built-in game
        SpoofConfig.savePackageOverride(prefs, "com.garena.game.mho", "ROG8P", SpoofConfig.SpoofTier.DISABLED.name());
        assertNull(SpoofConfig.resolve("com.garena.game.mho", prefs));
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(data);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = data.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @SuppressWarnings("unchecked")
        @Override
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = data.get(key);
            return v instanceof Set ? new HashSet<>((Set<String>) v) : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = data.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = data.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = data.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = data.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public boolean contains(String key) {
            return data.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new Editor() {
                @Override
                public Editor putString(String key, String value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putStringSet(String key, Set<String> values) {
                    data.put(key, values == null ? null : new HashSet<>(values));
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putLong(String key, long value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putFloat(String key, float value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putBoolean(String key, boolean value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor remove(String key) {
                    data.remove(key);
                    return this;
                }

                @Override
                public Editor clear() {
                    data.clear();
                    return this;
                }

                @Override
                public boolean commit() {
                    return true;
                }

                @Override
                public void apply() {
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }
    }
}
