package io.github.rushiranpise.gameunlocker;

import android.content.SharedPreferences;
import android.util.Log;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * LSPosed / Xposed entry point for Game Unlocker.
 *
 * Strictly scoped to explicitly configured games. Uses consistent hardware/build
 * profiles via pure Android framework hooks with zero binary/memory tampering
 * and zero release logcat output.
 */
public class GAMEUNLOCKER implements IXposedHookLoadPackage {

    private static final String DEBUG_TAG = "GU-Debug";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if (loadPackageParam == null) {
            return;
        }
        String packageName = loadPackageParam.packageName;
        if (ScopeGuard.isProtectedPackage(packageName)) {
            return;
        }

        try {
            SharedPreferences prefs = loadModulePreferences();
            SpoofConfig.ResolvedRule rule = SpoofConfig.resolve(packageName, prefs);
            if (rule == null) {
                return;
            }

            SpoofEngine.apply(rule.profile, rule.tier, loadPackageParam.classLoader);

            if (BuildConfig.DEBUG) {
                Log.d(DEBUG_TAG, "Applied " + rule.profile.id + " (" + rule.tier.name() + ") to " + packageName);
            }
        } catch (Throwable t) {
            if (BuildConfig.DEBUG) {
                Log.d(DEBUG_TAG, "handleLoadPackage error for " + packageName, t);
            }
        }
    }

    private static SharedPreferences loadModulePreferences() {
        try {
            XSharedPreferences xPrefs = new XSharedPreferences(
                    BuildConfig.APPLICATION_ID,
                    SpoofConfig.PREFS_NAME
            );
            xPrefs.reload();
            if (xPrefs.getFile().canRead()) {
                return xPrefs;
            }
        } catch (Throwable t) {
            if (BuildConfig.DEBUG) {
                Log.d(DEBUG_TAG, "XSharedPreferences unavailable, using built-in defaults", t);
            }
        }
        return null;
    }
}
