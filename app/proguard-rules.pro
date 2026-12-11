# Keep Xposed module entry point and settings activity
-keep class io.github.rushiranpise.gameunlocker.GAMEUNLOCKER {
    public <init>();
    public void handleLoadPackage(de.robv.android.xposed.callbacks.XC_LoadPackage$LoadPackageParam);
}
-keep class io.github.rushiranpise.gameunlocker.SettingsActivity { *; }

# Keep Xposed API references intact
-dontwarn de.robv.android.xposed.**

# Strip all verbose/debug logging from release builds (stealth hygiene)
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}

# Remove identifying source file names in release builds
-renamesourcefileattribute SourceFile
