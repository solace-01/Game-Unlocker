package io.github.rushiranpise.gameunlocker;

import android.annotation.SuppressLint;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.Field;
import java.security.KeyStore;
import java.util.Arrays;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

@SuppressLint("DiscouragedPrivateApi")
@SuppressWarnings("ConstantConditions")
public class GAMEUNLOCKER implements IXposedHookLoadPackage {

    private static final String TAG = GAMEUNLOCKER.class.getSimpleName();
    // Packages to Spoof as ROG Phone 6
    private static final String[] packagesToChangeROG6 = {
        "com.activision.callofduty.shooter",
        "com.activision.callofudty.warzone",
        "com.ea.gp.fifamobile",
        "com.gameloft.android.ANMP.GloftA9HM",
        "com.madfingergames.legends",
        "com.pearlabyss.blackdesertm",
        "com.pearlabyss.blackdesertm.gl"
    };

    // Packages to Spoof as Xperia 5
    private static final String[] packagesToChangeXP5 = {
        "com.garena.game.codm",
        "com.tencent.tmgp.kr.codm",
        "com.vng.codmvn",
        "com.garena.game.kgvn"
    };

    // Packages to Spoof as OnePlus 8 Pro
    private static final String[] packagesToChangeOP8P = {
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
    };

    // Packages to Spoof as OnePlus 9 Pro
    private static final String[] packagesToChangeOP9P = {
        "com.epicgames.fortnite",
        "com.epicgames.portal",
        "com.tencent.lolm",
        "jp.konami.pesam"
    };

    // Packages to Spoof as Mi 11T Pro
    private static final String[] packagesToChangeMI11TP = {
        "com.ea.gp.apexlegendsmobilefps",
        "com.mobilelegends.mi",
        "com.levelinfinite.hotta.gp",
        "com.supercell.clashofclans",
        "com.vng.mlbbvn"
    };

    // Packages to Spoof as Xiaomi 13 Pro
    private static final String[] packagesToChangeMI13P = {
        "com.levelinfinite.sgameGlobal",
        "com.tencent.tmgp.sgame"
    };

    // Packages to Spoof as POCO F5
    private static final String[] packagesToChangeF5 = {
        "com.dts.freefiremax",
        "com.dts.freefireth",
        "com.mobile.legends"
    };

    // Packages to Spoof as Black Shark 4
    private static final String[] packagesToChangeBS4 = {
        "com.proximabeta.mf.uamo"
    };

    // Packages to Spoof as iQOO 11 Pro
    private static final String[] packagesToChangeiQ11P = {
        "com.tencent.KiHan",
        "com.tencent.tmgp.cf",
        "com.tencent.tmgp.cod",
        "com.tencent.tmgp.gnyx"
    };

    // Packages to Spoof as Samsung Galaxy S26 Ultra
    private static final String[] packagesToChangeS26U = {
        "com.garena.game.mho",
        "com.tencent.mhadv",
        // Experimental, opt-in: not in the recommended scope (strings.xml).
        // Tick these manually in Vector to test them.
        "com.hottagames.nte",
        "com.kurogame.wutheringwaves.global",
        "com.HoYoverse.hkrpgoversea"
    };

    // EXPERIMENT (Monster Hunter Outlanders only): also spoof the model through
    // android.os.SystemProperties, because the game reads the real model that way
    // instead of Build.MODEL. Remove a package from this list to turn it off.
    private static final String[] packagesWithPropHook = {
        "com.garena.game.mho",
        "com.tencent.mhadv"
    };

    // Log each distinct ro.* key the game reads (once) so we can see what it asks for.
    // Set to false once the experiment is done.
    private static final boolean LOG_PROP_READS = true;

