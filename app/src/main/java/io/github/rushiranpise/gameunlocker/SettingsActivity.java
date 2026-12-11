package io.github.rushiranpise.gameunlocker;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lightweight, zero-dependency, zero-permission configuration screen for Game Unlocker.
 * Lets non-technical users pick device profiles, switch Stealth vs Extended safety tiers,
 * configure Monster Hunter Outlanders, and add custom regional/beta package IDs.
 */
public class SettingsActivity extends Activity {

    private static final String[] MHO_PACKAGES = new String[]{
            "com.garena.game.mho",
            "com.tencent.mhadv"
    };
    private static final String[] MHO_LABELS = new String[]{
            "Monster Hunter Outlanders (SEA / Garena)",
            "Monster Hunter Outlanders (Global / Level Infinite)"
    };

    private SharedPreferences prefs;
    private boolean worldReadableActive;
    private LinearLayout rootContent;
    private boolean suppressListeners;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initPrefs();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#111318"));
        scrollView.setFillViewport(true);

        rootContent = new LinearLayout(this);
        rootContent.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        rootContent.setPadding(pad, dp(20), pad, dp(32));
        scrollView.addView(rootContent, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        setContentView(scrollView);
        renderUi();
    }

    @SuppressWarnings("deprecation")
    @SuppressLint("WorldReadableFiles")
    private void initPrefs() {
        try {
            prefs = getSharedPreferences(SpoofConfig.PREFS_NAME, Context.MODE_WORLD_READABLE);
            worldReadableActive = true;
        } catch (SecurityException e) {
            prefs = getSharedPreferences(SpoofConfig.PREFS_NAME, Context.MODE_PRIVATE);
            worldReadableActive = false;
        }
    }

