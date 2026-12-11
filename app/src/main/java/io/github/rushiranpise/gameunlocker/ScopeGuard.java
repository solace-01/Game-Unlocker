package io.github.rushiranpise.gameunlocker;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Strict scoping guardrail: guarantees the module NEVER spoofs core Android system
 * processes, Google Play Services / Play Store, WebView, itself, or root/Xposed managers,
 * even if accidentally selected in a manager's scope list.
 */
public final class ScopeGuard {

    public static final String MODULE_PACKAGE = "io.github.rushiranpise.gameunlocker";

    private static final Set<String> EXACT_BLOCKLIST = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "android",
            "system",
            MODULE_PACKAGE,
            "com.google.android.gms",
            "com.google.android.gsf",
            "com.google.android.gsf.login",
            "com.android.vending",
            "com.google.android.webview",
            "com.google.android.trichromelibrary",
            "com.topjohnwu.magisk",
            "me.weishu.kernelsu",
            "me.bmax.apatch",
            "org.lsposed.manager",
            "io.github.lsposed.manager"
    )));

    private static final String[] BLOCKED_PREFIXES = new String[]{
            "com.android.",
            "android.",
            "com.google.android.gms.",
            "com.google.android.gsf.",
            "org.lsposed.",
            "io.github.lsposed.",
            "org.matrix.vector"
    };

    private ScopeGuard() {
    }

    public static boolean isProtectedPackage(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return true;
        }
        String pkg = packageName.trim();
        if (EXACT_BLOCKLIST.contains(pkg)) {
            return true;
        }
        for (String prefix : BLOCKED_PREFIXES) {
            if (pkg.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validates user-entered Android package IDs before saving custom rules.
     */
    public static boolean isValidPackageName(String packageName) {
        if (packageName == null) {
            return false;
        }
        String pkg = packageName.trim();
        if (pkg.length() < 3 || pkg.length() > 255 || !pkg.contains(".")) {
            return false;
        }
        if (isProtectedPackage(pkg)) {
            return false;
        }
        String[] segments = pkg.split("\\.", -1);
        if (segments.length < 2) {
            return false;
        }
        for (String seg : segments) {
            if (seg.isEmpty()) {
                return false;
            }
            char first = seg.charAt(0);
            if (!Character.isLetter(first) && first != '_') {
                return false;
            }
            for (int i = 1; i < seg.length(); i++) {
                char c = seg.charAt(i);
                if (!Character.isLetterOrDigit(c) && c != '_') {
                    return false;
                }
            }
        }
        return true;
    }
}