    private static final String SPOOF_MODEL = "SM-S948B";
    private static final String SPOOF_MANUFACTURER = "samsung";
    private static final Set<String> loggedPropKeys =
        Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    // EXPERIMENT 2 (Garena build com.garena.game.mho 1.0.11.0.3284123 only):
    // once libUnreal.so is mapped, patch the game's device-level functions in
    // memory. No file on disk is touched and a game restart undoes it. Offsets and
    // bytes come from the MHO Patcher profile for this exact build. Every location
    // is verified first: if any byte differs (other build, game update) nothing is
    // written. Remove the package from this list to turn it off.
    private static final String[] packagesWithMemPatch = {
        "com.garena.game.mho"
    };
    private static final String MEM_PATCH_LIBRARY = "libUnreal.so";
    private static final long MEM_PATCH_TIMEOUT_MS = 120000L;
    private static final int MEM_APPLIED = 0;
    private static final int MEM_NOT_READY = 1;
    private static final int MEM_MISMATCH = 2;
    private static final int MEM_ERROR = 3;
    private static volatile boolean memPatchDone = false;
    private static final Object memPatchLock = new Object();

    private static final class MemPatch {
        final String name;
        final long offset;
        final byte[] before;
        final byte[] after;

        MemPatch(String name, long offset, String beforeHex, String afterHex) {
            this.name = name;
            this.offset = offset;
            this.before = hexToBytes(beforeHex);
            this.after = hexToBytes(afterHex);
            if (before.length != after.length) {
                throw new IllegalArgumentException("length mismatch: " + name);
            }
        }
    }

    // File offsets inside libUnreal.so, taken from the MHO Patcher profile
    // "MH Outlanders - Asia 1.0.11.0.3284123" (device level set).
    private static final MemPatch[] DEVICE_LEVEL_PATCHES = {
        new MemPatch("DeviceCheck_LocalFlag", 226312796L,
            "0a905239",
            "ea031f2a"),
        new MemPatch("gpm_get_local_native", 223782444L,
            "ffc300d1fd7b01a9",
            "e0008052c0035fd6"),
        new MemPatch("gpm_get_local_blueprint", 267877444L,
            "ffc300d1fd7b01a9f44f02a9fd430091291040f9881102f060ec0190",
            "281040f91f0100f10805889a281000f9e800805248000039c0035fd6"),
        new MemPatch("gpm_should_use_native", 267878708L,
            "fd7bbea9f44f01a9",
            "20008052c0035fd6"),
        new MemPatch("gpm_should_use_blueprint", 242949164L,
            "fd7bbda9f50b00f9f44f02a9fd030091281040f9f30302aad4cf02b0",
            "281040f91f0100f10805889a281000f92800805248000039c0035fd6")
    };

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {

        String packageName = loadPackageParam.packageName;

        // Asus
        if (Arrays.asList(packagesToChangeROG6).contains(packageName)) {
            propsToChangeROG6();
            XposedBridge.log("Spoofed " + packageName + " as Asus ROG 6");
        }

        // Black Shark
        if (Arrays.asList(packagesToChangeBS4).contains(packageName)) {
            propsToChangeBS4();
            XposedBridge.log("Spoofed " + packageName + " as Black Shark 4");
        }

        // Iqoo
        if (Arrays.asList(packagesToChangeiQ11P).contains(packageName)) {
            propsToChangeiQ11P();
            XposedBridge.log("Spoofed " + packageName + " as iQOO 11 Pro");
        }

        // OnePlus
        if (Arrays.asList(packagesToChangeOP8P).contains(packageName)) {
            propsToChangeOP8P();
            XposedBridge.log("Spoofed " + packageName + " as OnePlus 8 Pro");
        }

        if (Arrays.asList(packagesToChangeOP9P).contains(packageName)) {
            propsToChangeOP9P();
            XposedBridge.log("Spoofed " + packageName + " as OnePlus 9 Pro");
        }

        // Poco
        if (Arrays.asList(packagesToChangeF5).contains(packageName)) {
            propsToChangeF5();
            XposedBridge.log("Spoofed " + packageName + " as Poco F5");
        }

        // Samsung
        if (Arrays.asList(packagesToChangeS26U).contains(packageName)) {
            propsToChangeS26U();
            XposedBridge.log("Spoofed " + packageName + " as Samsung Galaxy S26 Ultra");
        }

        // Experiment: SystemProperties hook for Monster Hunter Outlanders only
        if (Arrays.asList(packagesWithPropHook).contains(packageName)) {
            hookSystemProperties(loadPackageParam.classLoader);
            XposedBridge.log("Hooked SystemProperties for " + packageName);
        }

        // Experiment 2: in-memory device-level patch (Garena build only, main process)
        if (Arrays.asList(packagesWithMemPatch).contains(packageName)
                && packageName.equals(loadPackageParam.processName)) {
            startMemPatchPoller();
            XposedBridge.log("Started in-memory patch watcher for " + packageName);
        }

        // Sony
        if (Arrays.asList(packagesToChangeXP5).contains(packageName)) {
            propsToChangeXP5();
            XposedBridge.log("Spoofed " + packageName + " as Sony Xperia 5");
        }

        // Xiaomi
        if (Arrays.asList(packagesToChangeMI11TP).contains(packageName)) {
            propsToChangeMI11TP();
            XposedBridge.log("Spoofed " + packageName + " as Xiaomi Mi 11T Pro");
        }

        if (Arrays.asList(packagesToChangeMI13P).contains(packageName)) {
            propsToChangeMI13P();
            XposedBridge.log("Spoofed " + packageName + " as Xiaomi Mi 13 Pro");
        }
    }

