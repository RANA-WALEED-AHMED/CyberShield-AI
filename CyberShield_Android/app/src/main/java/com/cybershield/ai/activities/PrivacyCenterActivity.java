package com.cybershield.ai.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cybershield.ai.R;
import com.cybershield.ai.adapters.AppPermissionAdapter;
import com.cybershield.ai.models.AppPermissionInfo;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Defensive Privacy Center inspecting launcher-visible apps requesting Camera, Microphone, or Location
 * within Android PackageManager constraints, with direct links to Android App Settings.
 */
public class PrivacyCenterActivity extends AppCompatActivity {

    private final List<AppPermissionInfo> allSensitiveApps = new ArrayList<>();
    private AppPermissionAdapter adapter;
    private TextView tvSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_center);

        tvSummary = findViewById(R.id.tvPrivacySummary);
        RecyclerView rv = findViewById(R.id.rvAppPermissions);
        ChipGroup chipGroup = findViewById(R.id.chipGroupPrivacyFilter);

        findViewById(R.id.btnBackPrivacy).setOnClickListener(v -> finish());

        adapter = new AppPermissionAdapter(new AppPermissionAdapter.OnAppSettingsListener() {
            @Override
            public void onOpenAppSettings(String packageName) {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + packageName));
                startActivity(intent);
            }

            @Override
            public void onInspectAppDetails(AppPermissionInfo info) {
                new AlertDialog.Builder(PrivacyCenterActivity.this)
                        .setTitle(info.getAppName())
                        .setMessage("Package: " + info.getPackageName()
                                + "\n\nRequested Permissions:\n• " + String.join("\n• ", info.getSensitivePermissions())
                                + "\n\nPrivacy Explanation:\n" + info.getAdvisoryNote()
                                + "\n\nRecommendation: Use 'While using the app' or revoke unused permissions in Android Settings.")
                        .setPositiveButton("Open App Settings", (d, w) -> onOpenAppSettings(info.getPackageName()))
                        .setNegativeButton("Close", null)
                        .show();
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        loadInstalledAppPermissions();

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            applyFilter(checkedIds.get(0));
        });
    }

    private void loadInstalledAppPermissions() {
        allSensitiveApps.clear();
        PackageManager pm = getPackageManager();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN, null);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> launcherApps = pm.queryIntentActivities(launcherIntent, 0);
        Set<String> seenPackages = new HashSet<>();

        int camCount = 0, micCount = 0, locCount = 0;

        for (ResolveInfo ri : launcherApps) {
            String pkg = ri.activityInfo.packageName;
            if (!seenPackages.add(pkg)) continue;

            try {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS);
                if (pi.requestedPermissions == null) continue;

                boolean hasCam = false, hasMic = false, hasLoc = false;
                List<String> perms = new ArrayList<>();

                for (String p : pi.requestedPermissions) {
                    if (Manifest.permission.CAMERA.equals(p)) {
                        hasCam = true;
                        perms.add("Camera");
                    } else if (Manifest.permission.RECORD_AUDIO.equals(p)) {
                        hasMic = true;
                        perms.add("Microphone");
                    } else if (Manifest.permission.ACCESS_FINE_LOCATION.equals(p)
                            || Manifest.permission.ACCESS_COARSE_LOCATION.equals(p)) {
                        if (!hasLoc) perms.add("Location");
                        hasLoc = true;
                    }
                }

                if (!perms.isEmpty()) {
                    if (hasCam) camCount++;
                    if (hasMic) micCount++;
                    if (hasLoc) locCount++;

                    CharSequence label = pm.getApplicationLabel(pi.applicationInfo);
                    String appName = label != null ? label.toString() : pkg;
                    boolean isSystem = (pi.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                    boolean unnecessary = !isSystem && isPotentiallyUnnecessary(appName, hasCam, hasMic, hasLoc);
                    String advisory = buildAdvisoryNote(hasCam, hasMic, hasLoc, unnecessary);

                    allSensitiveApps.add(new AppPermissionInfo(
                            appName, pkg, hasCam, hasMic, hasLoc, unnecessary, advisory, perms
                    ));
                }
            } catch (Exception ignored) {
            }
        }

        tvSummary.setText("Audited " + seenPackages.size() + " launcher apps: "
                + camCount + " request Camera, " + micCount + " request Microphone, "
                + locCount + " request Location.");
        adapter.setItems(allSensitiveApps);
    }

    private boolean isPotentiallyUnnecessary(String appName, boolean cam, boolean mic, boolean loc) {
        String lower = appName.toLowerCase(Locale.ROOT);
        boolean looksUtility = lower.contains("calc") || lower.contains("flashlight")
                || lower.contains("torch") || lower.contains("wallpaper") || lower.contains("notes");
        if (looksUtility && (cam || mic || loc)) return true;
        return cam && mic && loc && !lower.contains("cyber") && !lower.contains("meet")
                && !lower.contains("whatsapp") && !lower.contains("camera");
    }

    private String buildAdvisoryNote(boolean cam, boolean mic, boolean loc, boolean flagged) {
        if (flagged) {
            return "Requests multiple or unexpected sensitive sensors relative to typical utility needs. Verify in Settings.";
        }
        if (loc && (cam || mic)) {
            return "Uses location and media sensors; prefer 'While using the app' permission mode.";
        }
        return "Standard permission footprint; periodically confirm access remains necessary.";
    }

    private void applyFilter(int chipId) {
        List<AppPermissionInfo> filtered = new ArrayList<>();
        for (AppPermissionInfo info : allSensitiveApps) {
            if (chipId == R.id.chipAllApps) {
                filtered.add(info);
            } else if (chipId == R.id.chipCameraApps && info.isHasCamera()) {
                filtered.add(info);
            } else if (chipId == R.id.chipMicApps && info.isHasMicrophone()) {
                filtered.add(info);
            } else if (chipId == R.id.chipLocationApps && info.isHasLocation()) {
                filtered.add(info);
            } else if (chipId == R.id.chipFlaggedApps && info.isPotentiallyUnnecessary()) {
                filtered.add(info);
            }
        }
        adapter.setItems(filtered);
    }
}