    private void renderUi() {
        suppressListeners = true;
        rootContent.removeAllViews();

        // Header
        TextView title = makeText("Game Unlocker", 22, Color.WHITE, true);
        rootContent.addView(title);

        TextView subtitle = makeText(
                "v" + BuildConfig.VERSION_NAME + "  •  Clean Framework Spoofing (Zero Binary Patching)",
                13, Color.parseColor("#9AA4B2"), false
        );
        subtitle.setPadding(0, dp(2), 0, dp(14));
        rootContent.addView(subtitle);

        // Status banner
        LinearLayout statusCard = makeCard(worldReadableActive ? "#173022" : "#3A2616");
        TextView statusTitle = makeText(
                worldReadableActive
                        ? "Active: Settings sync with LSPosed / Vector"
                        : "Action Needed: Enable module in LSPosed / Vector",
                14,
                worldReadableActive ? Color.parseColor("#6EE7B7") : Color.parseColor("#FBBF24"),
                true
        );
        TextView statusBody = makeText(
                worldReadableActive
                        ? "After changing a profile or safety tier, Force Stop the game and relaunch it."
                        : "Enable Game Unlocker in LSPosed/Vector Manager, tick your games in Scope, then reopen this app so settings can be shared with games.",
                12, Color.parseColor("#D1D5DB"), false
        );
        statusBody.setPadding(0, dp(4), 0, 0);
        statusCard.addView(statusTitle);
        statusCard.addView(statusBody);
        rootContent.addView(statusCard);

        // Monster Hunter Outlanders quick card
        rootContent.addView(makeSectionTitle("Monster Hunter Outlanders"));
        LinearLayout mhoCard = makeCard("#1A1F2B");
        TextView mhoHint = makeText(
                "Recommended: Samsung Galaxy S25 Ultra (SD 8 Elite) in Stealth Tier first. "
                        + "If higher graphics stay locked, try Extended Tier or switch to S26 Ultra / ROG Phone 8 Pro.",
                12, Color.parseColor("#9CA3AF"), false
        );
        mhoHint.setPadding(0, 0, 0, dp(10));
        mhoCard.addView(mhoHint);

        for (int i = 0; i < MHO_PACKAGES.length; i++) {
            final String pkg = MHO_PACKAGES[i];
            final String label = MHO_LABELS[i];
            mhoCard.addView(buildGameRow(pkg, label, false));
            if (i == 0) {
                mhoCard.addView(makeDivider());
            }
        }
        rootContent.addView(mhoCard);

        // Global Safety & Fallback card
        rootContent.addView(makeSectionTitle("Global Safety & Stealth"));
        LinearLayout safetyCard = makeCard("#1A1F2B");

        safetyCard.addView(makeText("Default Safety Tier", 14, Color.WHITE, true));
        TextView tierDesc = makeText(
                "• Stealth (Recommended): Spoofs consistent Build + SystemProperties only. Lowest ban risk.\n"
                        + "• Extended: Also spoofs Java OpenGL GPU renderer/vendor strings for strict UE/Unity checks.",
                12, Color.parseColor("#9CA3AF"), false
        );
        tierDesc.setPadding(0, dp(4), 0, dp(8));
        safetyCard.addView(tierDesc);

        final String[] globalTierIds = new String[]{
                SpoofConfig.SpoofTier.STEALTH.name(),
                SpoofConfig.SpoofTier.EXTENDED.name()
        };
        final String[] globalTierLabels = new String[]{
                "Stealth (Standard — Lowest Risk)",
                "Extended (Graphics-Tier — Adds OpenGL GPU Match)"
        };
        Spinner globalTierSpinner = makeSpinner(globalTierLabels);
        String savedGlobalTier = prefs.getString(SpoofConfig.KEY_GLOBAL_TIER, SpoofConfig.SpoofTier.STEALTH.name());
        globalTierSpinner.setSelection(SpoofConfig.SpoofTier.EXTENDED.name().equals(savedGlobalTier) ? 1 : 0);
        globalTierSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (!suppressListeners) {
                    prefs.edit().putString(SpoofConfig.KEY_GLOBAL_TIER, globalTierIds[pos]).apply();
                    renderUi();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        safetyCard.addView(globalTierSpinner);

        safetyCard.addView(makeDivider());

        // Fallback toggle for manually scoped unknown games
        LinearLayout fallbackRow = new LinearLayout(this);
        fallbackRow.setOrientation(LinearLayout.HORIZONTAL);
        fallbackRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout fallbackLabels = new LinearLayout(this);
        fallbackLabels.setOrientation(LinearLayout.VERTICAL);
        fallbackLabels.addView(makeText("Auto-spoof other scoped games", 14, Color.WHITE, true));
        fallbackLabels.addView(makeText(
                "OFF by default. When ON, any unlisted game you tick in LSPosed/Vector uses the fallback profile below (system apps & Play Services are always blocked).",
                12, Color.parseColor("#9CA3AF"), false
        ));
        LinearLayout.LayoutParams lblParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lblParams.setMargins(0, 0, dp(10), 0);
        fallbackRow.addView(fallbackLabels, lblParams);

        Switch fallbackSwitch = new Switch(this);
        fallbackSwitch.setChecked(prefs.getBoolean(SpoofConfig.KEY_FALLBACK_ENABLED, false));
        fallbackSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!suppressListeners) {
                prefs.edit().putBoolean(SpoofConfig.KEY_FALLBACK_ENABLED, isChecked).apply();
            }
        });
        fallbackRow.addView(fallbackSwitch);
        safetyCard.addView(fallbackRow);

        TextView fbProfileLabel = makeText("Fallback Device Profile", 13, Color.parseColor("#D1D5DB"), true);
        fbProfileLabel.setPadding(0, dp(10), 0, dp(4));
        safetyCard.addView(fbProfileLabel);

        final List<DeviceProfile> allProfiles = DeviceProfile.all();
        String[] profileLabels = new String[allProfiles.size()];
        String savedFallbackId = prefs.getString(SpoofConfig.KEY_FALLBACK_PROFILE, DeviceProfile.S25U.id);
        int fbIndex = 0;
        for (int i = 0; i < allProfiles.size(); i++) {
            profileLabels[i] = allProfiles.get(i).displayName;
            if (allProfiles.get(i).id.equals(savedFallbackId)) {
                fbIndex = i;
            }
        }
        Spinner fbSpinner = makeSpinner(profileLabels);
        fbSpinner.setSelection(fbIndex);
        fbSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (!suppressListeners) {
                    prefs.edit().putString(SpoofConfig.KEY_FALLBACK_PROFILE, allProfiles.get(pos).id).apply();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        safetyCard.addView(fbSpinner);
        rootContent.addView(safetyCard);

        // Custom Games & Per-Game Overrides
        rootContent.addView(makeSectionTitle("Custom Games & Overrides"));
        LinearLayout customCard = makeCard("#1A1F2B");

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);

        Button addBtn = makeButton("+ Add Custom Game", "#2563EB");
        addBtn.setOnClickListener(v -> showEditPackageDialog(null));
        LinearLayout.LayoutParams btn1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btn1.setMargins(0, 0, dp(6), 0);
        actionRow.addView(addBtn, btn1);

        Button browseBtn = makeButton("Built-in Games", "#374151");
        browseBtn.setOnClickListener(v -> showBuiltinGamesDialog());
        LinearLayout.LayoutParams btn2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btn2.setMargins(dp(6), 0, 0, 0);
        actionRow.addView(browseBtn, btn2);
        customCard.addView(actionRow);

        Set<String> customPkgs = SpoofConfig.getCustomPackages(prefs);
        List<String> extraCustom = new ArrayList<>();
        for (String pkg : customPkgs) {
            if (!pkg.equals(MHO_PACKAGES[0]) && !pkg.equals(MHO_PACKAGES[1])) {
                extraCustom.add(pkg);
            }
        }

        if (extraCustom.isEmpty()) {
            TextView empty = makeText(
                    "No custom games added yet. Tap \"+ Add Custom Game\" to enter any regional/beta package ID (for example, a different regional build of Monster Hunter Outlanders or another game).",
                    12, Color.parseColor("#9CA3AF"), false
            );
            empty.setPadding(0, dp(12), 0, 0);
            customCard.addView(empty);
        } else {
            for (String pkg : extraCustom) {
                customCard.addView(makeDivider());
                customCard.addView(buildGameRow(pkg, pkg, true));
            }
        }
        rootContent.addView(customCard);

        // Reset button
        Button resetBtn = makeButton("Reset All Settings to Defaults", "#4B1D1D");
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        resetParams.setMargins(0, dp(16), 0, 0);
        resetBtn.setOnClickListener(v -> confirmReset());
        rootContent.addView(resetBtn, resetParams);

        suppressListeners = false;
    }

    private View buildGameRow(final String pkg, String titleText, boolean removable) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        SpoofConfig.ResolvedRule resolved = SpoofConfig.resolve(pkg, prefs);
        String tierRaw = prefs.getString(SpoofConfig.KEY_PKG_TIER_PREFIX + pkg, SpoofConfig.TIER_INHERIT);

        TextView nameView = makeText(titleText, 14, Color.WHITE, true);
        row.addView(nameView);

        if (!titleText.equals(pkg)) {
            TextView pkgView = makeText(pkg, 12, Color.parseColor("#93C5FD"), false);
            row.addView(pkgView);
        }

        String summary;
        if (SpoofConfig.SpoofTier.DISABLED.name().equals(tierRaw) || resolved == null) {
            summary = "Status: Disabled";
        } else {
            String tierText = SpoofConfig.TIER_INHERIT.equals(tierRaw)
                    ? resolved.tier.label + " (Global)"
                    : resolved.tier.label;
            summary = "Profile: " + resolved.profile.displayName + "\nTier: " + tierText;
        }
        TextView detailView = makeText(summary, 12, Color.parseColor("#CBD5E1"), false);
        detailView.setPadding(0, dp(4), 0, dp(8));
        row.addView(detailView);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button editBtn = makeButton("Configure", "#2D3748");
        editBtn.setOnClickListener(v -> showEditPackageDialog(pkg));
        buttons.addView(editBtn);

        if (removable) {
            Button removeBtn = makeButton("Remove", "#5C2222");
            LinearLayout.LayoutParams rmParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rmParams.setMargins(dp(8), 0, 0, 0);
            removeBtn.setOnClickListener(v -> {
                SpoofConfig.removePackageOverride(prefs, pkg);
                Toast.makeText(this, "Removed " + pkg, Toast.LENGTH_SHORT).show();
                renderUi();
            });
            buttons.addView(removeBtn, rmParams);
        }

        row.addView(buttons);
        return row;
    }

    private void showEditPackageDialog(final String existingPackage) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(14), dp(20), dp(6));

        final EditText pkgInput = new EditText(this);
        pkgInput.setHint("e.g. com.garena.game.mho");
        pkgInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        if (existingPackage != null) {
            pkgInput.setText(existingPackage);
            pkgInput.setEnabled(false);
        }
        layout.addView(makeDialogLabel("Game Package ID:"));
        layout.addView(pkgInput);

        final List<DeviceProfile> allProfiles = DeviceProfile.all();
        String[] profileNames = new String[allProfiles.size()];
        DeviceProfile currentProfile = existingPackage != null
                ? DeviceProfile.getOrDefault(
                prefs.getString(SpoofConfig.KEY_PKG_PROFILE_PREFIX + existingPackage, null),
                SpoofConfig.getBuiltinProfile(existingPackage) != null
                        ? SpoofConfig.getBuiltinProfile(existingPackage)
                        : DeviceProfile.S25U)
                : DeviceProfile.S25U;

        int selectedProfileIdx = 0;
        for (int i = 0; i < allProfiles.size(); i++) {
            profileNames[i] = allProfiles.get(i).displayName;
            if (allProfiles.get(i).id.equals(currentProfile.id)) {
                selectedProfileIdx = i;
            }
        }

        layout.addView(makeDialogLabel("Spoof Device Profile:"));
        final Spinner profileSpinner = new Spinner(this);
        profileSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, profileNames));
        profileSpinner.setSelection(selectedProfileIdx);
        layout.addView(profileSpinner);

        final String[] tierValues = new String[]{
                SpoofConfig.TIER_INHERIT,
                SpoofConfig.SpoofTier.STEALTH.name(),
                SpoofConfig.SpoofTier.EXTENDED.name(),
                SpoofConfig.SpoofTier.DISABLED.name()
        };
        final String[] tierNames = new String[]{
                "Use Global Default",
                "Stealth (Build + Properties only)",
                "Extended (+ OpenGL GPU Match)",
                "Disabled (Do not spoof)"
        };
        String currentTier = existingPackage != null
                ? prefs.getString(SpoofConfig.KEY_PKG_TIER_PREFIX + existingPackage, SpoofConfig.TIER_INHERIT)
                : SpoofConfig.TIER_INHERIT;
        int selectedTierIdx = 0;
        for (int i = 0; i < tierValues.length; i++) {
            if (tierValues[i].equals(currentTier)) {
                selectedTierIdx = i;
            }
        }

        layout.addView(makeDialogLabel("Safety Tier:"));
        final Spinner tierSpinner = new Spinner(this);
        tierSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tierNames));
        tierSpinner.setSelection(selectedTierIdx);
        layout.addView(tierSpinner);

        new AlertDialog.Builder(this)
                .setTitle(existingPackage == null ? "Add Custom Game" : "Configure Game")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String pkg = pkgInput.getText().toString().trim();
                    if (!ScopeGuard.isValidPackageName(pkg)) {
                        Toast.makeText(
                                this,
                                "Invalid or protected package ID. System apps & Play Services cannot be spoofed.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }
                    DeviceProfile chosen = allProfiles.get(profileSpinner.getSelectedItemPosition());
                    String chosenTier = tierValues[tierSpinner.getSelectedItemPosition()];
                    SpoofConfig.savePackageOverride(prefs, pkg, chosen.id, chosenTier);
                    Toast.makeText(
                            this,
                            "Saved. Tick " + pkg + " in LSPosed/Vector scope and Force Stop the game.",
                            Toast.LENGTH_LONG
                    ).show();
                    renderUi();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBuiltinGamesDialog() {
        Map<String, DeviceProfile> builtins = SpoofConfig.getBuiltinGames();
        final List<String> pkgs = new ArrayList<>(builtins.keySet());
        String[] items = new String[pkgs.size()];
        for (int i = 0; i < pkgs.size(); i++) {
            String pkg = pkgs.get(i);
            SpoofConfig.ResolvedRule rule = SpoofConfig.resolve(pkg, prefs);
            String profileText = rule != null ? rule.profile.id : "Disabled";
            items[i] = pkg + "  [" + profileText + "]";
        }

        new AlertDialog.Builder(this)
                .setTitle("Built-in Games (Tap to Override)")
                .setItems(items, (dialog, which) -> showEditPackageDialog(pkgs.get(which)))
                .setNegativeButton("Close", null)
                .show();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Settings?")
                .setMessage("This clears custom game entries and restores Stealth Mode defaults.")
                .setPositiveButton("Reset", (dialog, which) -> {
                    prefs.edit().clear().apply();
                    Toast.makeText(this, "Settings reset to Stealth defaults.", Toast.LENGTH_SHORT).show();
                    renderUi();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private TextView makeSectionTitle(String text) {
        TextView tv = makeText(text, 15, Color.parseColor("#60A5FA"), true);
        tv.setPadding(dp(2), dp(16), 0, dp(8));
        return tv;
    }

    private TextView makeDialogLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(10), 0, dp(4));
        return tv;
    }

    private TextView makeText(String text, float sizeSp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return tv;
    }

    private LinearLayout makeCard(String hexColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        int pad = dp(14);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(6));
        card.setLayoutParams(params);
        return card;
    }

    private View makeDivider() {
        View v = new View(this);
        v.setBackgroundColor(Color.parseColor("#2D3748"));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(1)
        );
        params.setMargins(0, dp(10), 0, dp(10));
        v.setLayoutParams(params);
        return v;
    }

    private Spinner makeSpinner(String[] items) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                items
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.WHITE);
                tv.setPadding(dp(8), dp(8), dp(8), dp(8));
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#252C3B"));
        bg.setCornerRadius(dp(8));
        spinner.setBackground(bg);
        return spinner;
    }

    private Button makeButton(String label, String hexColor) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(8));
        btn.setBackground(bg);
        btn.setPadding(dp(12), dp(8), dp(12), dp(8));
        return btn;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }
}