    // Asus
    // Props to Spoof as Asus Rog 6
    private static void propsToChangeROG6() {
        setPropValue("BRAND", "asus");
        setPropValue("MANUFACTURER", "asus");
        setPropValue("DEVICE", "AI2201");
        setPropValue("MODEL", "ASUS_AI2201");
    }

    // Blackshark
    // Props to Spoof as Blackshark 4
    private static void propsToChangeBS4() {
        setPropValue("MANUFACTURER", "blackshark");
        setPropValue("MODEL", "2SM-X706B");
    }

    // Iqoo
    // Props to Spoof as iQOO 11 Pro
    private static void propsToChangeiQ11P() {
        setPropValue("MANUFACTURER", "vivo");
        setPropValue("MODEL", "V2243A");
    }

    // OnePlus
    // Props to Spoof as OnePlus 8 Pro
    private static void propsToChangeOP8P() {
        setPropValue("MANUFACTURER", "OnePlus");
        setPropValue("MODEL", "IN2020");
    }

    // Props to Spoof as OnePlus 9 Pro
    private static void propsToChangeOP9P() {
        setPropValue("MANUFACTURER", "OnePlus");
        setPropValue("MODEL", "LE2123");
    }

    //Poco
    // Props to Spoof as Poco F5
    private static void propsToChangeF5() {
        setPropValue("MANUFACTURER", "Xiaomi");
        setPropValue("MODEL", "23049PCD8G");
    }

    // Samsung
    // Props to Spoof as Samsung Galaxy S26 Ultra
    private static void propsToChangeS26U() {
        setPropValue("MANUFACTURER", "samsung");
        setPropValue("MODEL", "SM-S948B");
    }

    // Sony
    // Props to Spoof as Sony Xperia 5
    private static void propsToChangeXP5() {
        setPropValue("MANUFACTURER", "Sony");
        setPropValue("MODEL", "SO-52A");
    }

    // Xiaomi
    // Props to Spoof as Xiaomi Mi 11T Pro
    private static void propsToChangeMI11TP() {
        setPropValue("MANUFACTURER", "Xiaomi");
        setPropValue("MODEL", "2107113SI");
    }

    // Props to Spoof as Xiaomi Mi 13 Pro
    private static void propsToChangeMI13P() {
        setPropValue("MANUFACTURER", "Xiaomi");
        setPropValue("MODEL", "2210132C");
    }

