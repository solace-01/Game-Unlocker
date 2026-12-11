package io.github.rushiranpise.gameunlocker;

import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Central configuration model for Game Unlocker.
 * Combines curated built-in game mappings with optional user overrides stored
 * via LSPosed XSharedPreferences (zero storage permissions required).
 */
public final class SpoofConfig {

    public static final String PREFS_NAME = "game_unlocker_prefs";

    public static final String KEY_GLOBAL_TIER = "global_default_tier";
    public static final String KEY_FALLBACK_ENABLED = "fallback_enabled";
    public static final String KEY_FALLBACK_PROFILE = "fallback_profile";
    public static final String KEY_CUSTOM_PACKAGES = "custom_packages";
    public static final String KEY_PKG_PROFILE_PREFIX = "pkg_profile_";
    public static final String KEY_PKG_TIER_PREFIX = "pkg_tier_";

    public static final String TIER_INHERIT = "INHERIT";

    public enum SpoofTier {
        /**
         * Tier 1 (Recommended default): consistent android.os.Build fields +
         * android.os.SystemProperties hardware/product identity spoofing only.
         * Zero graphics API hooks, zero memory/binary tampering.
         */
        STEALTH("Stealth (Standard)"),

        /**
         * Tier 2 (Opt-in graphics tier): everything in Stealth PLUS Java-layer
         * OpenGL ES GL_RENDERER / GL_VENDOR string matching for games that
         * check GPU renderer strings alongside Build/SystemProperties.
         */
        EXTENDED("Extended (Graphics-Tier)"),

        /**
         * Explicitly disables spoofing for a specific package without removing
         * it from LSPosed scope.
         */
        DISABLED("Disabled");

        public final String label;

        SpoofTier(String label) {
            this.label = label;
        }

        public static SpoofTier fromName(String raw, SpoofTier fallback) {
            if (raw == null) {
                return fallback;
            }
            try {
                return SpoofTier.valueOf(raw);
            } catch (IllegalArgumentException ignored) {
                return fallback;
            }
        }
    }

    public static final class ResolvedRule {
        public final DeviceProfile profile;
        public final SpoofTier tier;

        public ResolvedRule(DeviceProfile profile, SpoofTier tier) {
            this.profile = profile;
            this.tier = tier;
        }
    }

    private static final Map<String, DeviceProfile> BUILTIN_GAMES;

    static {
        Map<String, DeviceProfile> map = new LinkedHashMap<>();

        // Monster Hunter Outlanders (SEA Garena + Global Level Infinite / Tencent)
        // Defaults to Samsung Galaxy S25 Ultra (SM-S938B / SM8750 / Adreno 830),
        // widely present in UE5/Tencent high-tier whitelists. Users can switch to
        // S26 Ultra, S24 Ultra, ROG Phone 8 Pro, etc. from the app UI.
        map.put("com.garena.game.mho", DeviceProfile.S25U);
        map.put("com.tencent.mhadv", DeviceProfile.S25U);

        // Modern opt-in UE5 / Unity titles (not auto-scoped; enable manually in LSPosed/Vector)
        map.put("com.hottagames.nte", DeviceProfile.S25U);
        map.put("com.kurogame.wutheringwaves.global", DeviceProfile.S25U);
        map.put("com.HoYoverse.hkrpgoversea", DeviceProfile.S25U);

        // ASUS ROG Phone 6
        addAll(map, DeviceProfile.ROG6,
                "com.activision.callofduty.shooter",
                "com.activision.callofudty.warzone",
                "com.ea.gp.fifamobile",
                "com.gameloft.android.ANMP.GloftA9HM",
                "com.madfingergames.legends",
                "com.pearlabyss.blackdesertm",
                "com.pearlabyss.blackdesertm.gl"
        );

        // Sony Xperia 5 II
        addAll(map, DeviceProfile.XP5,
                "com.garena.game.codm",
                "com.tencent.tmgp.kr.codm",
                "com.vng.codmvn",
                "com.garena.game.kgvn"
        );

        // OnePlus 8 Pro
        addAll(map, DeviceProfile.OP8P,
                "com.netease.lztgglobal",
                "com.pubg.imobile",
                "com.pubg.krmobile",
                "com.rekoo.pubgm",
                "com.riotgames.league.wildrift",
                "com.riotgames.league.wildrifttw",
                "com.riotgames.league.wildriftvn",
                "com.riotgames.league.teamfighttactics",
                "com.riotgames.league.teamfighttacticstw",
                "com.riotgames.league.teamfighttacticsvn",
                "com.tencent.ig",
                "com.tencent.tmgp.pubgmhd",
                "com.vng.pubgmobile",
                "vng.games.revelation.mobile",
                "com.ngame.allstar.eu",
                "com.mojang.minecraftpe",
                "com.YoStar.AetherGazer",
                "com.miHoYo.GenshinImpact",
                "com.garena.game.lmjx"
        );

        // OnePlus 9 Pro
        addAll(map, DeviceProfile.OP9P,
                "com.epicgames.fortnite",
                "com.epicgames.portal",
                "com.tencent.lolm",
                "jp.konami.pesam"
        );

        // Xiaomi 11T Pro
        addAll(map, DeviceProfile.MI11TP,
                "com.ea.gp.apexlegendsmobilefps",
                "com.mobilelegends.mi",
                "com.levelinfinite.hotta.gp",
                "com.supercell.clashofclans",
                "com.vng.mlbbvn"
        );

        // Xiaomi 13 Pro
        addAll(map, DeviceProfile.MI13P,
                "com.levelinfinite.sgameGlobal",
                "com.tencent.tmgp.sgame"
        );

        // POCO F5
        addAll(map, DeviceProfile.F5,
                "com.dts.freefiremax",
                "com.dts.freefireth",
                "com.mobile.legends"
        );

        // Black Shark 4
        addAll(map, DeviceProfile.BS4,
                "com.proximabeta.mf.uamo"
        );

        // iQOO 11 Pro
        addAll(map, DeviceProfile.IQ11P,
                "com.tencent.KiHan",
                "com.tencent.tmgp.cf",
                "com.tencent.tmgp.cod",
                "com.tencent.tmgp.gnyx"
        );

        BUILTIN_GAMES = Collections.unmodifiableMap(map);
    }

