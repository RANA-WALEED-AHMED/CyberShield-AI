package com.cybershield.ai.models;

import java.util.List;

/**
 * Summarizes sensitive permissions requested by an installed Android app as permitted by PackageManager.
 */
public class AppPermissionInfo {
    private final String appName;
    private final String packageName;
    private final boolean hasCamera;
    private final boolean hasMicrophone;
    private final boolean hasLocation;
    private final boolean potentiallyUnnecessary;
    private final String advisoryNote;
    private final List<String> sensitivePermissions;

    public AppPermissionInfo(String appName, String packageName,
                             boolean hasCamera, boolean hasMicrophone, boolean hasLocation,
                             boolean potentiallyUnnecessary, String advisoryNote,
                             List<String> sensitivePermissions) {
        this.appName = appName;
        this.packageName = packageName;
        this.hasCamera = hasCamera;
        this.hasMicrophone = hasMicrophone;
        this.hasLocation = hasLocation;
        this.potentiallyUnnecessary = potentiallyUnnecessary;
        this.advisoryNote = advisoryNote;
        this.sensitivePermissions = sensitivePermissions;
    }

    public String getAppName() { return appName; }
    public String getPackageName() { return packageName; }
    public boolean isHasCamera() { return hasCamera; }
    public boolean isHasMicrophone() { return hasMicrophone; }
    public boolean isHasLocation() { return hasLocation; }
    public boolean isPotentiallyUnnecessary() { return potentiallyUnnecessary; }
    public String getAdvisoryNote() { return advisoryNote; }
    public List<String> getSensitivePermissions() { return sensitivePermissions; }
}