    // Returns the spoofed value for a system property key, or null to leave it alone.
    private static String spoofedProp(String key) {
        if (key == null || !key.startsWith("ro.product.")) {
            return null;
        }
        if (key.equals("ro.product.model") || key.endsWith(".model")) {
            return SPOOF_MODEL;
        }
        if (key.equals("ro.product.manufacturer") || key.endsWith(".manufacturer")) {
            return SPOOF_MANUFACTURER;
        }
        return null;
    }

    private static boolean isInterestingProp(String key) {
        return key.startsWith("ro.product.")
            || key.startsWith("ro.build.")
            || key.startsWith("ro.soc.")
            || key.startsWith("ro.hardware")
            || key.startsWith("ro.board.")
            || key.startsWith("ro.boot.hardware");
    }

    private static void hookSystemProperties(ClassLoader classLoader) {
        try {
            XC_MethodHook hook = new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        String key = (String) param.args[0];
                        String fake = spoofedProp(key);
                        if (LOG_PROP_READS && key != null && isInterestingProp(key)
                                && loggedPropKeys.add(key)) {
                            Log.d(TAG, "PropRead " + key + " real=" + param.getResult()
                                + (fake != null ? " spoofed=" + fake : ""));
                        }
                        if (fake != null) {
                            param.setResult(fake);
                        }
                    } catch (Throwable t) {
                        XposedBridge.log("SystemProperties hook error: " + Log.getStackTraceString(t));
                    }
                }
            };
            XposedHelpers.findAndHookMethod("android.os.SystemProperties", classLoader,
                "get", String.class, hook);
            XposedHelpers.findAndHookMethod("android.os.SystemProperties", classLoader,
                "get", String.class, String.class, hook);
        } catch (Throwable t) {
            XposedBridge.log("Failed to hook SystemProperties\n" + Log.getStackTraceString(t));
        }
    }

    private static byte[] hexToBytes(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static String bytesToHex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            int v = b & 0xff;
            sb.append(Character.forDigit(v >> 4, 16)).append(Character.forDigit(v & 15, 16));
        }
        return sb.toString();
    }

    // Returns {start, end, fileOffset} for each readable mapping of the library.
    private static List<long[]> findLibraryRegions(String libraryName) throws IOException {
        List<long[]> regions = new ArrayList<long[]>();
        BufferedReader reader = new BufferedReader(new FileReader("/proc/self/maps"));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.endsWith("/" + libraryName)) {
                    continue;
                }
                String[] fields = line.split("\\s+", 6);
                if (fields.length < 6 || fields[1].charAt(0) != 'r') {
                    continue;
                }
                String[] range = fields[0].split("-");
                regions.add(new long[] {
                    Long.parseLong(range[0], 16),
                    Long.parseLong(range[1], 16),
                    Long.parseLong(fields[2], 16)
                });
            }
        } finally {
            reader.close();
        }
        return regions;
    }

    // Maps a file offset to a memory address, or -1 if no mapping covers it yet.
    private static long resolveAddress(List<long[]> regions, MemPatch patch) {
        for (long[] region : regions) {
            long size = region[1] - region[0];
            if (patch.offset >= region[2]
                    && patch.offset + patch.before.length <= region[2] + size) {
                return region[0] + (patch.offset - region[2]);
            }
        }
        return -1L;
    }

    private static byte[] readBytes(RandomAccessFile mem, long address, int length) throws IOException {
        byte[] data = new byte[length];
        mem.seek(address);
        mem.readFully(data);
        return data;
    }

    private static int applyMemoryPatches(List<long[]> regions, MemPatch[] patches) {
        long[] addresses = new long[patches.length];
        for (int i = 0; i < patches.length; i++) {
            addresses[i] = resolveAddress(regions, patches[i]);
            if (addresses[i] < 0) {
                return MEM_NOT_READY;
            }
        }
        RandomAccessFile mem = null;
        int attempted = 0;
        try {
            mem = new RandomAccessFile("/proc/self/mem", "rw");
            // Verify every location before writing anything.
            boolean allOriginal = true;
            boolean allPatched = true;
            for (int i = 0; i < patches.length; i++) {
                byte[] actual = readBytes(mem, addresses[i], patches[i].before.length);
                boolean isBefore = Arrays.equals(actual, patches[i].before);
                boolean isAfter = Arrays.equals(actual, patches[i].after);
                if (!isBefore) {
                    allOriginal = false;
                }
                if (!isAfter) {
                    allPatched = false;
                }
                if (!isBefore && !isAfter) {
                    Log.d(TAG, "MemPatch mismatch at " + patches[i].name + ": expected "
                        + bytesToHex(patches[i].before) + " found " + bytesToHex(actual));
                    return MEM_MISMATCH;
                }
            }
            if (allPatched) {
                Log.d(TAG, "MemPatch: already applied");
                return MEM_APPLIED;
            }
            if (!allOriginal) {
                Log.d(TAG, "MemPatch: mixed state, nothing written");
                return MEM_MISMATCH;
            }
            for (int i = 0; i < patches.length; i++) {
                attempted = i + 1;
                mem.seek(addresses[i]);
                mem.write(patches[i].after);
                byte[] check = readBytes(mem, addresses[i], patches[i].after.length);
                if (!Arrays.equals(check, patches[i].after)) {
                    throw new IOException("verify failed at " + patches[i].name);
                }
                Log.d(TAG, "MemPatch applied " + patches[i].name + " at 0x"
                    + Long.toHexString(addresses[i]));
            }
            return MEM_APPLIED;
        } catch (Throwable t) {
            Log.d(TAG, "MemPatch error: " + Log.getStackTraceString(t));
            if (mem != null) {
                // Best-effort rollback of anything we may have touched.
                for (int i = 0; i < attempted; i++) {
                    try {
                        mem.seek(addresses[i]);
                        mem.write(patches[i].before);
                    } catch (Throwable ignored) {
                        // nothing more we can do
                    }
                }
            }
            return MEM_ERROR;
        } finally {
            if (mem != null) {
                try {
                    mem.close();
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
    }

    // Returns true when finished (applied, or gave up), false to keep waiting.
    private static boolean tryApplyMemoryPatches() {
        if (memPatchDone) {
            return true;
        }
        synchronized (memPatchLock) {
            if (memPatchDone) {
                return true;
            }
            try {
                List<long[]> regions = findLibraryRegions(MEM_PATCH_LIBRARY);
                if (regions.isEmpty()) {
                    return false;
                }
                int result = applyMemoryPatches(regions, DEVICE_LEVEL_PATCHES);
                if (result == MEM_NOT_READY) {
                    return false;
                }
                memPatchDone = true;
                String text = result == MEM_APPLIED ? "applied"
                    : result == MEM_MISMATCH ? "skipped (library bytes differ, other build?)"
                    : "failed";
                Log.d(TAG, "MemPatch finished: " + text);
                XposedBridge.log("In-memory device-level patch " + text);
                return true;
            } catch (Throwable t) {
                memPatchDone = true;
                Log.d(TAG, "MemPatch error: " + Log.getStackTraceString(t));
                return true;
            }
        }
    }

    private static void startMemPatchPoller() {
        Thread poller = new Thread(new Runnable() {
            @Override
            public void run() {
                long deadline = System.currentTimeMillis() + MEM_PATCH_TIMEOUT_MS;
                while (System.currentTimeMillis() < deadline) {
                    if (tryApplyMemoryPatches()) {
                        return;
                    }
                    try {
                        Thread.sleep(20L);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                Log.d(TAG, "MemPatch: " + MEM_PATCH_LIBRARY + " never appeared; nothing patched");
            }
        }, "GU-MemPatch");
        poller.setDaemon(true);
        poller.start();
    }

    private static void setPropValue(String key, Object value) {
        try {
            Log.d(TAG, "Defining prop " + key + " to " + value.toString());
            Field field = Build.class.getDeclaredField(key);
            field.setAccessible(true);
            field.set(null, value);
            field.setAccessible(false);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            XposedBridge.log("Failed to set prop: " + key + "\n" + Log.getStackTraceString(e));
        }
    }
}