    private static void addAll(Map<String, DeviceProfile> map, DeviceProfile profile, String... packages) {
        for (String pkg : packages) {
            map.put(pkg, profile);
        }
    }

    private SpoofConfig() {
    }

    public static Map<String, DeviceProfile> getBuiltinGames() {
        return BUILTIN_GAMES;
    }

    public static DeviceProfile getBuiltinProfile(String packageName) {
        if (packageName == null) {
            return null;
        }
        return BUILTIN_GAMES.get(packageName);
    }

    /**
     * Resolves the effective profile and safety tier for a target package using
     * optional SharedPreferences (or XSharedPreferences). Returns null when the
     * package should NOT be spoofed.
     */
    public static ResolvedRule resolve(String packageName, SharedPreferences prefs) {
        if (ScopeGuard.isProtectedPackage(packageName)) {
            return null;
        }

        SpoofTier globalTier = SpoofTier.STEALTH;
        boolean fallbackEnabled = false;
        DeviceProfile fallbackProfile = DeviceProfile.S25U;
        DeviceProfile overrideProfile = null;
        String overrideTierRaw = null;

        if (prefs != null) {
            try {
                String globalTierRaw = prefs.getString(KEY_GLOBAL_TIER, SpoofTier.STEALTH.name());
                globalTier = SpoofTier.fromName(globalTierRaw, SpoofTier.STEALTH);
                if (globalTier == SpoofTier.DISABLED) {
                    globalTier = SpoofTier.STEALTH;
                }
                fallbackEnabled = prefs.getBoolean(KEY_FALLBACK_ENABLED, false);
                fallbackProfile = DeviceProfile.getOrDefault(
                        prefs.getString(KEY_FALLBACK_PROFILE, DeviceProfile.S25U.id),
                        DeviceProfile.S25U
                );
                String overrideProfileId = prefs.getString(KEY_PKG_PROFILE_PREFIX + packageName, null);
                if (overrideProfileId != null) {
                    overrideProfile = DeviceProfile.getById(overrideProfileId);
                }
                overrideTierRaw = prefs.getString(KEY_PKG_TIER_PREFIX + packageName, null);
            } catch (Throwable ignored) {
                // Fail safely to built-in stealth defaults if prefs cannot be read.
            }
        }

        // Determine effective tier
        SpoofTier effectiveTier = globalTier;
        if (overrideTierRaw != null && !TIER_INHERIT.equals(overrideTierRaw)) {
            effectiveTier = SpoofTier.fromName(overrideTierRaw, globalTier);
        }
        if (effectiveTier == SpoofTier.DISABLED) {
            return null;
        }

        // Priority: explicit user override -> built-in game mapping -> opt-in fallback
        if (overrideProfile != null) {
            return new ResolvedRule(overrideProfile, effectiveTier);
        }

        DeviceProfile builtin = BUILTIN_GAMES.get(packageName);
        if (builtin != null) {
            return new ResolvedRule(builtin, effectiveTier);
        }

        if (fallbackEnabled) {
            return new ResolvedRule(fallbackProfile, effectiveTier);
        }

        return null;
    }

    public static Set<String> getCustomPackages(SharedPreferences prefs) {
        Set<String> result = new TreeSet<>();
        if (prefs == null) {
            return result;
        }
        Set<String> saved = prefs.getStringSet(KEY_CUSTOM_PACKAGES, null);
        if (saved != null) {
            result.addAll(saved);
        }
        return result;
    }

    public static void savePackageOverride(
            SharedPreferences prefs,
            String packageName,
            String profileId,
            String tierName
    ) {
        if (prefs == null || !ScopeGuard.isValidPackageName(packageName)) {
            return;
        }
        String pkg = packageName.trim();
        Set<String> updated = getCustomPackages(prefs);
        updated.add(pkg);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putStringSet(KEY_CUSTOM_PACKAGES, updated);
        if (profileId != null) {
            editor.putString(KEY_PKG_PROFILE_PREFIX + pkg, profileId);
        }
        if (tierName != null) {
            editor.putString(KEY_PKG_TIER_PREFIX + pkg, tierName);
        }
        editor.apply();
    }

    public static void removePackageOverride(SharedPreferences prefs, String packageName) {
        if (prefs == null || packageName == null) {
            return;
        }
        String pkg = packageName.trim();
        Set<String> updated = getCustomPackages(prefs);
        updated.remove(pkg);
        prefs.edit()
                .putStringSet(KEY_CUSTOM_PACKAGES, updated)
                .remove(KEY_PKG_PROFILE_PREFIX + pkg)
                .remove(KEY_PKG_TIER_PREFIX + pkg)
                .apply();
    }
}
